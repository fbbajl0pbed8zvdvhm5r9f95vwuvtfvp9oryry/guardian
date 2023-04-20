package net.minecraft.world.level.chunk.storage;

import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.shorts.ShortList;
import it.unimi.dsi.fastutil.shorts.ShortListIterator;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.Tag;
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
import net.minecraft.world.level.chunk.PalettedContainerRO;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.BelowZeroRetrogen;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.ProtoChunkTicks;
import org.slf4j.Logger;

public class ChunkSerializer {
    private static final Codec<PalettedContainer<BlockState>> BLOCK_STATE_CODEC;
    private static final Logger LOGGER;
    private static final String TAG_UPGRADE_DATA = "UpgradeData";
    private static final String BLOCK_TICKS_TAG = "block_ticks";
    private static final String FLUID_TICKS_TAG = "fluid_ticks";
    public static final String X_POS_TAG = "xPos";
    public static final String Z_POS_TAG = "zPos";
    public static final String HEIGHTMAPS_TAG = "Heightmaps";
    public static final String IS_LIGHT_ON_TAG = "isLightOn";
    public static final String SECTIONS_TAG = "sections";
    public static final String BLOCK_LIGHT_TAG = "BlockLight";
    public static final String SKY_LIGHT_TAG = "SkyLight";

