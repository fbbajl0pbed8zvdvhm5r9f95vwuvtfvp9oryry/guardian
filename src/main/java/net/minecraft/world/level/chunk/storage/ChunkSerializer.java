package net.minecraft.world.level.chunk.storage;

import com.google.common.collect.Maps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.shorts.ShortList;
import it.unimi.dsi.fastutil.shorts.ShortListIterator;
import java.util.Arrays;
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
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ChunkTickList;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.TickList;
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
import net.minecraft.world.level.chunk.ProtoTickList;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChunkSerializer {
    private static final Codec<PalettedContainer<BlockState>> BLOCK_STATE_CODEC;
    private static final Logger LOGGER;
    public static final String TAG_UPGRADE_DATA = "UpgradeData";

    public static ProtoChunk read(ServerLevel serverLevel, PoiManager poiManager, ChunkPos chunkPos, CompoundTag compoundTag) {
        CompoundTag compoundTag2 = compoundTag.getCompound("Level");
        ChunkPos chunkPos2 = new ChunkPos(compoundTag2.getInt("xPos"), compoundTag2.getInt("zPos"));
        if (!Objects.equals(chunkPos, chunkPos2)) {
            LOGGER.error((String)"Chunk file at {} is in the wrong location; relocating. (Expected {}, got {})", (Object)chunkPos, chunkPos, chunkPos2);
        }

        UpgradeData upgradeData = compoundTag2.contains("UpgradeData", 10) ? new UpgradeData(compoundTag2.getCompound("UpgradeData"), serverLevel) : UpgradeData.EMPTY;
        ProtoTickList<Block> protoTickList = new ProtoTickList((block) -> {
            return block == null || block.defaultBlockState().isAir();
        }, chunkPos, compoundTag2.getList("ToBeTicked", 9), serverLevel);
        ProtoTickList<Fluid> protoTickList2 = new ProtoTickList((fluid) -> {
            return fluid == null || fluid == Fluids.EMPTY;
        }, chunkPos, compoundTag2.getList("LiquidsToBeTicked", 9), serverLevel);
        boolean bl = compoundTag2.getBoolean("isLightOn");
        ListTag listTag = compoundTag2.getList("Sections", 10);
        int i = serverLevel.getSectionsCount();
        LevelChunkSection[] levelChunkSections = new LevelChunkSection[i];
        boolean bl2 = serverLevel.dimensionType().hasSkyLight();
        ChunkSource chunkSource = serverLevel.getChunkSource();
        LevelLightEngine levelLightEngine = chunkSource.getLightEngine();
        if (bl) {
            levelLightEngine.retainData(chunkPos, true);
        }

        Registry<Biome> registry = serverLevel.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY);
        Codec<PalettedContainer<Biome>> codec = makeBiomeCodec(registry);

        for(int j = 0; j < listTag.size(); ++j) {
            CompoundTag compoundTag3 = listTag.getCompound(j);
            int k = compoundTag3.getByte("Y");
            int l = serverLevel.getSectionIndexFromSectionY(k);
            if (l >= 0 && l < levelChunkSections.length) {
                DataResult var10000;
                Logger var10002;
                PalettedContainer palettedContainer2;
                if (compoundTag3.contains("block_states", 10)) {
                    var10000 = BLOCK_STATE_CODEC.parse(NbtOps.INSTANCE, compoundTag3.getCompound("block_states")).promotePartial((stringx) -> {
                        logErrors(chunkPos, k, stringx);
                    });
                    var10002 = LOGGER;
                    Objects.requireNonNull(var10002);
                    palettedContainer2 = (PalettedContainer)var10000.getOrThrow(false, var10002::error);
                } else {
                    palettedContainer2 = new PalettedContainer(Block.BLOCK_STATE_REGISTRY, Blocks.AIR.defaultBlockState(), PalettedContainer.Strategy.SECTION_STATES);
                }

                PalettedContainer palettedContainer4;
                if (compoundTag3.contains("biomes", 10)) {
                    var10000 = codec.parse(NbtOps.INSTANCE, compoundTag3.getCompound("biomes")).promotePartial((stringx) -> {
                        logErrors(chunkPos, k, stringx);
                    });
                    var10002 = LOGGER;
                    Objects.requireNonNull(var10002);
                    palettedContainer4 = (PalettedContainer)var10000.getOrThrow(false, var10002::error);
                } else {
                    palettedContainer4 = new PalettedContainer(registry, (Biome)registry.getOrThrow(Biomes.PLAINS), PalettedContainer.Strategy.SECTION_BIOMES);
                }

                LevelChunkSection levelChunkSection = new LevelChunkSection(k, palettedContainer2, palettedContainer4);
                levelChunkSections[l] = levelChunkSection;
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

        long m = compoundTag2.getLong("InhabitedTime");
        ChunkStatus.ChunkType chunkType = getChunkTypeFromTag(compoundTag);
        Object chunkAccess2;
        if (chunkType == ChunkStatus.ChunkType.LEVELCHUNK) {
            DefaultedRegistry var10001;
            ListTag var34;
            Function var35;
            DefaultedRegistry var37;
            Object tickList2;
            if (compoundTag2.contains("TileTicks", 9)) {
                var34 = compoundTag2.getList("TileTicks", 10);
                var10001 = Registry.BLOCK;
                Objects.requireNonNull(var10001);
                var35 = var10001::getKey;
                var37 = Registry.BLOCK;
                Objects.requireNonNull(var37);
                tickList2 = ChunkTickList.create(var34, var35, var37::get);
            } else {
                tickList2 = protoTickList;
            }

            Object tickList4;
            if (compoundTag2.contains("LiquidTicks", 9)) {
                var34 = compoundTag2.getList("LiquidTicks", 10);
                var10001 = Registry.FLUID;
                Objects.requireNonNull(var10001);
                var35 = var10001::getKey;
                var37 = Registry.FLUID;
                Objects.requireNonNull(var37);
                tickList4 = ChunkTickList.create(var34, var35, var37::get);
            } else {
                tickList4 = protoTickList2;
            }

            chunkAccess2 = new LevelChunk(serverLevel.getLevel(), chunkPos, upgradeData, (TickList)tickList2, (TickList)tickList4, m, levelChunkSections, (levelChunk) -> {
                postLoadChunk(serverLevel, compoundTag2, levelChunk);
            });
        } else {
            ProtoChunk protoChunk = new ProtoChunk(chunkPos, upgradeData, levelChunkSections, protoTickList, protoTickList2, serverLevel, registry);
            chunkAccess2 = protoChunk;
            protoChunk.setInhabitedTime(m);
            protoChunk.setStatus(ChunkStatus.byName(compoundTag2.getString("Status")));
            if (protoChunk.getStatus().isOrAfter(ChunkStatus.FEATURES)) {
                protoChunk.setLightEngine(levelLightEngine);
            }

            if (!bl && protoChunk.getStatus().isOrAfter(ChunkStatus.LIGHT)) {
                Iterator var46 = BlockPos.betweenClosed(chunkPos.getMinBlockX(), serverLevel.getMinBuildHeight(), chunkPos.getMinBlockZ(), chunkPos.getMaxBlockX(), serverLevel.getMaxBuildHeight() - 1, chunkPos.getMaxBlockZ()).iterator();

                while(var46.hasNext()) {
                    BlockPos blockPos = (BlockPos)var46.next();
                    if (((ChunkAccess)chunkAccess2).getBlockState(blockPos).getLightEmission() != 0) {
                        protoChunk.addLight(blockPos);
                    }
                }
            }
        }

        ((ChunkAccess)chunkAccess2).setLightCorrect(bl);
        CompoundTag compoundTag4 = compoundTag2.getCompound("Heightmaps");
        EnumSet<Heightmap.Types> enumSet = EnumSet.noneOf(Heightmap.Types.class);
        Iterator var45 = ((ChunkAccess)chunkAccess2).getStatus().heightmapsAfter().iterator();

        while(var45.hasNext()) {
            Heightmap.Types types = (Heightmap.Types)var45.next();
            String string = types.getSerializationKey();
            if (compoundTag4.contains(string, 12)) {
                ((ChunkAccess)chunkAccess2).setHeightmap(types, compoundTag4.getLongArray(string));
            } else {
                enumSet.add(types);
            }
        }

        Heightmap.primeHeightmaps((ChunkAccess)chunkAccess2, enumSet);
        CompoundTag compoundTag5 = compoundTag2.getCompound("Structures");
        ((ChunkAccess)chunkAccess2).setAllStarts(unpackStructureStart(StructurePieceSerializationContext.fromLevel(serverLevel), compoundTag5, serverLevel.getSeed()));
        ((ChunkAccess)chunkAccess2).setAllReferences(unpackStructureReferences(chunkPos, compoundTag5));
        if (compoundTag2.getBoolean("shouldSave")) {
            ((ChunkAccess)chunkAccess2).setUnsaved(true);
        }

        ListTag listTag2 = compoundTag2.getList("PostProcessing", 9);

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
            listTag4 = compoundTag2.getList("Entities", 10);

            for(p = 0; p < listTag4.size(); ++p) {
                protoChunk2.addEntity(listTag4.getCompound(p));
            }

            ListTag listTag5 = compoundTag2.getList("TileEntities", 10);

            CompoundTag compoundTag7;
            for(int q = 0; q < listTag5.size(); ++q) {
                compoundTag7 = listTag5.getCompound(q);
                ((ChunkAccess)chunkAccess2).setBlockEntityNbt(compoundTag7);
            }

            ListTag listTag6 = compoundTag2.getList("Lights", 9);

            for(int r = 0; r < listTag6.size(); ++r) {
                ListTag listTag7 = listTag6.getList(r);

                for(int s = 0; s < listTag7.size(); ++s) {
                    protoChunk2.addLight(listTag7.getShort(s), r);
                }
            }

            compoundTag7 = compoundTag2.getCompound("CarvingMasks");
            Iterator var55 = compoundTag7.getAllKeys().iterator();

            while(var55.hasNext()) {
                String string2 = (String)var55.next();
                GenerationStep.Carving carving = GenerationStep.Carving.valueOf(string2);
                protoChunk2.setCarvingMask(carving, new CarvingMask(compoundTag7.getLongArray(string2), ((ChunkAccess)chunkAccess2).getMinBuildHeight()));
            }

            return protoChunk2;
        }
    }

    private static void logErrors(ChunkPos chunkPos, int i, String string) {
        LOGGER.error("Recoverable errors when loading section [" + chunkPos.x + ", " + i + ", " + chunkPos.z + "]: " + string);
    }

    private static Codec<PalettedContainer<Biome>> makeBiomeCodec(Registry<Biome> registry) {
        return PalettedContainer.codec(registry, registry, PalettedContainer.Strategy.SECTION_BIOMES, (Biome)registry.getOrThrow(Biomes.PLAINS));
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
        Registry<Biome> registry = serverLevel.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY);
        Codec<PalettedContainer<Biome>> codec = makeBiomeCodec(registry);
        boolean bl = chunkAccess.isLightCorrect();

        for(int i = levelLightEngine.getMinLightSection(); i < levelLightEngine.getMaxLightSection(); ++i) {
            int j = chunkAccess.getSectionIndexFromSectionY(i);
            boolean bl2 = j >= 0 && j < levelChunkSections.length;
            DataLayer dataLayer = levelLightEngine.getLayerListener(LightLayer.BLOCK).getDataLayerData(SectionPos.of(chunkPos, i));
            DataLayer dataLayer2 = levelLightEngine.getLayerListener(LightLayer.SKY).getDataLayerData(SectionPos.of(chunkPos, i));
            if (bl2 || dataLayer != null || dataLayer2 != null) {
                CompoundTag compoundTag3 = new CompoundTag();
                if (bl2) {
                    LevelChunkSection levelChunkSection = levelChunkSections[j];
                    DataResult var10002 = BLOCK_STATE_CODEC.encodeStart(NbtOps.INSTANCE, levelChunkSection.getStates());
                    Logger var10004 = LOGGER;
                    Objects.requireNonNull(var10004);
                    compoundTag3.put("block_states", (Tag)var10002.getOrThrow(false, var10004::error));
                    var10002 = codec.encodeStart(NbtOps.INSTANCE, levelChunkSection.getBiomes());
                    var10004 = LOGGER;
                    Objects.requireNonNull(var10004);
                    compoundTag3.put("biomes", (Tag)var10002.getOrThrow(false, var10004::error));
                }

                if (dataLayer != null && !dataLayer.isEmpty()) {
                    compoundTag3.putByteArray("BlockLight", dataLayer.getData());
                }

                if (dataLayer2 != null && !dataLayer2.isEmpty()) {
                    compoundTag3.putByteArray("SkyLight", dataLayer2.getData());
                }

                if (!compoundTag3.isEmpty()) {
                    compoundTag3.putByte("Y", (byte)i);
                    listTag.add(compoundTag3);
                }
            }
        }

        compoundTag2.put("Sections", listTag);
        if (bl) {
            compoundTag2.putBoolean("isLightOn", true);
        }

        ListTag listTag2 = new ListTag();
        Iterator var22 = chunkAccess.getBlockEntitiesPos().iterator();

        CompoundTag compoundTag6;
        while(var22.hasNext()) {
            BlockPos blockPos = (BlockPos)var22.next();
            compoundTag6 = chunkAccess.getBlockEntityNbtForSaving(blockPos);
            if (compoundTag6 != null) {
                listTag2.add(compoundTag6);
            }
        }

        compoundTag2.put("TileEntities", listTag2);
        if (chunkAccess.getStatus().getChunkType() == ChunkStatus.ChunkType.PROTOCHUNK) {
            ProtoChunk protoChunk = (ProtoChunk)chunkAccess;
            ListTag listTag3 = new ListTag();
            listTag3.addAll(protoChunk.getEntities());
            compoundTag2.put("Entities", listTag3);
            compoundTag2.put("Lights", packOffsets(protoChunk.getPackedLights()));
            compoundTag6 = new CompoundTag();
            GenerationStep.Carving[] var29 = GenerationStep.Carving.values();
            int var31 = var29.length;

            for(int var33 = 0; var33 < var31; ++var33) {
                GenerationStep.Carving carving = var29[var33];
                CarvingMask carvingMask = protoChunk.getCarvingMask(carving);
                if (carvingMask != null) {
                    compoundTag6.putLongArray(carving.toString(), carvingMask.toArray());
                }
            }

            compoundTag2.put("CarvingMasks", compoundTag6);
        }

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
        compoundTag6 = new CompoundTag();
        Iterator var30 = chunkAccess.getHeightmaps().iterator();

        while(var30.hasNext()) {
            Map.Entry<Heightmap.Types, Heightmap> entry = (Map.Entry)var30.next();
            if (chunkAccess.getStatus().heightmapsAfter().contains(entry.getKey())) {
                compoundTag6.put(((Heightmap.Types)entry.getKey()).getSerializationKey(), new LongArrayTag(((Heightmap)entry.getValue()).getRawData()));
            }
        }

        compoundTag2.put("Heightmaps", compoundTag6);
        compoundTag2.put("Structures", packStructureData(StructurePieceSerializationContext.fromLevel(serverLevel), chunkPos, chunkAccess.getAllStarts(), chunkAccess.getAllReferences()));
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

    private static void postLoadChunk(ServerLevel serverLevel, CompoundTag compoundTag, LevelChunk levelChunk) {
        ListTag listTag2;
        if (compoundTag.contains("Entities", 9)) {
            listTag2 = compoundTag.getList("Entities", 10);
            if (!listTag2.isEmpty()) {
                serverLevel.addLegacyChunkEntities(EntityType.loadEntitiesRecursive(listTag2, serverLevel));
            }
        }

        listTag2 = compoundTag.getList("TileEntities", 10);

        for(int i = 0; i < listTag2.size(); ++i) {
            CompoundTag compoundTag2 = listTag2.getCompound(i);
            boolean bl = compoundTag2.getBoolean("keepPacked");
            if (bl) {
                levelChunk.setBlockEntityNbt(compoundTag2);
            } else {
                BlockPos blockPos = BlockEntity.getPosFromTag(compoundTag2);
                BlockEntity blockEntity = BlockEntity.loadStatic(blockPos, levelChunk.getBlockState(blockPos), compoundTag2);
                if (blockEntity != null) {
                    levelChunk.setBlockEntity(blockEntity);
                }
            }
        }

    }

    private static CompoundTag packStructureData(StructurePieceSerializationContext structurePieceSerializationContext, ChunkPos chunkPos, Map<StructureFeature<?>, StructureStart<?>> map, Map<StructureFeature<?>, LongSet> map2) {
        CompoundTag compoundTag = new CompoundTag();
        CompoundTag compoundTag2 = new CompoundTag();
        Iterator var6 = map.entrySet().iterator();

        while(var6.hasNext()) {
            Map.Entry<StructureFeature<?>, StructureStart<?>> entry = (Map.Entry)var6.next();
            compoundTag2.put(((StructureFeature)entry.getKey()).getFeatureName(), ((StructureStart)entry.getValue()).createTag(structurePieceSerializationContext, chunkPos));
        }

        compoundTag.put("Starts", compoundTag2);
        CompoundTag compoundTag3 = new CompoundTag();
        Iterator var10 = map2.entrySet().iterator();

        while(var10.hasNext()) {
            Map.Entry<StructureFeature<?>, LongSet> entry2 = (Map.Entry)var10.next();
            compoundTag3.put(((StructureFeature)entry2.getKey()).getFeatureName(), new LongArrayTag((LongSet)entry2.getValue()));
        }

        compoundTag.put("References", compoundTag3);
        return compoundTag;
    }

    private static Map<StructureFeature<?>, StructureStart<?>> unpackStructureStart(StructurePieceSerializationContext structurePieceSerializationContext, CompoundTag compoundTag, long l) {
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
                StructureStart<?> structureStart = StructureFeature.loadStaticStart(structurePieceSerializationContext, compoundTag2.getCompound(string), l);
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
            String string2 = string.toLowerCase(Locale.ROOT);
            StructureFeature<?> structureFeature = (StructureFeature)StructureFeature.STRUCTURES_REGISTRY.get(string2);
            if (structureFeature == null) {
                LOGGER.warn((String)"Found reference to unknown structure '{}' in chunk {}, discarding", (Object)string2, (Object)chunkPos);
            } else {
                map.put(structureFeature, new LongOpenHashSet(Arrays.stream(compoundTag2.getLongArray(string)).filter((l) -> {
                    ChunkPos chunkPos2 = new ChunkPos(l);
                    if (chunkPos2.getChessboardDistance(chunkPos) > 8) {
                        LOGGER.warn((String)"Found invalid structure reference [ {} @ {} ] for chunk {}.", (Object)string2, chunkPos2, chunkPos);
                        return false;
                    } else {
                        return true;
                    }
                }).toArray()));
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
        BLOCK_STATE_CODEC = PalettedContainer.codec(Block.BLOCK_STATE_REGISTRY, BlockState.CODEC, PalettedContainer.Strategy.SECTION_STATES, Blocks.AIR.defaultBlockState());
        LOGGER = LogManager.getLogger();
    }
}

