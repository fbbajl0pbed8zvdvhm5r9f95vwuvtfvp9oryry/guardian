package net.minecraft.world.level.chunk.storage;

import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ChunkTickList;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.TickList;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkBiomeContainer;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.ProtoTickList;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChunkSerializer {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final String TAG_UPGRADE_DATA = "UpgradeData";

    public static ProtoChunk read(ServerLevel level, StructureManager templateManager, PoiManager poiManager, ChunkPos pos, CompoundTag compound) {
        ChunkGenerator chunkGenerator = level.getChunkSource().getGenerator();
        BiomeSource biomeSource = chunkGenerator.getBiomeSource();
        CompoundTag compoundTag = compound.getCompound("Level");
        ChunkPos chunkPos = new ChunkPos(compoundTag.getInt("xPos"), compoundTag.getInt("zPos"));
        if (!Objects.equals(pos, chunkPos)) {
            LOGGER.error("Chunk file at {} is in the wrong location; relocating. (Expected {}, got {})", pos, pos, chunkPos);
        }

        ChunkBiomeContainer chunkBiomeContainer = new ChunkBiomeContainer(
            level.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY),
            level,
            pos,
            biomeSource,
            compoundTag.contains("Biomes", 11) ? compoundTag.getIntArray("Biomes") : null
        );
        UpgradeData upgradeData = compoundTag.contains("UpgradeData", 10) ? new UpgradeData(compoundTag.getCompound("UpgradeData"), level) : UpgradeData.EMPTY;
        ProtoTickList<Block> protoTickList = new ProtoTickList<>(
            block -> block == null || block.defaultBlockState().isAir(), pos, compoundTag.getList("ToBeTicked", 9), level
        );
        ProtoTickList<Fluid> protoTickList2 = new ProtoTickList<>(
            fluid -> fluid == null || fluid == Fluids.EMPTY, pos, compoundTag.getList("LiquidsToBeTicked", 9), level
        );
        boolean bl = compoundTag.getBoolean("isLightOn");
        ListTag listTag = compoundTag.getList("Sections", 10);
        int i = level.getSectionsCount();
        LevelChunkSection[] levelChunkSections = new LevelChunkSection[i];
        boolean bl2 = level.dimensionType().hasSkyLight();
        ChunkSource chunkSource = level.getChunkSource();
        LevelLightEngine levelLightEngine = chunkSource.getLightEngine();
        if (bl) {
            levelLightEngine.retainData(pos, true);
        }

        for (int j = 0; j < listTag.size(); j++) {
            CompoundTag compoundTag2 = listTag.getCompound(j);
            int k = compoundTag2.getByte("Y");
            if (compoundTag2.contains("Palette", 9) && compoundTag2.contains("BlockStates", 12)) {
                LevelChunkSection levelChunkSection = new LevelChunkSection(k);
                levelChunkSection.getStates().read(compoundTag2.getList("Palette", 10), compoundTag2.getLongArray("BlockStates"));
                levelChunkSection.recalcBlockCounts();
                if (!levelChunkSection.isEmpty()) {
                    levelChunkSections[level.getSectionIndexFromSectionY(k)] = levelChunkSection;
                }

                poiManager.checkConsistencyWithBlocks(pos, levelChunkSection);
            }

            if (bl) {
                if (compoundTag2.contains("BlockLight", 7)) {
                    levelLightEngine.queueSectionData(LightLayer.BLOCK, SectionPos.of(pos, k), new DataLayer(compoundTag2.getByteArray("BlockLight")), true);
                }

                if (bl2 && compoundTag2.contains("SkyLight", 7)) {
                    levelLightEngine.queueSectionData(LightLayer.SKY, SectionPos.of(pos, k), new DataLayer(compoundTag2.getByteArray("SkyLight")), true);
                }
            }
        }

        long l = compoundTag.getLong("InhabitedTime");
        ChunkStatus.ChunkType chunkType = getChunkTypeFromTag(compound);
        ChunkAccess chunkAccess;
        if (chunkType == ChunkStatus.ChunkType.LEVELCHUNK) {
            TickList<Block> tickList;
            if (compoundTag.contains("TileTicks", 9)) {
                tickList = ChunkTickList.create(compoundTag.getList("TileTicks", 10), Registry.BLOCK::getKey, Registry.BLOCK::get);
            } else {
                tickList = protoTickList;
            }

            TickList<Fluid> tickList3;
            if (compoundTag.contains("LiquidTicks", 9)) {
                tickList3 = ChunkTickList.create(compoundTag.getList("LiquidTicks", 10), Registry.FLUID::getKey, Registry.FLUID::get);
            } else {
                tickList3 = protoTickList2;
            }

            chunkAccess = new LevelChunk(
                level.getLevel(),
                pos,
                chunkBiomeContainer,
                upgradeData,
                tickList,
                tickList3,
                l,
                levelChunkSections,
                levelChunk -> postLoadChunk(level, compoundTag, levelChunk)
            );
        } else {
            ProtoChunk protoChunk = new ProtoChunk(pos, upgradeData, levelChunkSections, protoTickList, protoTickList2, level);
            protoChunk.setBiomes(chunkBiomeContainer);
            chunkAccess = protoChunk;
            chunkAccess.setInhabitedTime(l);
            protoChunk.setStatus(ChunkStatus.byName(compoundTag.getString("Status")));
            if (chunkAccess.getStatus().isOrAfter(ChunkStatus.FEATURES)) {
                protoChunk.setLightEngine(levelLightEngine);
            }

            if (!bl && chunkAccess.getStatus().isOrAfter(ChunkStatus.LIGHT)) {
                for (BlockPos blockPos : BlockPos.betweenClosed(
                    pos.getMinBlockX(), level.getMinBuildHeight(), pos.getMinBlockZ(), pos.getMaxBlockX(), level.getMaxBuildHeight() - 1, pos.getMaxBlockZ()
                )) {
                    if (chunkAccess.getBlockState(blockPos).getLightEmission() != 0) {
                        protoChunk.addLight(blockPos);
                    }
                }
            }
        }

        chunkAccess.setLightCorrect(bl);
        CompoundTag compoundTag3 = compoundTag.getCompound("Heightmaps");
        EnumSet<Heightmap.Types> enumSet = EnumSet.noneOf(Heightmap.Types.class);

        for (Heightmap.Types types : chunkAccess.getStatus().heightmapsAfter()) {
            String string = types.getSerializationKey();
            if (compoundTag3.contains(string, 12)) {
                chunkAccess.setHeightmap(types, compoundTag3.getLongArray(string));
            } else {
                enumSet.add(types);
            }
        }

        Heightmap.primeHeightmaps(chunkAccess, enumSet);
        CompoundTag compoundTag4 = compoundTag.getCompound("Structures");
        chunkAccess.setAllStarts(unpackStructureStart(level, compoundTag4, level.getSeed()));
        chunkAccess.setAllReferences(unpackStructureReferences(pos, compoundTag4));
        if (compoundTag.getBoolean("shouldSave")) {
            chunkAccess.setUnsaved(true);
        }

        ListTag listTag2 = compoundTag.getList("PostProcessing", 9);

        for (int m = 0; m < listTag2.size(); m++) {
            ListTag listTag3 = listTag2.getList(m);

            for (int n = 0; n < listTag3.size(); n++) {
                chunkAccess.addPackedPostProcess(listTag3.getShort(n), m);
            }
        }

        if (chunkType == ChunkStatus.ChunkType.LEVELCHUNK) {
            return new ImposterProtoChunk((LevelChunk)chunkAccess);
        }

        ProtoChunk protoChunk2 = (ProtoChunk)chunkAccess;
        ListTag listTag4 = compoundTag.getList("Entities", 10);

        for (int o = 0; o < listTag4.size(); o++) {
            protoChunk2.addEntity(listTag4.getCompound(o));
        }

        ListTag listTag5 = compoundTag.getList("TileEntities", 10);

        for (int p = 0; p < listTag5.size(); p++) {
            CompoundTag compoundTag5 = listTag5.getCompound(p);
            chunkAccess.setBlockEntityNbt(compoundTag5);
        }

        ListTag listTag6 = compoundTag.getList("Lights", 9);

        for (int q = 0; q < listTag6.size(); q++) {
            ListTag listTag7 = listTag6.getList(q);

            for (int r = 0; r < listTag7.size(); r++) {
                protoChunk2.addLight(listTag7.getShort(r), q);
            }
        }

        CompoundTag compoundTag6 = compoundTag.getCompound("CarvingMasks");

        for (String string2 : compoundTag6.getAllKeys()) {
            GenerationStep.Carving carving = GenerationStep.Carving.valueOf(string2);
            protoChunk2.setCarvingMask(carving, BitSet.valueOf(compoundTag6.getByteArray(string2)));
        }

        return protoChunk2;
    }

    public static CompoundTag write(ServerLevel level, ChunkAccess chunk) {
        ChunkPos chunkPos = chunk.getPos();
        CompoundTag compoundTag = new CompoundTag();
        CompoundTag compoundTag2 = new CompoundTag();
        compoundTag.putInt("DataVersion", SharedConstants.getCurrentVersion().getWorldVersion());
        compoundTag.put("Level", compoundTag2);
        compoundTag2.putInt("xPos", chunkPos.x);
        compoundTag2.putInt("zPos", chunkPos.z);
        compoundTag2.putLong("LastUpdate", level.getGameTime());
        compoundTag2.putLong("InhabitedTime", chunk.getInhabitedTime());
        compoundTag2.putString("Status", chunk.getStatus().getName());
        UpgradeData upgradeData = chunk.getUpgradeData();
        if (!upgradeData.isEmpty()) {
            compoundTag2.put("UpgradeData", upgradeData.write());
        }

        LevelChunkSection[] levelChunkSections = chunk.getSections();
        ListTag listTag = new ListTag();
        LevelLightEngine levelLightEngine = level.getChunkSource().getLightEngine();
        boolean bl = chunk.isLightCorrect();

        for (int i = levelLightEngine.getMinLightSection(); i < levelLightEngine.getMaxLightSection(); i++) {
            int j = i;
            LevelChunkSection levelChunkSection = Arrays.stream(levelChunkSections)
                .filter(levelChunkSectionx -> levelChunkSectionx != null && SectionPos.blockToSectionCoord(levelChunkSectionx.bottomBlockY()) == j)
                .findFirst()
                .orElse(LevelChunk.EMPTY_SECTION);
            DataLayer dataLayer = levelLightEngine.getLayerListener(LightLayer.BLOCK).getDataLayerData(SectionPos.of(chunkPos, j));
            DataLayer dataLayer2 = levelLightEngine.getLayerListener(LightLayer.SKY).getDataLayerData(SectionPos.of(chunkPos, j));
            if (levelChunkSection != LevelChunk.EMPTY_SECTION || dataLayer != null || dataLayer2 != null) {
                CompoundTag compoundTag3 = new CompoundTag();
                compoundTag3.putByte("Y", (byte)(j & 0xFF));
                if (levelChunkSection != LevelChunk.EMPTY_SECTION) {
                    levelChunkSection.getStates().write(compoundTag3, "Palette", "BlockStates");
                }

                if (dataLayer != null && !dataLayer.isEmpty()) {
                    compoundTag3.putByteArray("BlockLight", dataLayer.getData());
                }

                if (dataLayer2 != null && !dataLayer2.isEmpty()) {
                    compoundTag3.putByteArray("SkyLight", dataLayer2.getData());
                }

                listTag.add(compoundTag3);
            }
        }

        compoundTag2.put("Sections", listTag);
        if (bl) {
            compoundTag2.putBoolean("isLightOn", true);
        }

        ChunkBiomeContainer chunkBiomeContainer = chunk.getBiomes();
        if (chunkBiomeContainer != null) {
            compoundTag2.putIntArray("Biomes", chunkBiomeContainer.writeBiomes());
        }

        ListTag listTag2 = new ListTag();

        for (BlockPos blockPos : chunk.getBlockEntitiesPos()) {
            CompoundTag compoundTag4 = chunk.getBlockEntityNbtForSaving(blockPos);
            if (compoundTag4 != null) {
                listTag2.add(compoundTag4);
            }
        }

        compoundTag2.put("TileEntities", listTag2);
        if (chunk.getStatus().getChunkType() == ChunkStatus.ChunkType.PROTOCHUNK) {
            ProtoChunk protoChunk = (ProtoChunk)chunk;
            ListTag listTag3 = new ListTag();
            listTag3.addAll(protoChunk.getEntities());
            compoundTag2.put("Entities", listTag3);
            compoundTag2.put("Lights", packOffsets(protoChunk.getPackedLights()));
            CompoundTag compoundTag5 = new CompoundTag();

            for (GenerationStep.Carving carving : GenerationStep.Carving.values()) {
                BitSet bitSet = protoChunk.getCarvingMask(carving);
                if (bitSet != null) {
                    compoundTag5.putByteArray(carving.toString(), bitSet.toByteArray());
                }
            }

            compoundTag2.put("CarvingMasks", compoundTag5);
        }

        TickList<Block> tickList = chunk.getBlockTicks();
        if (tickList instanceof ProtoTickList) {
            compoundTag2.put("ToBeTicked", ((ProtoTickList)tickList).save());
        } else if (tickList instanceof ChunkTickList) {
            compoundTag2.put("TileTicks", ((ChunkTickList)tickList).save());
        } else {
            compoundTag2.put("TileTicks", level.getBlockTicks().save(chunkPos));
        }

        TickList<Fluid> tickList2 = chunk.getLiquidTicks();
        if (tickList2 instanceof ProtoTickList) {
            compoundTag2.put("LiquidsToBeTicked", ((ProtoTickList)tickList2).save());
        } else if (tickList2 instanceof ChunkTickList) {
            compoundTag2.put("LiquidTicks", ((ChunkTickList)tickList2).save());
        } else {
            compoundTag2.put("LiquidTicks", level.getLiquidTicks().save(chunkPos));
        }

        compoundTag2.put("PostProcessing", packOffsets(chunk.getPostProcessing()));
        CompoundTag compoundTag6 = new CompoundTag();

        for (Entry<Heightmap.Types, Heightmap> entry : chunk.getHeightmaps()) {
            if (chunk.getStatus().heightmapsAfter().contains(entry.getKey())) {
                compoundTag6.put(entry.getKey().getSerializationKey(), new LongArrayTag(entry.getValue().getRawData()));
            }
        }

        compoundTag2.put("Heightmaps", compoundTag6);
        compoundTag2.put("Structures", packStructureData(level, chunkPos, chunk.getAllStarts(), chunk.getAllReferences()));
        return compoundTag;
    }

    public static ChunkStatus.ChunkType getChunkTypeFromTag(@Nullable CompoundTag chunkNBT) {
        if (chunkNBT != null) {
            ChunkStatus chunkStatus = ChunkStatus.byName(chunkNBT.getCompound("Level").getString("Status"));
            if (chunkStatus != null) {
                return chunkStatus.getChunkType();
            }
        }

        return ChunkStatus.ChunkType.PROTOCHUNK;
    }

    private static void postLoadChunk(ServerLevel level, CompoundTag tag, LevelChunk chunk) {
        if (tag.contains("Entities", 9)) {
            ListTag listTag = tag.getList("Entities", 10);
            if (!listTag.isEmpty()) {
                level.addLegacyChunkEntities(EntityType.loadEntitiesRecursive(listTag, level));
            }
        }

        ListTag listTag2 = tag.getList("TileEntities", 10);

        for (int i = 0; i < listTag2.size(); i++) {
            CompoundTag compoundTag = listTag2.getCompound(i);
            boolean bl = compoundTag.getBoolean("keepPacked");
            if (bl) {
                chunk.setBlockEntityNbt(compoundTag);
            } else {
                BlockPos blockPos = new BlockPos(compoundTag.getInt("x"), compoundTag.getInt("y"), compoundTag.getInt("z"));
                BlockEntity blockEntity = BlockEntity.loadStatic(blockPos, chunk.getBlockState(blockPos), compoundTag);
                if (blockEntity != null) {
                    chunk.setBlockEntity(blockEntity);
                }
            }
        }
    }

    private static CompoundTag packStructureData(
        ServerLevel level, ChunkPos pos, Map<StructureFeature<?>, StructureStart<?>> structureMap, Map<StructureFeature<?>, LongSet> referenceMap
    ) {
        CompoundTag compoundTag = new CompoundTag();
        CompoundTag compoundTag2 = new CompoundTag();

        for (Entry<StructureFeature<?>, StructureStart<?>> entry : structureMap.entrySet()) {
            compoundTag2.put(entry.getKey().getFeatureName(), entry.getValue().createTag(level, pos));
        }

        compoundTag.put("Starts", compoundTag2);
        CompoundTag compoundTag3 = new CompoundTag();

        for (Entry<StructureFeature<?>, LongSet> entry2 : referenceMap.entrySet()) {
            compoundTag3.put(entry2.getKey().getFeatureName(), new LongArrayTag(entry2.getValue()));
        }

        compoundTag.put("References", compoundTag3);
        return compoundTag;
    }

    private static Map<StructureFeature<?>, StructureStart<?>> unpackStructureStart(ServerLevel level, CompoundTag tag, long seed) {
        Map<StructureFeature<?>, StructureStart<?>> map = Maps.newHashMap();
        CompoundTag compoundTag = tag.getCompound("Starts");

        for (String string : compoundTag.getAllKeys()) {
            String string2 = string.toLowerCase(Locale.ROOT);
            StructureFeature<?> structureFeature = StructureFeature.STRUCTURES_REGISTRY.get(string2);
            if (structureFeature == null) {
                LOGGER.error("Unknown structure start: {}", string2);
            } else {
                StructureStart<?> structureStart = StructureFeature.loadStaticStart(level, compoundTag.getCompound(string), seed);
                if (structureStart != null) {
                    map.put(structureFeature, structureStart);
                }
            }
        }

        return map;
    }

    private static Map<StructureFeature<?>, LongSet> unpackStructureReferences(ChunkPos pos, CompoundTag tag) {
        Map<StructureFeature<?>, LongSet> map = Maps.newHashMap();
        CompoundTag compoundTag = tag.getCompound("References");

        for (String string : compoundTag.getAllKeys()) {
            String string2 = string.toLowerCase(Locale.ROOT);
            StructureFeature<?> structureFeature = StructureFeature.STRUCTURES_REGISTRY.get(string2);
            if (structureFeature == null) {
                LOGGER.warn("Found reference to unknown structure '{}' in chunk {}, discarding", string2, pos);
            } else {
                map.put(structureFeature, new LongOpenHashSet(Arrays.stream(compoundTag.getLongArray(string)).filter(l -> {
                    ChunkPos chunkPos2 = new ChunkPos(l);
                    if (chunkPos2.getChessboardDistance(pos) > 8) {
                        LOGGER.warn("Found invalid structure reference [ {} @ {} ] for chunk {}.", string2, chunkPos2, pos);
                        return false;
                    } else {
                        return true;
                    }
                }).toArray()));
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