    public static ProtoChunk read(ServerLevel serverLevel, PoiManager poiManager, ChunkPos chunkPos, CompoundTag compoundTag) {
        ChunkPos chunkPos2 = new ChunkPos(compoundTag.getInt("xPos"), compoundTag.getInt("zPos"));
        if (!Objects.equals(chunkPos, chunkPos2)) {
            LOGGER.error("Chunk file at {} is in the wrong location; relocating. (Expected {}, got {})", chunkPos, chunkPos, chunkPos2);
        }

        UpgradeData upgradeData = compoundTag.contains("UpgradeData", 10) ? new UpgradeData(compoundTag.getCompound("UpgradeData"), serverLevel) : UpgradeData.EMPTY;
        boolean bl = compoundTag.getBoolean("isLightOn");
        ListTag listTag = compoundTag.getList("sections", 10);
        int i = serverLevel.getSectionsCount();
        LevelChunkSection[] levelChunkSections = new LevelChunkSection[i];
        boolean bl2 = serverLevel.dimensionType().hasSkyLight();
        ChunkSource chunkSource = serverLevel.getChunkSource();
        LevelLightEngine levelLightEngine = chunkSource.getLightEngine();
        Registry<Biome> registry = serverLevel.registryAccess().registryOrThrow(Registries.BIOME);
        Codec<PalettedContainerRO<Holder<Biome>>> codec = makeBiomeCodec(registry);
        boolean bl3 = false;

        DataResult var10000;
        for(int j = 0; j < listTag.size(); ++j) {
            CompoundTag compoundTag2 = listTag.getCompound(j);
            int k = compoundTag2.getByte("Y");
            int l = serverLevel.getSectionIndexFromSectionY(k);
            if (l >= 0 && l < levelChunkSections.length) {
                Logger var10002;
                PalettedContainer palettedContainer2;
                if (compoundTag2.contains("block_states", 10)) {
                    var10000 = BLOCK_STATE_CODEC.parse(NbtOps.INSTANCE, compoundTag2.getCompound("block_states")).promotePartial((stringx) -> {
                        logErrors(chunkPos, k, stringx);
                    });
                    var10002 = LOGGER;
                    Objects.requireNonNull(var10002);
                    palettedContainer2 = (PalettedContainer)var10000.getOrThrow(false, var10002::error);
                } else {
                    palettedContainer2 = new PalettedContainer(Block.BLOCK_STATE_REGISTRY, Blocks.AIR.defaultBlockState(), PalettedContainer.Strategy.SECTION_STATES);
                }

                Object palettedContainerRO2;
                if (compoundTag2.contains("biomes", 10)) {
                    var10000 = codec.parse(NbtOps.INSTANCE, compoundTag2.getCompound("biomes")).promotePartial((stringx) -> {
                        logErrors(chunkPos, k, stringx);
                    });
                    var10002 = LOGGER;
                    Objects.requireNonNull(var10002);
                    palettedContainerRO2 = (PalettedContainerRO)var10000.getOrThrow(false, var10002::error);
                } else {
                    palettedContainerRO2 = new PalettedContainer(registry.asHolderIdMap(), registry.getHolderOrThrow(Biomes.PLAINS), PalettedContainer.Strategy.SECTION_BIOMES);
                }

                LevelChunkSection levelChunkSection = new LevelChunkSection(palettedContainer2, (PalettedContainerRO)palettedContainerRO2);
                levelChunkSections[l] = levelChunkSection;
                SectionPos sectionPos = SectionPos.of(chunkPos, k);
                poiManager.checkConsistencyWithBlocks(sectionPos, levelChunkSection);
            }

            boolean bl4 = compoundTag2.contains("BlockLight", 7);
            boolean bl5 = bl2 && compoundTag2.contains("SkyLight", 7);
            if (bl4 || bl5) {
                if (!bl3) {
                    levelLightEngine.retainData(chunkPos, true);
                    bl3 = true;
                }

                if (bl4) {
                    levelLightEngine.queueSectionData(LightLayer.BLOCK, SectionPos.of(chunkPos, k), new DataLayer(compoundTag2.getByteArray("BlockLight")), true);
                }

                if (bl5) {
                    levelLightEngine.queueSectionData(LightLayer.SKY, SectionPos.of(chunkPos, k), new DataLayer(compoundTag2.getByteArray("SkyLight")), true);
                }
            }
        }

        long m = compoundTag.getLong("InhabitedTime");
        ChunkStatus.ChunkType chunkType = getChunkTypeFromTag(compoundTag);
        Logger var10001;
        BlendingData blendingData2;
        if (compoundTag.contains("blending_data", 10)) {
            var10000 = BlendingData.CODEC.parse(new Dynamic(NbtOps.INSTANCE, compoundTag.getCompound("blending_data")));
            var10001 = LOGGER;
            Objects.requireNonNull(var10001);
            blendingData2 = (BlendingData)var10000.resultOrPartial(var10001::error).orElse((Object)null);
        } else {
            blendingData2 = null;
        }

        Object chunkAccess2;
        if (chunkType == ChunkStatus.ChunkType.LEVELCHUNK) {
            LevelChunkTicks<Block> levelChunkTicks = LevelChunkTicks.load(compoundTag.getList("block_ticks", 10), (stringx) -> {
                return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.tryParse(stringx));
            }, chunkPos);
            LevelChunkTicks<Fluid> levelChunkTicks2 = LevelChunkTicks.load(compoundTag.getList("fluid_ticks", 10), (stringx) -> {
                return BuiltInRegistries.FLUID.getOptional(ResourceLocation.tryParse(stringx));
            }, chunkPos);
            chunkAccess2 = new LevelChunk(serverLevel.getLevel(), chunkPos, upgradeData, levelChunkTicks, levelChunkTicks2, m, levelChunkSections, postLoadChunk(serverLevel, compoundTag), blendingData2);
        } else {
            ProtoChunkTicks<Block> protoChunkTicks = ProtoChunkTicks.load(compoundTag.getList("block_ticks", 10), (stringx) -> {
                return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.tryParse(stringx));
            }, chunkPos);
            ProtoChunkTicks<Fluid> protoChunkTicks2 = ProtoChunkTicks.load(compoundTag.getList("fluid_ticks", 10), (stringx) -> {
                return BuiltInRegistries.FLUID.getOptional(ResourceLocation.tryParse(stringx));
            }, chunkPos);
            ProtoChunk protoChunk = new ProtoChunk(chunkPos, upgradeData, levelChunkSections, protoChunkTicks, protoChunkTicks2, serverLevel, registry, blendingData2);
            chunkAccess2 = protoChunk;
            protoChunk.setInhabitedTime(m);
            if (compoundTag.contains("below_zero_retrogen", 10)) {
                var10000 = BelowZeroRetrogen.CODEC.parse(new Dynamic(NbtOps.INSTANCE, compoundTag.getCompound("below_zero_retrogen")));
                var10001 = LOGGER;
                Objects.requireNonNull(var10001);
                Optional var34 = var10000.resultOrPartial(var10001::error);
                Objects.requireNonNull(protoChunk);
                var34.ifPresent(protoChunk::setBelowZeroRetrogen);
            }

