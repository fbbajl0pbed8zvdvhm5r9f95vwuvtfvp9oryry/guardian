package net.minecraft.world.level.chunk.storage;

import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.ShortTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.BelowZeroRetrogen;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.ProtoChunkTicks;
import org.slf4j.Logger;

public class ChunkSerializer {
    private static final Codec<PalettedContainer<BlockState>> BLOCK_STATE_CODEC = PalettedContainer.codec(
        Block.BLOCK_STATE_REGISTRY, BlockState.CODEC, PalettedContainer.Strategy.SECTION_STATES, Blocks.AIR.defaultBlockState()
    );
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String TAG_UPGRADE_DATA = "UpgradeData";
    private static final String BLOCK_TICKS_TAG = "block_ticks";
    private static final String FLUID_TICKS_TAG = "fluid_ticks";

    public static ProtoChunk read(ServerLevel lvel, PoiManager poiManager, ChunkPos pos, CompoundTag tag) {
        ChunkPos chunkPos = new ChunkPos(tag.getInt("xPos"), tag.getInt("zPos"));
        if (!Objects.equals(pos, chunkPos)) {
            LOGGER.error("Chunk file at {} is in the wrong location; relocating. (Expected {}, got {})", pos, pos, chunkPos);
        }

        UpgradeData upgradeData = tag.contains("UpgradeData", 10) ? new UpgradeData(tag.getCompound("UpgradeData"), lvel) : UpgradeData.EMPTY;
        boolean bl = tag.getBoolean("isLightOn");
        ListTag listTag = tag.getList("sections", 10);
        int i = lvel.getSectionsCount();
        LevelChunkSection[] levelChunkSections = new LevelChunkSection[i];
        boolean bl2 = lvel.dimensionType().hasSkyLight();
        ChunkSource chunkSource = lvel.getChunkSource();
        LevelLightEngine levelLightEngine = chunkSource.getLightEngine();
        if (bl) {
            levelLightEngine.retainData(pos, true);
        }

        Registry<Biome> registry = lvel.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY);
        Codec<PalettedContainer<Holder<Biome>>> codec = makeBiomeCodec(registry);

        for (int j = 0; j < listTag.size(); j++) {
            CompoundTag compoundTag = listTag.getCompound(j);
            int k = compoundTag.getByte("Y");
            int l = lvel.getSectionIndexFromSectionY(k);
            if (l >= 0 && l < levelChunkSections.length) {
                PalettedContainer<BlockState> palettedContainer;
                if (compoundTag.contains("block_states", 10)) {
                    palettedContainer = BLOCK_STATE_CODEC.parse(NbtOps.INSTANCE, compoundTag.getCompound("block_states"))
                        .promotePartial(string -> logErrors(pos, k, string))
                        .getOrThrow(false, LOGGER::error);
                } else {
                    palettedContainer = new PalettedContainer<>(
                        Block.BLOCK_STATE_REGISTRY, Blocks.AIR.defaultBlockState(), PalettedContainer.Strategy.SECTION_STATES
                    );
                }

                PalettedContainer<Holder<Biome>> palettedContainer3;
                if (compoundTag.contains("biomes", 10)) {
                    palettedContainer3 = codec.parse(NbtOps.INSTANCE, compoundTag.getCompound("biomes"))
                        .promotePartial(string -> logErrors(pos, k, string))
                        .getOrThrow(false, LOGGER::error);
                } else {
                    palettedContainer3 = new PalettedContainer<>(
                        registry.asHolderIdMap(), registry.getHolderOrThrow(Biomes.PLAINS), PalettedContainer.Strategy.SECTION_BIOMES
                    );
                }

                LevelChunkSection levelChunkSection = new LevelChunkSection(k, palettedContainer, palettedContainer3);
                levelChunkSections[l] = levelChunkSection;
                poiManager.checkConsistencyWithBlocks(pos, levelChunkSection);
            }

            if (bl) {
                if (compoundTag.contains("BlockLight", 7)) {
                    levelLightEngine.queueSectionData(LightLayer.BLOCK, SectionPos.of(pos, k), new DataLayer(compoundTag.getByteArray("BlockLight")), true);
                }

                if (bl2 && compoundTag.contains("SkyLight", 7)) {
                    levelLightEngine.queueSectionData(LightLayer.SKY, SectionPos.of(pos, k), new DataLayer(compoundTag.getByteArray("SkyLight")), true);
                }
            }
        }

