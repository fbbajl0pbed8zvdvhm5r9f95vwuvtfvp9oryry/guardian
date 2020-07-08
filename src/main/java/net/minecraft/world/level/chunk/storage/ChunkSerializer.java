package net.minecraft.world.level.chunk.storage;

import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.shorts.ShortList;
import it.unimi.dsi.fastutil.shorts.ShortListIterator;
import java.util.Arrays;
import java.util.BitSet;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ChunkTickList;
import net.minecraft.world.level.Level;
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

    public static ProtoChunk read(ServerLevel serverLevel, StructureManager structureManager, PoiManager poiManager, ChunkPos chunkPos, CompoundTag compoundTag) {
        ChunkGenerator chunkGenerator = serverLevel.getChunkSource().getGenerator();
        BiomeSource biomeSource = chunkGenerator.getBiomeSource();
        CompoundTag compoundTag2 = compoundTag.getCompound("Level");
        ChunkPos chunkPos2 = new ChunkPos(compoundTag2.getInt("xPos"), compoundTag2.getInt("zPos"));
        if (!Objects.equals(chunkPos, chunkPos2)) {
            LOGGER.error((String)"Chunk file at {} is in the wrong location; relocating. (Expected {}, got {})", (Object)chunkPos, chunkPos, chunkPos2);
        }

        ChunkBiomeContainer chunkBiomeContainer = new ChunkBiomeContainer(serverLevel.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY), chunkPos, biomeSource, compoundTag2.contains("Biomes", 11) ? compoundTag2.getIntArray("Biomes") : null);
        UpgradeData upgradeData = compoundTag2.contains("UpgradeData", 10) ? new UpgradeData(compoundTag2.getCompound("UpgradeData")) : UpgradeData.EMPTY;
        ProtoTickList<Block> protoTickList = new ProtoTickList((block) -> {
            return block == null || block.defaultBlockState().isAir();
        }, chunkPos, compoundTag2.getList("ToBeTicked", 9));
        ProtoTickList<Fluid> protoTickList2 = new ProtoTickList((fluid) -> {
            return fluid == null || fluid == Fluids.EMPTY;
        }, chunkPos, compoundTag2.getList("LiquidsToBeTicked", 9));
        boolean bl = compoundTag2.getBoolean("isLightOn");
        ListTag listTag = compoundTag2.getList("Sections", 10);
        int i = true;
        LevelChunkSection[] levelChunkSections = new LevelChunkSection[16];
        boolean bl2 = serverLevel.dimensionType().hasSkyLight();
        ChunkSource chunkSource = serverLevel.getChunkSource();
        LevelLightEngine levelLightEngine = chunkSource.getLightEngine();
        if (bl) {
            levelLightEngine.retainData(chunkPos, true);
        }

        for(int j = 0; j < listTag.size(); ++j) {
            CompoundTag compoundTag3 = listTag.getCompound(j);
            int k = compoundTag3.getByte("Y");
            if (compoundTag3.contains("Palette", 9) && compoundTag3.contains("BlockStates", 12)) {
                LevelChunkSection levelChunkSection = new LevelChunkSection(k << 4);
                levelChunkSection.getStates().read(compoundTag3.getList("Palette", 10), compoundTag3.getLongArray("BlockStates"));
                levelChunkSection.recalcBlockCounts();
                if (!levelChunkSection.isEmpty()) {
                    levelChunkSections[k] = levelChunkSection;
                }

                poiManager.checkConsistencyWithBlocks(chunkPos, levelChunkSection);
            }

            if (bl) {
                if (compoundTag3.contains("BlockLight", 7)) {
                    levelLightEngine.queueSectionData(LightLayer.BLOCK, SectionPos.of(chunkPos, k), new DataLayer(compoundTag3.getByteArray("BlockLight")), true);
                }

                if (bl2 && compoundTag3.contains("SkyLight", 7)) {
                    levelLightEngine.queueSectionData(LightLayer.SKY, SectionPos.of(chunkPos, k), new DataLayer(compoundTag3.getByteArray("SkyLight")), true);
                }
            }
        }

        long l = compoundTag2.getLong("InhabitedTime");
        ChunkStatus.ChunkType chunkType = getChunkTypeFromTag(compoundTag);
        Object chunkAccess2;
        if (chunkType == ChunkStatus.ChunkType.LEVELCHUNK) {
            ListTag var10000;
            Function var10001;
            DefaultedRegistry var10002;
            Object tickList2;
            if (compoundTag2.contains("TileTicks", 9)) {
                var10000 = compoundTag2.getList("TileTicks", 10);
                var10001 = Registry.BLOCK::getKey;
                var10002 = Registry.BLOCK;
                var10002.getClass();
                tickList2 = ChunkTickList.create(var10000, var10001, var10002::get);
            } else {
                tickList2 = protoTickList;
            }

            Object tickList4;
            if (compoundTag2.contains("LiquidTicks", 9)) {
                var10000 = compoundTag2.getList("LiquidTicks", 10);
                var10001 = Registry.FLUID::getKey;
                var10002 = Registry.FLUID;
                var10002.getClass();
                tickList4 = ChunkTickList.create(var10000, var10001, var10002::get);
            } else {
                tickList4 = protoTickList2;
            }

            chunkAccess2 = new LevelChunk(serverLevel.getLevel(), chunkPos, chunkBiomeContainer, upgradeData, (TickList)tickList2, (TickList)tickList4, l, levelChunkSections, (levelChunk) -> {
                postLoadChunk(compoundTag2, levelChunk);
            });
        } else {
            ProtoChunk protoChunk = new ProtoChunk(chunkPos, upgradeData, levelChunkSections, protoTickList, protoTickList2);
            protoChunk.setBiomes(chunkBiomeContainer);
            chunkAccess2 = protoChunk;
            protoChunk.setInhabitedTime(l);
            protoChunk.setStatus(ChunkStatus.byName(compoundTag2.getString("Status")));
            if (protoChunk.getStatus().isOrAfter(ChunkStatus.FEATURES)) {
                protoChunk.setLightEngine(levelLightEngine);
            }

            if (!bl && protoChunk.getStatus().isOrAfter(ChunkStatus.LIGHT)) {
                Iterator var41 = BlockPos.betweenClosed(chunkPos.getMinBlockX(), 0, chunkPos.getMinBlockZ(), chunkPos.getMaxBlockX(), 255, chunkPos.getMaxBlockZ()).iterator();

                while(var41.hasNext()) {
                    BlockPos blockPos = (BlockPos)var41.next();
                    if (((ChunkAccess)chunkAccess2).getBlockState(blockPos).getLightEmission() != 0) {
                        protoChunk.addLight(blockPos);
                    }
                }
            }
        }

        ((ChunkAccess)chunkAccess2).setLightCorrect(bl);
        CompoundTag compoundTag4 = compoundTag2.getCompound("Heightmaps");
        EnumSet<Heightmap.Types> enumSet = EnumSet.noneOf(Heightmap.Types.class);
        Iterator var43 = ((ChunkAccess)chunkAccess2).getStatus().heightmapsAfter().iterator();

        while(var43.hasNext()) {
            Heightmap.Types types = (Heightmap.Types)var43.next();
            String string = types.getSerializationKey();
            if (compoundTag4.contains(string, 12)) {
                ((ChunkAccess)chunkAccess2).setHeightmap(types, compoundTag4.getLongArray(string));
            } else {
                enumSet.add(types);
            }
        }

        Heightmap.primeHeightmaps((ChunkAccess)chunkAccess2, enumSet);
        CompoundTag compoundTag5 = compoundTag2.getCompound("Structures");
        ((ChunkAccess)chunkAccess2).setAllStarts(unpackStructureStart(structureManager, compoundTag5, serverLevel.getSeed()));
        ((ChunkAccess)chunkAccess2).setAllReferences(unpackStructureReferences(chunkPos, compoundTag5));
        if (compoundTag2.getBoolean("shouldSave")) {
            ((ChunkAccess)chunkAccess2).setUnsaved(true);
        }

        ListTag listTag2 = compoundTag2.getList("PostProcessing", 9);

        ListTag listTag4;
        int o;
        for(int m = 0; m < listTag2.size(); ++m) {
            listTag4 = listTag2.getList(m);

            for(o = 0; o < listTag4.size(); ++o) {
                ((ChunkAccess)chunkAccess2).addPackedPostProcess(listTag4.getShort(o), m);
            }
        }

        if (chunkType == ChunkStatus.ChunkType.LEVELCHUNK) {
            return new ImposterProtoChunk((LevelChunk)chunkAccess2);
        } else {
            ProtoChunk protoChunk2 = (ProtoChunk)chunkAccess2;
            listTag4 = compoundTag2.getList("Entities", 10);

            for(o = 0; o < listTag4.size(); ++o) {
                protoChunk2.addEntity(listTag4.getCompound(o));
            }

            ListTag listTag5 = compoundTag2.getList("TileEntities", 10);

            CompoundTag compoundTag7;
            for(int p = 0; p < listTag5.size(); ++p) {
                compoundTag7 = listTag5.getCompound(p);
                ((ChunkAccess)chunkAccess2).setBlockEntityNbt(compoundTag7);
            }

            ListTag listTag6 = compoundTag2.getList("Lights", 9);

            for(int q = 0; q < listTag6.size(); ++q) {
                ListTag listTag7 = listTag6.getList(q);

                for(int r = 0; r < listTag7.size(); ++r) {
                    protoChunk2.addLight(listTag7.getShort(r), q);
                }
            }

            compoundTag7 = compoundTag2.getCompound("CarvingMasks");
            Iterator var51 = compoundTag7.getAllKeys().iterator();

            while(var51.hasNext()) {
                String string2 = (String)var51.next();
                GenerationStep.Carving carving = GenerationStep.Carving.valueOf(string2);
                protoChunk2.setCarvingMask(carving, BitSet.valueOf(compoundTag7.getByteArray(string2)));
            }

            return protoChunk2;
        }
    }

    public static CompoundTag write(ServerLevel serverLevel, ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        CompoundTag compoundTag = new CompoundTag();
        CompoundTag compoundTag2 = new CompoundTag();
        compoundTag.putInt("DataVersion", SharedConstants.getCurrentVersion().getWorldVersion());
        compoundTag.put("Level", compoundTag2);
        compoundTag2.putInt("xPos", chunkPos.x);
        compoundTag2.putInt("zPos", chunkPos.z);
        compoundTag2.putLong("LastUpdate", serverLevel.getGameTime());
        compoundTag2.putLong("InhabitedTime", chunkAccess.getInhabitedTime());
        compoundTag2.putString("Status", chunkAccess.getStatus().getName());
        UpgradeData upgradeData = chunkAccess.getUpgradeData();
        if (!upgradeData.isEmpty()) {
            compoundTag2.put("UpgradeData", upgradeData.write());
        }

        LevelChunkSection[] levelChunkSections = chunkAccess.getSections();
        ListTag listTag = new ListTag();
        LevelLightEngine levelLightEngine = serverLevel.getChunkSource().getLightEngine();
        boolean bl = chunkAccess.isLightCorrect();

        CompoundTag compoundTag7;
        for(int i = -1; i < 17; ++i) {
            LevelChunkSection levelChunkSection = (LevelChunkSection)Arrays.stream(levelChunkSections).filter((levelChunkSectionx) -> {
                return levelChunkSectionx != null && levelChunkSectionx.bottomBlockY() >> 4 == i;
            }).findFirst().orElse(LevelChunk.EMPTY_SECTION);
            DataLayer dataLayer = levelLightEngine.getLayerListener(LightLayer.BLOCK).getDataLayerData(SectionPos.of(chunkPos, i));
            DataLayer dataLayer2 = levelLightEngine.getLayerListener(LightLayer.SKY).getDataLayerData(SectionPos.of(chunkPos, i));
            if (levelChunkSection != LevelChunk.EMPTY_SECTION || dataLayer != null || dataLayer2 != null) {
                compoundTag7 = new CompoundTag();
                compoundTag7.putByte("Y", (byte)(i & 255));
                if (levelChunkSection != LevelChunk.EMPTY_SECTION) {
                    levelChunkSection.getStates().write(compoundTag7, "Palette", "BlockStates");
                }

                if (dataLayer != null && !dataLayer.isEmpty()) {
                    compoundTag7.putByteArray("BlockLight", dataLayer.getData());
                }

                if (dataLayer2 != null && !dataLayer2.isEmpty()) {
                    compoundTag7.putByteArray("SkyLight", dataLayer2.getData());
                }

                listTag.add(compoundTag7);
            }
        }

        compoundTag2.put("Sections", listTag);
        if (bl) {
            compoundTag2.putBoolean("isLightOn", true);
        }

        ChunkBiomeContainer chunkBiomeContainer = chunkAccess.getBiomes();
        if (chunkBiomeContainer != null) {
            compoundTag2.putIntArray("Biomes", chunkBiomeContainer.writeBiomes());
        }

        ListTag listTag2 = new ListTag();
        Iterator var21 = chunkAccess.getBlockEntitiesPos().iterator();

        CompoundTag compoundTag6;
        while(var21.hasNext()) {
            BlockPos blockPos = (BlockPos)var21.next();
            compoundTag6 = chunkAccess.getBlockEntityNbtForSaving(blockPos);
            if (compoundTag6 != null) {
                listTag2.add(compoundTag6);
            }
        }

        compoundTag2.put("TileEntities", listTag2);
        ListTag listTag3 = new ListTag();
        if (chunkAccess.getStatus().getChunkType() == ChunkStatus.ChunkType.LEVELCHUNK) {
            LevelChunk levelChunk = (LevelChunk)chunkAccess;
            levelChunk.setLastSaveHadEntities(false);

            for(int k = 0; k < levelChunk.getEntitySections().length; ++k) {
                Iterator var29 = levelChunk.getEntitySections()[k].iterator();

                while(var29.hasNext()) {
                    Entity entity = (Entity)var29.next();
                    CompoundTag compoundTag5 = new CompoundTag();
                    if (entity.save(compoundTag5)) {
                        levelChunk.setLastSaveHadEntities(true);
                        listTag3.add(compoundTag5);
                    }
                }
            }
        } else {
            ProtoChunk protoChunk = (ProtoChunk)chunkAccess;
            listTag3.addAll(protoChunk.getEntities());
            compoundTag2.put("Lights", packOffsets(protoChunk.getPackedLights()));
            compoundTag6 = new CompoundTag();
            GenerationStep.Carving[] var30 = GenerationStep.Carving.values();
            int var32 = var30.length;

            for(int var34 = 0; var34 < var32; ++var34) {
                GenerationStep.Carving carving = var30[var34];
                BitSet bitSet = protoChunk.getCarvingMask(carving);
                if (bitSet != null) {
                    compoundTag6.putByteArray(carving.toString(), bitSet.toByteArray());
                }
            }

            compoundTag2.put("CarvingMasks", compoundTag6);
        }

        compoundTag2.put("Entities", listTag3);
        TickList<Block> tickList = chunkAccess.getBlockTicks();
        if (tickList instanceof ProtoTickList) {
            compoundTag2.put("ToBeTicked", ((ProtoTickList)tickList).save());
        } else if (tickList instanceof ChunkTickList) {
            compoundTag2.put("TileTicks", ((ChunkTickList)tickList).save());
        } else {
            compoundTag2.put("TileTicks", serverLevel.getBlockTicks().save(chunkPos));
        }

        TickList<Fluid> tickList2 = chunkAccess.getLiquidTicks();
        if (tickList2 instanceof ProtoTickList) {
            compoundTag2.put("LiquidsToBeTicked", ((ProtoTickList)tickList2).save());
        } else if (tickList2 instanceof ChunkTickList) {
            compoundTag2.put("LiquidTicks", ((ChunkTickList)tickList2).save());
        } else {
            compoundTag2.put("LiquidTicks", serverLevel.getLiquidTicks().save(chunkPos));
        }

        compoundTag2.put("PostProcessing", packOffsets(chunkAccess.getPostProcessing()));
        compoundTag7 = new CompoundTag();
        Iterator var33 = chunkAccess.getHeightmaps().iterator();

        while(var33.hasNext()) {
            Map.Entry<Heightmap.Types, Heightmap> entry = (Map.Entry)var33.next();
            if (chunkAccess.getStatus().heightmapsAfter().contains(entry.getKey())) {
                compoundTag7.put(((Heightmap.Types)entry.getKey()).getSerializationKey(), new LongArrayTag(((Heightmap)entry.getValue()).getRawData()));
            }
        }

        compoundTag2.put("Heightmaps", compoundTag7);
        compoundTag2.put("Structures", packStructureData(chunkPos, chunkAccess.getAllStarts(), chunkAccess.getAllReferences()));
        return compoundTag;
    }

    public static ChunkStatus.ChunkType getChunkTypeFromTag(@Nullable CompoundTag compoundTag) {
        if (compoundTag != null) {
            ChunkStatus chunkStatus = ChunkStatus.byName(compoundTag.getCompound("Level").getString("Status"));
            if (chunkStatus != null) {
                return chunkStatus.getChunkType();
            }
        }

        return ChunkStatus.ChunkType.PROTOCHUNK;
    }

    private static void postLoadChunk(CompoundTag compoundTag, LevelChunk levelChunk) {
        ListTag listTag = compoundTag.getList("Entities", 10);
        Level level = levelChunk.getLevel();

        for(int i = 0; i < listTag.size(); ++i) {
            CompoundTag compoundTag2 = listTag.getCompound(i);
            EntityType.loadEntityRecursive(compoundTag2, level, (entity) -> {
                levelChunk.addEntity(entity);
                return entity;
            });
            levelChunk.setLastSaveHadEntities(true);
        }

        ListTag listTag2 = compoundTag.getList("TileEntities", 10);

        for(int j = 0; j < listTag2.size(); ++j) {
            CompoundTag compoundTag3 = listTag2.getCompound(j);
            boolean bl = compoundTag3.getBoolean("keepPacked");
            if (bl) {
                levelChunk.setBlockEntityNbt(compoundTag3);
            } else {
                BlockPos blockPos = new BlockPos(compoundTag3.getInt("x"), compoundTag3.getInt("y"), compoundTag3.getInt("z"));
                BlockEntity blockEntity = BlockEntity.loadStatic(levelChunk.getBlockState(blockPos), compoundTag3);
                if (blockEntity != null) {
                    levelChunk.addBlockEntity(blockEntity);
                }
            }
        }

    }

    private static CompoundTag packStructureData(ChunkPos chunkPos, Map<StructureFeature<?>, StructureStart<?>> map, Map<StructureFeature<?>, LongSet> map2) {
        CompoundTag compoundTag = new CompoundTag();
        CompoundTag compoundTag2 = new CompoundTag();
        Iterator var5 = map.entrySet().iterator();

        while(var5.hasNext()) {
            Map.Entry<StructureFeature<?>, StructureStart<?>> entry = (Map.Entry)var5.next();
            compoundTag2.put(((StructureFeature)entry.getKey()).getFeatureName(), ((StructureStart)entry.getValue()).createTag(chunkPos.x, chunkPos.z));
        }

        compoundTag.put("Starts", compoundTag2);
        CompoundTag compoundTag3 = new CompoundTag();
        Iterator var9 = map2.entrySet().iterator();

        while(var9.hasNext()) {
            Map.Entry<StructureFeature<?>, LongSet> entry2 = (Map.Entry)var9.next();
            compoundTag3.put(((StructureFeature)entry2.getKey()).getFeatureName(), new LongArrayTag((LongSet)entry2.getValue()));
        }

        compoundTag.put("References", compoundTag3);
        return compoundTag;
    }

    private static Map<StructureFeature<?>, StructureStart<?>> unpackStructureStart(StructureManager structureManager, CompoundTag compoundTag, long l) {
        Map<StructureFeature<?>, StructureStart<?>> map = Maps.newHashMap();
        CompoundTag compoundTag2 = compoundTag.getCompound("Starts");
        Iterator var6 = compoundTag2.getAllKeys().iterator();

        while(var6.hasNext()) {
            String string = (String)var6.next();
            String string2 = string.toLowerCase(Locale.ROOT);
            StructureFeature<?> structureFeature = (StructureFeature)StructureFeature.STRUCTURES_REGISTRY.get(string2);
            if (structureFeature == null) {
                LOGGER.error((String)"Unknown structure start: {}", (Object)string2);
            } else {
                StructureStart<?> structureStart = StructureFeature.loadStaticStart(structureManager, compoundTag2.getCompound(string), l);
                if (structureStart != null) {
                    map.put(structureFeature, structureStart);
                }
            }
        }

        return map;
    }

    private static Map<StructureFeature<?>, LongSet> unpackStructureReferences(ChunkPos chunkPos, CompoundTag compoundTag) {
        Map<StructureFeature<?>, LongSet> map = Maps.newHashMap();
        CompoundTag compoundTag2 = compoundTag.getCompound("References");
        Iterator var4 = compoundTag2.getAllKeys().iterator();

        while(var4.hasNext()) {
            String string = (String)var4.next();
            map.put(StructureFeature.STRUCTURES_REGISTRY.get(string.toLowerCase(Locale.ROOT)), new LongOpenHashSet(Arrays.stream(compoundTag2.getLongArray(string)).filter((l) -> {
                ChunkPos chunkPos2 = new ChunkPos(l);
                if (chunkPos2.getChessboardDistance(chunkPos) > 8) {
                    LOGGER.warn((String)"Found invalid structure reference [ {} @ {} ] for chunk {}.", (Object)string, chunkPos2, chunkPos);
                    return false;
                } else {
                    return true;
                }
            }).toArray()));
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
}