            ChunkStatus chunkStatus = ChunkStatus.byName(compoundTag.getString("Status"));
            protoChunk.setStatus(chunkStatus);
            if (chunkStatus.isOrAfter(ChunkStatus.INITIALIZE_LIGHT)) {
                protoChunk.setLightEngine(levelLightEngine);
            }

            BelowZeroRetrogen belowZeroRetrogen = protoChunk.getBelowZeroRetrogen();
            boolean bl6 = chunkStatus.isOrAfter(ChunkStatus.LIGHT) || belowZeroRetrogen != null && belowZeroRetrogen.targetStatus().isOrAfter(ChunkStatus.LIGHT);
            if (!bl && bl6) {
                Iterator var27 = BlockPos.betweenClosed(chunkPos.getMinBlockX(), serverLevel.getMinBuildHeight(), chunkPos.getMinBlockZ(), chunkPos.getMaxBlockX(), serverLevel.getMaxBuildHeight() - 1, chunkPos.getMaxBlockZ()).iterator();

                while(var27.hasNext()) {
                    BlockPos blockPos = (BlockPos)var27.next();
                    if (((ChunkAccess)chunkAccess2).getBlockState(blockPos).getLightEmission() != 0) {
                        protoChunk.addLight(blockPos);
                    }
                }
            }
        }

        ((ChunkAccess)chunkAccess2).setLightCorrect(bl);
        CompoundTag compoundTag3 = compoundTag.getCompound("Heightmaps");
        EnumSet<Heightmap.Types> enumSet = EnumSet.noneOf(Heightmap.Types.class);
        Iterator var47 = ((ChunkAccess)chunkAccess2).getStatus().heightmapsAfter().iterator();

        while(var47.hasNext()) {
            Heightmap.Types types = (Heightmap.Types)var47.next();
            String string = types.getSerializationKey();
            if (compoundTag3.contains(string, 12)) {
                ((ChunkAccess)chunkAccess2).setHeightmap(types, compoundTag3.getLongArray(string));
            } else {
                enumSet.add(types);
            }
        }

        Heightmap.primeHeightmaps((ChunkAccess)chunkAccess2, enumSet);
        CompoundTag compoundTag4 = compoundTag.getCompound("structures");
        ((ChunkAccess)chunkAccess2).setAllStarts(unpackStructureStart(StructurePieceSerializationContext.fromLevel(serverLevel), compoundTag4, serverLevel.getSeed()));
        ((ChunkAccess)chunkAccess2).setAllReferences(unpackStructureReferences(serverLevel.registryAccess(), chunkPos, compoundTag4));
        if (compoundTag.getBoolean("shouldSave")) {
            ((ChunkAccess)chunkAccess2).setUnsaved(true);
        }

        ListTag listTag2 = compoundTag.getList("PostProcessing", 9);

        ListTag listTag4;
        int p;
        for(int n = 0; n < listTag2.size(); ++n) {
            listTag4 = listTag2.getList(n);

            for(p = 0; p < listTag4.size(); ++p) {
                ((ChunkAccess)chunkAccess2).addPackedPostProcess(listTag4.getShort(p), n);
            }
        }

        if (chunkType == ChunkStatus.ChunkType.LEVELCHUNK) {
            return new ImposterProtoChunk((LevelChunk)chunkAccess2, false);
        } else {
            ProtoChunk protoChunk2 = (ProtoChunk)chunkAccess2;
            listTag4 = compoundTag.getList("entities", 10);

            for(p = 0; p < listTag4.size(); ++p) {
                protoChunk2.addEntity(listTag4.getCompound(p));
            }

            ListTag listTag5 = compoundTag.getList("block_entities", 10);

            CompoundTag compoundTag6;
            for(int q = 0; q < listTag5.size(); ++q) {
                compoundTag6 = listTag5.getCompound(q);
                ((ChunkAccess)chunkAccess2).setBlockEntityNbt(compoundTag6);
            }

            ListTag listTag6 = compoundTag.getList("Lights", 9);

            for(int r = 0; r < listTag6.size(); ++r) {
                LevelChunkSection levelChunkSection2 = levelChunkSections[r];
                if (levelChunkSection2 != null && !levelChunkSection2.hasOnlyAir()) {
                    ListTag listTag7 = listTag6.getList(r);

                    for(int s = 0; s < listTag7.size(); ++s) {
                        protoChunk2.addLight(listTag7.getShort(s), r);
                    }
                }
            }

            compoundTag6 = compoundTag.getCompound("CarvingMasks");
            Iterator var60 = compoundTag6.getAllKeys().iterator();

            while(var60.hasNext()) {
                String string2 = (String)var60.next();
                GenerationStep.Carving carving = GenerationStep.Carving.valueOf(string2);
                protoChunk2.setCarvingMask(carving, new CarvingMask(compoundTag6.getLongArray(string2), ((ChunkAccess)chunkAccess2).getMinBuildHeight()));
            }

            return protoChunk2;
        }
    }

    private static void logErrors(ChunkPos chunkPos, int i, String string) {
        LOGGER.error("Recoverable errors when loading section [" + chunkPos.x + ", " + i + ", " + chunkPos.z + "]: " + string);
    }

    private static Codec<PalettedContainerRO<Holder<Biome>>> makeBiomeCodec(Registry<Biome> registry) {
        return PalettedContainer.codecRO(registry.asHolderIdMap(), registry.holderByNameCodec(), PalettedContainer.Strategy.SECTION_BIOMES, registry.getHolderOrThrow(Biomes.PLAINS));
    }

    public static CompoundTag write(ServerLevel serverLevel, ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        CompoundTag compoundTag = NbtUtils.addCurrentDataVersion(new CompoundTag());
        compoundTag.putInt("xPos", chunkPos.x);
        compoundTag.putInt("yPos", chunkAccess.getMinSection());
        compoundTag.putInt("zPos", chunkPos.z);
        compoundTag.putLong("LastUpdate", serverLevel.getGameTime());
        compoundTag.putLong("InhabitedTime", chunkAccess.getInhabitedTime());
        compoundTag.putString("Status", chunkAccess.getStatus().getName());
        BlendingData blendingData = chunkAccess.getBlendingData();
        DataResult var10000;
        Logger var10001;
        if (blendingData != null) {
            var10000 = BlendingData.CODEC.encodeStart(NbtOps.INSTANCE, blendingData);
            var10001 = LOGGER;
            Objects.requireNonNull(var10001);
            var10000.resultOrPartial(var10001::error).ifPresent((tag) -> {
                compoundTag.put("blending_data", tag);
            });
        }

        BelowZeroRetrogen belowZeroRetrogen = chunkAccess.getBelowZeroRetrogen();
        if (belowZeroRetrogen != null) {
            var10000 = BelowZeroRetrogen.CODEC.encodeStart(NbtOps.INSTANCE, belowZeroRetrogen);
            var10001 = LOGGER;
            Objects.requireNonNull(var10001);
            var10000.resultOrPartial(var10001::error).ifPresent((tag) -> {
                compoundTag.put("below_zero_retrogen", tag);
            });
        }

        UpgradeData upgradeData = chunkAccess.getUpgradeData();
        if (!upgradeData.isEmpty()) {
            compoundTag.put("UpgradeData", upgradeData.write());
        }

        LevelChunkSection[] levelChunkSections = chunkAccess.getSections();
        ListTag listTag = new ListTag();
        LevelLightEngine levelLightEngine = serverLevel.getChunkSource().getLightEngine();
        Registry<Biome> registry = serverLevel.registryAccess().registryOrThrow(Registries.BIOME);
        Codec<PalettedContainerRO<Holder<Biome>>> codec = makeBiomeCodec(registry);
        boolean bl = chunkAccess.isLightCorrect();

        for(int i = levelLightEngine.getMinLightSection(); i < levelLightEngine.getMaxLightSection(); ++i) {
            int j = chunkAccess.getSectionIndexFromSectionY(i);
            boolean bl2 = j >= 0 && j < levelChunkSections.length;
            DataLayer dataLayer = levelLightEngine.getLayerListener(LightLayer.BLOCK).getDataLayerData(SectionPos.of(chunkPos, i));
            DataLayer dataLayer2 = levelLightEngine.getLayerListener(LightLayer.SKY).getDataLayerData(SectionPos.of(chunkPos, i));
            if (bl2 || dataLayer != null || dataLayer2 != null) {
                CompoundTag compoundTag2 = new CompoundTag();
                if (bl2) {
                    LevelChunkSection levelChunkSection = levelChunkSections[j];
                    DataResult var10002 = BLOCK_STATE_CODEC.encodeStart(NbtOps.INSTANCE, levelChunkSection.getStates());
                    Logger var10004 = LOGGER;
                    Objects.requireNonNull(var10004);
                    compoundTag2.put("block_states", (Tag)var10002.getOrThrow(false, var10004::error));
                    var10002 = codec.encodeStart(NbtOps.INSTANCE, levelChunkSection.getBiomes());
                    var10004 = LOGGER;
                    Objects.requireNonNull(var10004);
                    compoundTag2.put("biomes", (Tag)var10002.getOrThrow(false, var10004::error));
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
        Iterator var23 = chunkAccess.getBlockEntitiesPos().iterator();

        CompoundTag compoundTag4;
        while(var23.hasNext()) {
            BlockPos blockPos = (BlockPos)var23.next();
            compoundTag4 = chunkAccess.getBlockEntityNbtForSaving(blockPos);
            if (compoundTag4 != null) {
                listTag2.add(compoundTag4);
            }
        }

        compoundTag.put("block_entities", listTag2);
        if (chunkAccess.getStatus().getChunkType() == ChunkStatus.ChunkType.PROTOCHUNK) {
            ProtoChunk protoChunk = (ProtoChunk)chunkAccess;
            ListTag listTag3 = new ListTag();
            listTag3.addAll(protoChunk.getEntities());
            compoundTag.put("entities", listTag3);
            compoundTag.put("Lights", packOffsets(protoChunk.getPackedLights()));
            compoundTag4 = new CompoundTag();
            GenerationStep.Carving[] var31 = GenerationStep.Carving.values();
            int var32 = var31.length;

            for(int var33 = 0; var33 < var32; ++var33) {
                GenerationStep.Carving carving = var31[var33];
                CarvingMask carvingMask = protoChunk.getCarvingMask(carving);
                if (carvingMask != null) {
                    compoundTag4.putLongArray(carving.toString(), carvingMask.toArray());
                }
            }

            compoundTag.put("CarvingMasks", compoundTag4);
        }

        saveTicks(serverLevel, compoundTag, chunkAccess.getTicksForSerialization());
        compoundTag.put("PostProcessing", packOffsets(chunkAccess.getPostProcessing()));
        CompoundTag compoundTag5 = new CompoundTag();
        Iterator var28 = chunkAccess.getHeightmaps().iterator();

        while(var28.hasNext()) {
            Map.Entry<Heightmap.Types, Heightmap> entry = (Map.Entry)var28.next();
            if (chunkAccess.getStatus().heightmapsAfter().contains(entry.getKey())) {
                compoundTag5.put(((Heightmap.Types)entry.getKey()).getSerializationKey(), new LongArrayTag(((Heightmap)entry.getValue()).getRawData()));
            }
        }

        compoundTag.put("Heightmaps", compoundTag5);
        compoundTag.put("structures", packStructureData(StructurePieceSerializationContext.fromLevel(serverLevel), chunkPos, chunkAccess.getAllStarts(), chunkAccess.getAllReferences()));
        return compoundTag;
    }

    private static void saveTicks(ServerLevel serverLevel, CompoundTag compoundTag, ChunkAccess.TicksToSave ticksToSave) {
        long l = serverLevel.getLevelData().getGameTime();
        compoundTag.put("block_ticks", ticksToSave.blocks().save(l, (block) -> {
            return BuiltInRegistries.BLOCK.getKey(block).toString();
        }));
        compoundTag.put("fluid_ticks", ticksToSave.fluids().save(l, (fluid) -> {
            return BuiltInRegistries.FLUID.getKey(fluid).toString();
        }));
    }

    public static ChunkStatus.ChunkType getChunkTypeFromTag(@Nullable CompoundTag compoundTag) {
        return compoundTag != null ? ChunkStatus.byName(compoundTag.getString("Status")).getChunkType() : ChunkStatus.ChunkType.PROTOCHUNK;
    }

    @Nullable
    private static LevelChunk.PostLoadProcessor postLoadChunk(ServerLevel serverLevel, CompoundTag compoundTag) {
        ListTag listTag = getListOfCompoundsOrNull(compoundTag, "entities");
        ListTag listTag2 = getListOfCompoundsOrNull(compoundTag, "block_entities");
        return listTag == null && listTag2 == null ? null : (levelChunk) -> {
            if (listTag != null) {
                serverLevel.addLegacyChunkEntities(EntityType.loadEntitiesRecursive(listTag, serverLevel));
            }

            if (listTag2 != null) {
                for(int i = 0; i < listTag2.size(); ++i) {
                    CompoundTag compoundTag = listTag2.getCompound(i);
                    boolean bl = compoundTag.getBoolean("keepPacked");
                    if (bl) {
                        levelChunk.setBlockEntityNbt(compoundTag);
                    } else {
                        BlockPos blockPos = BlockEntity.getPosFromTag(compoundTag);
                        BlockEntity blockEntity = BlockEntity.loadStatic(blockPos, levelChunk.getBlockState(blockPos), compoundTag);
                        if (blockEntity != null) {
                            levelChunk.setBlockEntity(blockEntity);
                        }
                    }
                }
            }

        };
    }

    @Nullable
    private static ListTag getListOfCompoundsOrNull(CompoundTag compoundTag, String string) {
        ListTag listTag = compoundTag.getList(string, 10);
        return listTag.isEmpty() ? null : listTag;
    }

    private static CompoundTag packStructureData(StructurePieceSerializationContext structurePieceSerializationContext, ChunkPos chunkPos, Map<Structure, StructureStart> map, Map<Structure, LongSet> map2) {
        CompoundTag compoundTag = new CompoundTag();
        CompoundTag compoundTag2 = new CompoundTag();
        Registry<Structure> registry = structurePieceSerializationContext.registryAccess().registryOrThrow(Registries.STRUCTURE);
        Iterator var7 = map.entrySet().iterator();

        while(var7.hasNext()) {
            Map.Entry<Structure, StructureStart> entry = (Map.Entry)var7.next();
            ResourceLocation resourceLocation = registry.getKey((Structure)entry.getKey());
            compoundTag2.put(resourceLocation.toString(), ((StructureStart)entry.getValue()).createTag(structurePieceSerializationContext, chunkPos));
        }

        compoundTag.put("starts", compoundTag2);
        CompoundTag compoundTag3 = new CompoundTag();
        Iterator var12 = map2.entrySet().iterator();

        while(var12.hasNext()) {
            Map.Entry<Structure, LongSet> entry2 = (Map.Entry)var12.next();
            if (!((LongSet)entry2.getValue()).isEmpty()) {
                ResourceLocation resourceLocation2 = registry.getKey((Structure)entry2.getKey());
                compoundTag3.put(resourceLocation2.toString(), new LongArrayTag((LongSet)entry2.getValue()));
            }
        }

        compoundTag.put("References", compoundTag3);
        return compoundTag;
    }

    private static Map<Structure, StructureStart> unpackStructureStart(StructurePieceSerializationContext structurePieceSerializationContext, CompoundTag compoundTag, long l) {
        Map<Structure, StructureStart> map = Maps.newHashMap();
        Registry<Structure> registry = structurePieceSerializationContext.registryAccess().registryOrThrow(Registries.STRUCTURE);
        CompoundTag compoundTag2 = compoundTag.getCompound("starts");
        Iterator var7 = compoundTag2.getAllKeys().iterator();

        while(var7.hasNext()) {
            String string = (String)var7.next();
            ResourceLocation resourceLocation = ResourceLocation.tryParse(string);
            Structure structure = (Structure)registry.get(resourceLocation);
            if (structure == null) {
                LOGGER.error((String)"Unknown structure start: {}", (Object)resourceLocation);
            } else {
                StructureStart structureStart = StructureStart.loadStaticStart(structurePieceSerializationContext, compoundTag2.getCompound(string), l);
                if (structureStart != null) {
                    map.put(structure, structureStart);
                }
            }
        }

        return map;
    }

    private static Map<Structure, LongSet> unpackStructureReferences(RegistryAccess registryAccess, ChunkPos chunkPos, CompoundTag compoundTag) {
        Map<Structure, LongSet> map = Maps.newHashMap();
        Registry<Structure> registry = registryAccess.registryOrThrow(Registries.STRUCTURE);
        CompoundTag compoundTag2 = compoundTag.getCompound("References");
        Iterator var6 = compoundTag2.getAllKeys().iterator();

        while(var6.hasNext()) {
            String string = (String)var6.next();
            ResourceLocation resourceLocation = ResourceLocation.tryParse(string);
            Structure structure = (Structure)registry.get(resourceLocation);
            if (structure == null) {
                LOGGER.warn((String)"Found reference to unknown structure '{}' in chunk {}, discarding", (Object)resourceLocation, (Object)chunkPos);
            } else {
                long[] ls = compoundTag2.getLongArray(string);
                if (ls.length != 0) {
                    map.put(structure, new LongOpenHashSet(Arrays.stream(ls).filter((l) -> {
                        ChunkPos chunkPos2 = new ChunkPos(l);
                        if (chunkPos2.getChessboardDistance(chunkPos) > 8) {
                            LOGGER.warn("Found invalid structure reference [ {} @ {} ] for chunk {}.", resourceLocation, chunkPos2, chunkPos);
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

    public static ListTag packOffsets(ShortList[] shortLists) {
        ListTag listTag = new ListTag();
        ShortList[] var2 = shortLists;
        int var3 = shortLists.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            ShortList shortList = var2[var4];
            ListTag listTag2 = new ListTag();
            if (shortList != null) {
                ShortListIterator var7 = shortList.iterator();

                while(var7.hasNext()) {
                    Short short_ = (Short)var7.next();
                    listTag2.add(ShortTag.valueOf(short_));
                }
            }

            listTag.add(listTag2);
        }

        return listTag;
    }

    static {
        BLOCK_STATE_CODEC = PalettedContainer.codecRW(Block.BLOCK_STATE_REGISTRY, BlockState.CODEC, PalettedContainer.Strategy.SECTION_STATES, Blocks.AIR.defaultBlockState());
        LOGGER = LogUtils.getLogger();
    }
}