        long m = tag.getLong("InhabitedTime");
        ChunkStatus.ChunkType chunkType = getChunkTypeFromTag(tag);
        BlendingData blendingData;
        if (tag.contains("blending_data", 10)) {
            blendingData = BlendingData.CODEC
                .parse(new Dynamic<>(NbtOps.INSTANCE, tag.getCompound("blending_data")))
                .resultOrPartial(LOGGER::error)
                .orElse(null);
        } else {
            blendingData = null;
        }

        ChunkAccess chunkAccess;
        if (chunkType == ChunkStatus.ChunkType.LEVELCHUNK) {
            LevelChunkTicks<Block> levelChunkTicks = LevelChunkTicks.load(
                tag.getList("block_ticks", 10), id -> Registry.BLOCK.getOptional(ResourceLocation.tryParse(id)), pos
            );
            LevelChunkTicks<Fluid> levelChunkTicks2 = LevelChunkTicks.load(
                tag.getList("fluid_ticks", 10), id -> Registry.FLUID.getOptional(ResourceLocation.tryParse(id)), pos
            );
            chunkAccess = new LevelChunk(
                lvel.getLevel(), pos, upgradeData, levelChunkTicks, levelChunkTicks2, m, levelChunkSections, postLoadChunk(lvel, tag), blendingData
            );
        } else {
            ProtoChunkTicks<Block> protoChunkTicks = ProtoChunkTicks.load(
                tag.getList("block_ticks", 10), id -> Registry.BLOCK.getOptional(ResourceLocation.tryParse(id)), pos
            );
            ProtoChunkTicks<Fluid> protoChunkTicks2 = ProtoChunkTicks.load(
                tag.getList("fluid_ticks", 10), id -> Registry.FLUID.getOptional(ResourceLocation.tryParse(id)), pos
            );
            ProtoChunk protoChunk = new ProtoChunk(pos, upgradeData, levelChunkSections, protoChunkTicks, protoChunkTicks2, lvel, registry, blendingData);
            chunkAccess = protoChunk;
            chunkAccess.setInhabitedTime(m);
            if (tag.contains("below_zero_retrogen", 10)) {
                BelowZeroRetrogen.CODEC
                    .parse(new Dynamic<>(NbtOps.INSTANCE, tag.getCompound("below_zero_retrogen")))
                    .resultOrPartial(LOGGER::error)
                    .ifPresent(protoChunk::setBelowZeroRetrogen);
            }

            ChunkStatus chunkStatus = ChunkStatus.byName(tag.getString("Status"));
            protoChunk.setStatus(chunkStatus);
            if (chunkStatus.isOrAfter(ChunkStatus.FEATURES)) {
                protoChunk.setLightEngine(levelLightEngine);
            }

            BelowZeroRetrogen belowZeroRetrogen = protoChunk.getBelowZeroRetrogen();
            boolean bl3 = chunkStatus.isOrAfter(ChunkStatus.LIGHT)
                || belowZeroRetrogen != null && belowZeroRetrogen.targetStatus().isOrAfter(ChunkStatus.LIGHT);
            if (!bl && bl3) {
                for (BlockPos blockPos : BlockPos.betweenClosed(
                    pos.getMinBlockX(), lvel.getMinBuildHeight(), pos.getMinBlockZ(), pos.getMaxBlockX(), lvel.getMaxBuildHeight() - 1, pos.getMaxBlockZ()
                )) {
                    if (chunkAccess.getBlockState(blockPos).getLightEmission() != 0) {
                        protoChunk.addLight(blockPos);
                    }
                }
            }
        }

        chunkAccess.setLightCorrect(bl);
        CompoundTag compoundTag2 = tag.getCompound("Heightmaps");
        EnumSet<Heightmap.Types> enumSet = EnumSet.noneOf(Heightmap.Types.class);

        for (Heightmap.Types types : chunkAccess.getStatus().heightmapsAfter()) {
            String string = types.getSerializationKey();
            if (compoundTag2.contains(string, 12)) {
                chunkAccess.setHeightmap(types, compoundTag2.getLongArray(string));
            } else {
                enumSet.add(types);
            }
        }

        Heightmap.primeHeightmaps(chunkAccess, enumSet);
        CompoundTag compoundTag3 = tag.getCompound("structures");
        chunkAccess.setAllStarts(unpackStructureStart(StructurePieceSerializationContext.fromLevel(lvel), compoundTag3, lvel.getSeed()));
        chunkAccess.setAllReferences(unpackStructureReferences(lvel.registryAccess(), pos, compoundTag3));
        if (tag.getBoolean("shouldSave")) {
            chunkAccess.setUnsaved(true);
        }

        ListTag listTag2 = tag.getList("PostProcessing", 9);

        for (int n = 0; n < listTag2.size(); n++) {
            ListTag listTag3 = listTag2.getList(n);

            for (int o = 0; o < listTag3.size(); o++) {
                chunkAccess.addPackedPostProcess(listTag3.getShort(o), n);
            }
        }

        if (chunkType == ChunkStatus.ChunkType.LEVELCHUNK) {
            return new ImposterProtoChunk((LevelChunk)chunkAccess, false);
        }

        ProtoChunk protoChunk2 = (ProtoChunk)chunkAccess;
        ListTag listTag4 = tag.getList("entities", 10);

        for (int p = 0; p < listTag4.size(); p++) {
            protoChunk2.addEntity(listTag4.getCompound(p));
        }

        ListTag listTag5 = tag.getList("block_entities", 10);

        for (int q = 0; q < listTag5.size(); q++) {
            CompoundTag compoundTag4 = listTag5.getCompound(q);
            chunkAccess.setBlockEntityNbt(compoundTag4);
        }

        ListTag listTag6 = tag.getList("Lights", 9);

        for (int r = 0; r < listTag6.size(); r++) {
            ListTag listTag7 = listTag6.getList(r);

            for (int s = 0; s < listTag7.size(); s++) {
                protoChunk2.addLight(listTag7.getShort(s), r);
            }
        }

        CompoundTag compoundTag5 = tag.getCompound("CarvingMasks");

        for (String string2 : compoundTag5.getAllKeys()) {
            GenerationStep.Carving carving = GenerationStep.Carving.valueOf(string2);
            protoChunk2.setCarvingMask(carving, new CarvingMask(compoundTag5.getLongArray(string2), chunkAccess.getMinBuildHeight()));
        }

        return protoChunk2;
    }

    private static void logErrors(ChunkPos chunkPos, int chunkSectionY, String errorMessage) {
        LOGGER.error("Recoverable errors when loading section [" + chunkPos.x + ", " + chunkSectionY + ", " + chunkPos.z + "]: " + errorMessage);
    }

    private static Codec<PalettedContainer<Holder<Biome>>> makeBiomeCodec(Registry<Biome> biomeRegistry) {
        return PalettedContainer.codec(
            biomeRegistry.asHolderIdMap(),
            biomeRegistry.holderByNameCodec(),
            PalettedContainer.Strategy.SECTION_BIOMES,
            biomeRegistry.getHolderOrThrow(Biomes.PLAINS)
        );
    }

    public static CompoundTag write(ServerLevel level, ChunkAccess chunk) {
        ChunkPos chunkPos = chunk.getPos();
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putInt("DataVersion", SharedConstants.getCurrentVersion().getWorldVersion());
        compoundTag.putInt("xPos", chunkPos.x);
        compoundTag.putInt("yPos", chunk.getMinSection());
        compoundTag.putInt("zPos", chunkPos.z);
        compoundTag.putLong("LastUpdate", level.getGameTime());
        compoundTag.putLong("InhabitedTime", chunk.getInhabitedTime());
        compoundTag.putString("Status", chunk.getStatus().getName());
        BlendingData blendingData = chunk.getBlendingData();
        if (blendingData != null) {
            BlendingData.CODEC
                .encodeStart(NbtOps.INSTANCE, blendingData)
                .resultOrPartial(LOGGER::error)
                .ifPresent(data -> compoundTag.put("blending_data", data));
        }

        BelowZeroRetrogen belowZeroRetrogen = chunk.getBelowZeroRetrogen();
        if (belowZeroRetrogen != null) {
            BelowZeroRetrogen.CODEC
                .encodeStart(NbtOps.INSTANCE, belowZeroRetrogen)
                .resultOrPartial(LOGGER::error)
                .ifPresent(belowZeroRetrogenx -> compoundTag.put("below_zero_retrogen", belowZeroRetrogenx));
        }

        UpgradeData upgradeData = chunk.getUpgradeData();
        if (!upgradeData.isEmpty()) {
            compoundTag.put("UpgradeData", upgradeData.write());
        }

        LevelChunkSection[] levelChunkSections = chunk.getSections();
        ListTag listTag = new ListTag();
        LevelLightEngine levelLightEngine = level.getChunkSource().getLightEngine();
        Registry<Biome> registry = level.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY);
        Codec<PalettedContainer<Holder<Biome>>> codec = makeBiomeCodec(registry);
        boolean bl = chunk.isLightCorrect();

        for (int i = levelLightEngine.getMinLightSection(); i < levelLightEngine.getMaxLightSection(); i++) {
            int j = chunk.getSectionIndexFromSectionY(i);
            boolean bl2 = j >= 0 && j < levelChunkSections.length;
            DataLayer dataLayer = levelLightEngine.getLayerListener(LightLayer.BLOCK).getDataLayerData(SectionPos.of(chunkPos, i));
            DataLayer dataLayer2 = levelLightEngine.getLayerListener(LightLayer.SKY).getDataLayerData(SectionPos.of(chunkPos, i));
            if (bl2 || dataLayer != null || dataLayer2 != null) {
                CompoundTag compoundTag2 = new CompoundTag();
                if (bl2) {
                    LevelChunkSection levelChunkSection = levelChunkSections[j];
                    compoundTag2.put(
                        "block_states", BLOCK_STATE_CODEC.encodeStart(NbtOps.INSTANCE, levelChunkSection.getStates()).getOrThrow(false, LOGGER::error)
                    );
                    compoundTag2.put("biomes", codec.encodeStart(NbtOps.INSTANCE, levelChunkSection.getBiomes()).getOrThrow(false, LOGGER::error));
                }

                if (dataLayer != null && !dataLayer.isEmpty()) {
                    compoundTag2.putByteArray("BlockLight", dataLayer.getData());
                }

                if (dataLayer2 != null && !dataLayer2.isEmpty()) {
                    compoundTag2.putByteArray("SkyLight", dataLayer2.getData());
                }

                if (!compoundTag2.isEmpty()) {
                    compoundTag2.putByte("Y", (byte)i);
                    listTag.add(compoundTag2);
                }
            }
        }

        compoundTag.put("sections", listTag);
        if (bl) {
            compoundTag.putBoolean("isLightOn", true);
        }

        ListTag listTag2 = new ListTag();

        for (BlockPos blockPos : chunk.getBlockEntitiesPos()) {
            CompoundTag compoundTag3 = chunk.getBlockEntityNbtForSaving(blockPos);
            if (compoundTag3 != null) {
                listTag2.add(compoundTag3);
            }
        }

        compoundTag.put("block_entities", listTag2);
        if (chunk.getStatus().getChunkType() == ChunkStatus.ChunkType.PROTOCHUNK) {
            ProtoChunk protoChunk = (ProtoChunk)chunk;
            ListTag listTag3 = new ListTag();
            listTag3.addAll(protoChunk.getEntities());
            compoundTag.put("entities", listTag3);
            compoundTag.put("Lights", packOffsets(protoChunk.getPackedLights()));
            CompoundTag compoundTag4 = new CompoundTag();

            for (GenerationStep.Carving carving : GenerationStep.Carving.values()) {
                CarvingMask carvingMask = protoChunk.getCarvingMask(carving);
                if (carvingMask != null) {
                    compoundTag4.putLongArray(carving.toString(), carvingMask.toArray());
                }
            }

            compoundTag.put("CarvingMasks", compoundTag4);
        }

        saveTicks(level, compoundTag, chunk.getTicksForSerialization());
        compoundTag.put("PostProcessing", packOffsets(chunk.getPostProcessing()));
        CompoundTag compoundTag5 = new CompoundTag();

        for (Entry<Heightmap.Types, Heightmap> entry : chunk.getHeightmaps()) {
            if (chunk.getStatus().heightmapsAfter().contains(entry.getKey())) {
                compoundTag5.put(entry.getKey().getSerializationKey(), new LongArrayTag(entry.getValue().getRawData()));
            }
        }

        compoundTag.put("Heightmaps", compoundTag5);
        compoundTag.put(
            "structures", packStructureData(StructurePieceSerializationContext.fromLevel(level), chunkPos, chunk.getAllStarts(), chunk.getAllReferences())
        );
        return compoundTag;
    }

    private static void saveTicks(ServerLevel level, CompoundTag tag, ChunkAccess.TicksToSave ticksToSave) {
        long l = level.getLevelData().getGameTime();
        tag.put("block_ticks", ticksToSave.blocks().save(l, block -> Registry.BLOCK.getKey(block).toString()));
        tag.put("fluid_ticks", ticksToSave.fluids().save(l, fluid -> Registry.FLUID.getKey(fluid).toString()));
    }

    public static ChunkStatus.ChunkType getChunkTypeFromTag(@Nullable CompoundTag chunkNBT) {
        return chunkNBT != null ? ChunkStatus.byName(chunkNBT.getString("Status")).getChunkType() : ChunkStatus.ChunkType.PROTOCHUNK;
    }

    @Nullable
    private static LevelChunk.PostLoadProcessor postLoadChunk(ServerLevel level, CompoundTag tag) {
        ListTag listTag = getListOfCompoundsOrNull(tag, "entities");
        ListTag listTag2 = getListOfCompoundsOrNull(tag, "block_entities");
        return listTag == null && listTag2 == null ? null : chunk -> {
            if (listTag != null) {
                level.addLegacyChunkEntities(EntityType.loadEntitiesRecursive(listTag, level));
            }

            if (listTag2 != null) {
                for (int i = 0; i < listTag2.size(); i++) {
                    CompoundTag compoundTag = listTag2.getCompound(i);
                    boolean bl = compoundTag.getBoolean("keepPacked");
                    if (bl) {
                        chunk.setBlockEntityNbt(compoundTag);
                    } else {
                        BlockPos blockPos = BlockEntity.getPosFromTag(compoundTag);
                        BlockEntity blockEntity = BlockEntity.loadStatic(blockPos, chunk.getBlockState(blockPos), compoundTag);
                        if (blockEntity != null) {
                            chunk.setBlockEntity(blockEntity);
                        }
                    }
                }
            }
        };
    }

    @Nullable
    private static ListTag getListOfCompoundsOrNull(CompoundTag tag, String key) {
        ListTag listTag = tag.getList(key, 10);
        return listTag.isEmpty() ? null : listTag;
    }

    private static CompoundTag packStructureData(
        StructurePieceSerializationContext context,
        ChunkPos pos,
        Map<ConfiguredStructureFeature<?, ?>, StructureStart> structureMap,
        Map<ConfiguredStructureFeature<?, ?>, LongSet> referenceMap
    ) {
        CompoundTag compoundTag = new CompoundTag();
        CompoundTag compoundTag2 = new CompoundTag();
        Registry<ConfiguredStructureFeature<?, ?>> registry = context.registryAccess().registryOrThrow(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY);

        for (Entry<ConfiguredStructureFeature<?, ?>, StructureStart> entry : structureMap.entrySet()) {
            ResourceLocation resourceLocation = registry.getKey(entry.getKey());
            compoundTag2.put(resourceLocation.toString(), entry.getValue().createTag(context, pos));
        }

        compoundTag.put("starts", compoundTag2);
        CompoundTag compoundTag3 = new CompoundTag();

        for (Entry<ConfiguredStructureFeature<?, ?>, LongSet> entry2 : referenceMap.entrySet()) {
            if (!entry2.getValue().isEmpty()) {
                ResourceLocation resourceLocation2 = registry.getKey(entry2.getKey());
                compoundTag3.put(resourceLocation2.toString(), new LongArrayTag(entry2.getValue()));
            }
        }

        compoundTag.put("References", compoundTag3);
        return compoundTag;
    }

    private static Map<ConfiguredStructureFeature<?, ?>, StructureStart> unpackStructureStart(
        StructurePieceSerializationContext context, CompoundTag tag, long seed
    ) {
        Map<ConfiguredStructureFeature<?, ?>, StructureStart> map = Maps.newHashMap();
        Registry<ConfiguredStructureFeature<?, ?>> registry = context.registryAccess().registryOrThrow(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY);
        CompoundTag compoundTag = tag.getCompound("starts");

        for (String string : compoundTag.getAllKeys()) {
            ResourceLocation resourceLocation = ResourceLocation.tryParse(string);
            ConfiguredStructureFeature<?, ?> configuredStructureFeature = registry.get(resourceLocation);
            if (configuredStructureFeature == null) {
                LOGGER.error("Unknown structure start: {}", resourceLocation);
            } else {
                StructureStart structureStart = StructureFeature.loadStaticStart(context, compoundTag.getCompound(string), seed);
                if (structureStart != null) {
                    map.put(configuredStructureFeature, structureStart);
                }
            }
        }

        return map;
    }

    private static Map<ConfiguredStructureFeature<?, ?>, LongSet> unpackStructureReferences(RegistryAccess reigstryAccess, ChunkPos pos, CompoundTag tag) {
        Map<ConfiguredStructureFeature<?, ?>, LongSet> map = Maps.newHashMap();
        Registry<ConfiguredStructureFeature<?, ?>> registry = reigstryAccess.registryOrThrow(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY);
        CompoundTag compoundTag = tag.getCompound("References");

        for (String string : compoundTag.getAllKeys()) {
            ResourceLocation resourceLocation = ResourceLocation.tryParse(string);
            ConfiguredStructureFeature<?, ?> configuredStructureFeature = registry.get(resourceLocation);
            if (configuredStructureFeature == null) {
                LOGGER.warn("Found reference to unknown structure '{}' in chunk {}, discarding", resourceLocation, pos);
            } else {
                long[] ls = compoundTag.getLongArray(string);
                if (ls.length != 0) {
                    map.put(configuredStructureFeature, new LongOpenHashSet(Arrays.stream(ls).filter(longPosition -> {
                        ChunkPos chunkPos2 = new ChunkPos(longPosition);
                        if (chunkPos2.getChessboardDistance(pos) > 8) {
                            LOGGER.warn("Found invalid structure reference [ {} @ {} ] for chunk {}.", resourceLocation, chunkPos2, pos);
                            return false;
                        } else {
                            return true;
                        }
                    }).toArray()));
                }
            }
        }

        return map;
    }

    public static ListTag packOffsets(ShortList[] list) {
        ListTag listTag = new ListTag();

        for (ShortList shortList : list) {
            ListTag listTag2 = new ListTag();
            if (shortList != null) {
                for (Short short_ : shortList) {
                    listTag2.add(ShortTag.valueOf(short_));
                }
            }

            listTag.add(listTag2);
        }

        return listTag;
    }
}

