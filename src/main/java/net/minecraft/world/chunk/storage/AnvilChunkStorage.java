package net.minecraft.world.chunk.storage;

import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtLongArray;
import net.minecraft.nbt.NbtShort;
import net.minecraft.server.world.tick.ServerTickList;
import net.minecraft.unmapped.C_04050123;
import net.minecraft.unmapped.C_42543738;
import net.minecraft.unmapped.C_94545702;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.SectionPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkNibbleStorage;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.ImposterProtoChunk;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.chunk.UpgradeData;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.structure.StructureRegistry;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.tick.ProtoTickList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnvilChunkStorage {
    private static final Logger LOGGER = LogManager.getLogger();

    public static ProtoChunk writeSectionsToNbt(
        World world, StructureManager structureManager, C_94545702 c_94545702, ChunkPos chunkPos, NbtCompound nbtCompound
    ) {
        AbstractChunkGenerator<?> abstractChunkGenerator = world.getChunkSource().getGenerator();
        BiomeSource biomeSource = abstractChunkGenerator.getBiomeSource();
        NbtCompound nbtCompound2 = nbtCompound.getCompound("Level");
        ChunkPos chunkPos2 = new ChunkPos(nbtCompound2.getInt("xPos"), nbtCompound2.getInt("zPos"));
        if (!Objects.equals(chunkPos, chunkPos2)) {
            LOGGER.error("Chunk file at {} is in the wrong location; relocating. (Expected {}, got {})", chunkPos, chunkPos, chunkPos2);
        }

        Biome[] biomes = new Biome[256];
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        if (nbtCompound2.contains("Biomes", 11)) {
            int[] is = nbtCompound2.getIntArray("Biomes");

            for (int i = 0; i < is.length; i++) {
                biomes[i] = Registry.BIOME.get(is[i]);
                if (biomes[i] == null) {
                    biomes[i] = biomeSource.getBiome(mutable.set((i & 15) + chunkPos.getMinBlockPosX(), 0, (i >> 4 & 15) + chunkPos.getMinBlockPosZ()));
                }
            }
        } else {
            for (int j = 0; j < biomes.length; j++) {
                biomes[j] = biomeSource.getBiome(mutable.set((j & 15) + chunkPos.getMinBlockPosX(), 0, (j >> 4 & 15) + chunkPos.getMinBlockPosZ()));
            }
        }

        UpgradeData upgradeData = nbtCompound2.contains("UpgradeData", 10) ? new UpgradeData(nbtCompound2.getCompound("UpgradeData")) : UpgradeData.EMPTY;
        ProtoTickList<Block> protoTickList = new ProtoTickList<>(
            block -> block == null || block.defaultState().isAir(),
            Registry.BLOCK::getKey,
            Registry.BLOCK::getOrDefault,
            chunkPos,
            nbtCompound2.getList("ToBeTicked", 9)
        );
        ProtoTickList<Fluid> protoTickList2 = new ProtoTickList<>(
            fluid -> fluid == null || fluid == Fluids.EMPTY,
            Registry.FLUID::getKey,
            Registry.FLUID::getOrDefault,
            chunkPos,
            nbtCompound2.getList("LiquidsToBeTicked", 9)
        );
        boolean bl = nbtCompound2.getBoolean("isLightOn");
        NbtList nbtList = nbtCompound2.getList("Sections", 10);
        int k = 16;
        WorldChunkSection[] worldChunkSections = new WorldChunkSection[16];
        boolean bl2 = world.getDimension().hasSkyLight();
        ChunkSource chunkSource = world.getChunkSource();
        C_04050123 c_04050123 = chunkSource.m_42492483();

        for (int l = 0; l < nbtList.size(); l++) {
            NbtCompound nbtCompound3 = nbtList.getCompound(l);
            int m = nbtCompound3.getByte("Y");
            if (nbtCompound3.contains("Palette", 9) && nbtCompound3.contains("BlockStates", 12)) {
                WorldChunkSection worldChunkSection = new WorldChunkSection(m << 4);
                worldChunkSection.getBlockStateStorage().read(nbtCompound3.getList("Palette", 10), nbtCompound3.getLongArray("BlockStates"));
                worldChunkSection.validateBlockCounters();
                if (!worldChunkSection.isEmpty()) {
                    worldChunkSections[m] = worldChunkSection;
                }

                c_94545702.m_41647160(chunkPos, worldChunkSection);
            }

            if (bl) {
                if (nbtCompound3.contains("BlockLight", 7)) {
                    c_04050123.m_99490266(LightType.BLOCK, SectionPos.of(chunkPos, m), new ChunkNibbleStorage(nbtCompound3.getByteArray("BlockLight")));
                }

                if (bl2 && nbtCompound3.contains("SkyLight", 7)) {
                    c_04050123.m_99490266(LightType.SKY, SectionPos.of(chunkPos, m), new ChunkNibbleStorage(nbtCompound3.getByteArray("SkyLight")));
                }
            }
        }

        long n = nbtCompound2.getLong("InhabitedTime");
        ChunkStatus.ChunkType chunkType = getChunkType(nbtCompound);
        ChunkAccess chunkAccess;
        if (chunkType == ChunkStatus.ChunkType.WORLD_CHUNK) {
            chunkAccess = new WorldChunk(
                world.getWorld(),
                chunkPos,
                biomes,
                upgradeData,
                protoTickList,
                protoTickList2,
                n,
                worldChunkSections,
                worldChunk -> readChunkFromNbt(nbtCompound2, worldChunk)
            );
        } else {
            ProtoChunk protoChunk = new ProtoChunk(chunkPos, upgradeData, worldChunkSections, protoTickList, protoTickList2);
            chunkAccess = protoChunk;
            chunkAccess.setBiomes(biomes);
            chunkAccess.setInhabitedTime(n);
            protoChunk.setStatus(ChunkStatus.byKey(nbtCompound2.getString("Status")));
            if (chunkAccess.getStatus().isAtLeast(ChunkStatus.DECORATED)) {
                protoChunk.m_29946706(c_04050123);
            }

            if (!bl && chunkAccess.getStatus().isAtLeast(ChunkStatus.LIGHTED)) {
                for (BlockPos blockPos : BlockPos.iterateRegion(
                    chunkPos.getMinBlockPosX(), 0, chunkPos.getMinBlockPosZ(), chunkPos.getMaxBlockPosX(), 255, chunkPos.getMaxBlockPosZ()
                )) {
                    if (chunkAccess.getBlockState(blockPos).getLight() != 0) {
                        protoChunk.addLight(blockPos);
                    }
                }
            }
        }

        chunkAccess.setUpdateHeightMaps(bl);
        NbtCompound nbtCompound4 = nbtCompound2.getCompound("Heightmaps");
        EnumSet<HeightMap.Type> enumSet = EnumSet.noneOf(HeightMap.Type.class);

        for (HeightMap.Type type : chunkAccess.getStatus().updateHeightMaps()) {
            String string = type.getId();
            if (nbtCompound4.contains(string, 12)) {
                chunkAccess.setHeightMap(type, nbtCompound4.getLongArray(string));
            } else {
                enumSet.add(type);
            }
        }

        HeightMap.m_45632978(chunkAccess, enumSet);
        NbtCompound nbtCompound5 = nbtCompound2.getCompound("Structures");
        chunkAccess.setStructures(createStructureStartsFromNbt(abstractChunkGenerator, structureManager, biomeSource, nbtCompound5));
        chunkAccess.setStructureReferences(createStructureReferencesFromNbt(nbtCompound5));
        if (nbtCompound2.getBoolean("shouldSave")) {
            chunkAccess.setDirty(true);
        }

        NbtList nbtList2 = nbtCompound2.getList("PostProcessing", 9);

        for (int o = 0; o < nbtList2.size(); o++) {
            NbtList nbtList3 = nbtList2.getList(o);

            for (int p = 0; p < nbtList3.size(); p++) {
                chunkAccess.markForPostProcessing(nbtList3.getShort(p), o);
            }
        }

        if (chunkType == ChunkStatus.ChunkType.WORLD_CHUNK) {
            return new ImposterProtoChunk((WorldChunk)chunkAccess);
        }

        ProtoChunk protoChunk2 = (ProtoChunk)chunkAccess;
        NbtList nbtList4 = nbtCompound2.getList("Entities", 10);

        for (int q = 0; q < nbtList4.size(); q++) {
            protoChunk2.addEntity(nbtList4.getCompound(q));
        }

        NbtList nbtList5 = nbtCompound2.getList("TileEntities", 10);

        for (int r = 0; r < nbtList5.size(); r++) {
            NbtCompound nbtCompound6 = nbtList5.getCompound(r);
            chunkAccess.loadBlockEntity(nbtCompound6);
        }

        NbtList nbtList6 = nbtCompound2.getList("Lights", 9);

        for (int s = 0; s < nbtList6.size(); s++) {
            NbtList nbtList7 = nbtList6.getList(s);

            for (int t = 0; t < nbtList7.size(); t++) {
                protoChunk2.addLight(nbtList7.getShort(t), s);
            }
        }

        NbtCompound nbtCompound7 = nbtCompound2.getCompound("CarvingMasks");

        for (String string2 : nbtCompound7.getKeys()) {
            GenerationStep.Carving carving = GenerationStep.Carving.valueOf(string2);
            protoChunk2.setCarvingMask(carving, BitSet.valueOf(nbtCompound7.getByteArray(string2)));
        }

        return protoChunk2;
    }

    public static NbtCompound m_65663774(World world, ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        NbtCompound nbtCompound = new NbtCompound();
        NbtCompound nbtCompound2 = new NbtCompound();
        nbtCompound.putInt("DataVersion", SharedConstants.m_66841122().getWorldVersion());
        nbtCompound.put("Level", nbtCompound2);
        nbtCompound2.putInt("xPos", chunkPos.x);
        nbtCompound2.putInt("zPos", chunkPos.z);
        nbtCompound2.putLong("LastUpdate", world.getTime());
        nbtCompound2.putLong("InhabitedTime", chunkAccess.getInhabitedTime());
        nbtCompound2.putString("Status", chunkAccess.getStatus().getKey());
        UpgradeData upgradeData = chunkAccess.getUpgradeData();
        if (!upgradeData.isEmpty()) {
            nbtCompound2.put("UpgradeData", upgradeData.toNbt());
        }

        WorldChunkSection[] worldChunkSections = chunkAccess.getSections();
        NbtList nbtList = new NbtList();
        C_04050123 c_04050123 = world.getChunkSource().m_42492483();

        for (int i = -1; i < 17; i++) {
            int j = i;
            WorldChunkSection worldChunkSection = Arrays.stream(worldChunkSections)
                .filter(worldChunkSectionx -> worldChunkSectionx != null && worldChunkSectionx.getOffsetY() >> 4 == j)
                .findFirst()
                .orElse(WorldChunk.EMPTY);
            ChunkNibbleStorage chunkNibbleStorage = c_04050123.m_29793286(LightType.BLOCK).m_51678358(SectionPos.of(chunkPos, j));
            ChunkNibbleStorage chunkNibbleStorage2 = c_04050123.m_29793286(LightType.SKY).m_51678358(SectionPos.of(chunkPos, j));
            if (worldChunkSection != WorldChunk.EMPTY || chunkNibbleStorage != null || chunkNibbleStorage2 != null) {
                NbtCompound nbtCompound3 = new NbtCompound();
                nbtCompound3.putByte("Y", (byte)(j & 0xFF));
                if (worldChunkSection != WorldChunk.EMPTY) {
                    worldChunkSection.getBlockStateStorage().write(nbtCompound3, "Palette", "BlockStates");
                }

                if (chunkNibbleStorage != null && !chunkNibbleStorage.m_89775998()) {
                    nbtCompound3.putByteArray("BlockLight", chunkNibbleStorage.getData());
                }

                if (chunkNibbleStorage2 != null && !chunkNibbleStorage2.m_89775998()) {
                    nbtCompound3.putByteArray("SkyLight", chunkNibbleStorage2.getData());
                }

                nbtList.add(nbtCompound3);
            }
        }

        nbtCompound2.put("Sections", nbtList);
        if (chunkAccess.updatesHeightMaps()) {
            nbtCompound2.putBoolean("isLightOn", true);
        }

        Biome[] biomes = chunkAccess.getBiomes();
        int[] is = biomes != null ? new int[biomes.length] : new int[0];
        if (biomes != null) {
            for (int k = 0; k < biomes.length; k++) {
                is[k] = Registry.BIOME.getId(biomes[k]);
            }
        }

        nbtCompound2.putIntArray("Biomes", is);
        NbtList nbtList2 = new NbtList();

        for (BlockPos blockPos : chunkAccess.getBlockEntityPositions()) {
            BlockEntity blockEntity = chunkAccess.getBlockEntity(blockPos);
            if (blockEntity != null) {
                NbtCompound nbtCompound4 = new NbtCompound();
                blockEntity.writeNbt(nbtCompound4);
                if (chunkAccess.getStatus().getChunkType() == ChunkStatus.ChunkType.WORLD_CHUNK) {
                    nbtCompound4.putBoolean("keepPacked", false);
                }

                nbtList2.add(nbtCompound4);
            } else {
                NbtCompound nbtCompound5 = chunkAccess.getPendingBlockEntity(blockPos);
                if (nbtCompound5 != null) {
                    if (chunkAccess.getStatus().getChunkType() == ChunkStatus.ChunkType.WORLD_CHUNK) {
                        nbtCompound5.putBoolean("keepPacked", true);
                    }

                    nbtList2.add(nbtCompound5);
                }
            }
        }

        nbtCompound2.put("TileEntities", nbtList2);
        NbtList nbtList3 = new NbtList();
        if (chunkAccess.getStatus().getChunkType() == ChunkStatus.ChunkType.WORLD_CHUNK) {
            WorldChunk worldChunk = (WorldChunk)chunkAccess;
            worldChunk.setHasEntities(false);

            for (int l = 0; l < worldChunk.getEntities().length; l++) {
                for (Entity entity : worldChunk.getEntities()[l]) {
                    NbtCompound nbtCompound6 = new NbtCompound();
                    if (entity.writeNbtIfNotMount(nbtCompound6)) {
                        worldChunk.setHasEntities(true);
                        nbtList3.add(nbtCompound6);
                    }
                }
            }
        } else {
            ProtoChunk protoChunk = (ProtoChunk)chunkAccess;
            nbtList3.addAll(protoChunk.getEntities());

            for (BlockPos blockPos2 : chunkAccess.getBlockEntityPositions()) {
                BlockEntity blockEntity2 = chunkAccess.getBlockEntity(blockPos2);
                if (blockEntity2 != null) {
                    NbtCompound nbtCompound7 = new NbtCompound();
                    blockEntity2.writeNbt(nbtCompound7);
                    nbtList2.add(nbtCompound7);
                } else {
                    nbtList2.add(chunkAccess.getPendingBlockEntity(blockPos2));
                }
            }

            nbtCompound2.put("Lights", writeShortListToNbt(protoChunk.getPackedLights()));
            NbtCompound nbtCompound8 = new NbtCompound();

            for (GenerationStep.Carving carving : GenerationStep.Carving.values()) {
                nbtCompound8.putByteArray(carving.toString(), chunkAccess.getCarvingMask(carving).toByteArray());
            }

            nbtCompound2.put("CarvingMasks", nbtCompound8);
        }

        nbtCompound2.put("Entities", nbtList3);
        if (world.getBlockTicks() instanceof ServerTickList) {
            nbtCompound2.put("TileTicks", ((ServerTickList)world.getBlockTicks()).toNbt(chunkPos));
        }

        if (chunkAccess.getBlockTicks() instanceof ProtoTickList) {
            nbtCompound2.put("ToBeTicked", ((ProtoTickList)chunkAccess.getBlockTicks()).toNbt());
        }

        if (chunkAccess.getBlockTicks() instanceof C_42543738) {
            nbtCompound2.put("TileTicks", ((C_42543738)chunkAccess.getBlockTicks()).m_42606284(world.getTime()));
        }

        if (world.getFluidTicks() instanceof ServerTickList) {
            nbtCompound2.put("LiquidTicks", ((ServerTickList)world.getFluidTicks()).toNbt(chunkPos));
        }

        if (chunkAccess.getFluidTicks() instanceof ProtoTickList) {
            nbtCompound2.put("LiquidsToBeTicked", ((ProtoTickList)chunkAccess.getFluidTicks()).toNbt());
        }

        if (chunkAccess.getFluidTicks() instanceof C_42543738) {
            nbtCompound2.put("LiquidTicks", ((C_42543738)chunkAccess.getFluidTicks()).m_42606284(world.getTime()));
        }

        nbtCompound2.put("PostProcessing", writeShortListToNbt(chunkAccess.getPostProcessing()));
        NbtCompound nbtCompound9 = new NbtCompound();

        for (Entry<HeightMap.Type, HeightMap> entry : chunkAccess.getHeightMapTypes()) {
            if (chunkAccess.getStatus().updateHeightMaps().contains(entry.getKey())) {
                nbtCompound9.put(entry.getKey().getId(), new NbtLongArray(entry.getValue().getRawData()));
            }
        }

        nbtCompound2.put("Heightmaps", nbtCompound9);
        nbtCompound2.put("Structures", writeStructuresToNbt(chunkPos, chunkAccess.getStructureStarts(), chunkAccess.getStructureReferences()));
        return nbtCompound;
    }

    public static ChunkStatus.ChunkType getChunkType(@Nullable NbtCompound nbtCompound) {
        if (nbtCompound != null) {
            ChunkStatus chunkStatus = ChunkStatus.byKey(nbtCompound.getCompound("Level").getString("Status"));
            if (chunkStatus != null) {
                return chunkStatus.getChunkType();
            }
        }

        return ChunkStatus.ChunkType.PROTO_CHUNK;
    }

    private static void readChunkFromNbt(NbtCompound nbtCompound, WorldChunk worldChunk) {
        NbtList nbtList = nbtCompound.getList("Entities", 10);
        World world = worldChunk.getWorld();

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound2 = nbtList.getCompound(i);
            EntityType.m_55077533(nbtCompound2, world, entity -> {
                worldChunk.addEntity(entity);
                return entity;
            });
            worldChunk.setHasEntities(true);
        }

        NbtList nbtList2 = nbtCompound.getList("TileEntities", 10);

        for (int j = 0; j < nbtList2.size(); j++) {
            NbtCompound nbtCompound3 = nbtList2.getCompound(j);
            boolean bl = nbtCompound3.getBoolean("keepPacked");
            if (bl) {
                worldChunk.loadBlockEntity(nbtCompound3);
            } else {
                BlockEntity blockEntity = BlockEntity.fromNbt(nbtCompound3);
                if (blockEntity != null) {
                    worldChunk.addBlockEntity(blockEntity);
                }
            }
        }

        if (nbtCompound.contains("TileTicks", 9) && world.getBlockTicks() instanceof ServerTickList) {
            ((ServerTickList)world.getBlockTicks()).readNbt(nbtCompound.getList("TileTicks", 10));
        }

        if (nbtCompound.contains("LiquidTicks", 9) && world.getFluidTicks() instanceof ServerTickList) {
            ((ServerTickList)world.getFluidTicks()).readNbt(nbtCompound.getList("LiquidTicks", 10));
        }
    }

    private static NbtCompound writeStructuresToNbt(ChunkPos chunkPos, Map<String, StructureStart> map, Map<String, LongSet> map2) {
        NbtCompound nbtCompound = new NbtCompound();
        NbtCompound nbtCompound2 = new NbtCompound();

        for (Entry<String, StructureStart> entry : map.entrySet()) {
            nbtCompound2.put(entry.getKey(), entry.getValue().toNbt(chunkPos.x, chunkPos.z));
        }

        nbtCompound.put("Starts", nbtCompound2);
        NbtCompound nbtCompound3 = new NbtCompound();

        for (Entry<String, LongSet> entry2 : map2.entrySet()) {
            nbtCompound3.put(entry2.getKey(), new NbtLongArray(entry2.getValue()));
        }

        nbtCompound.put("References", nbtCompound3);
        return nbtCompound;
    }

    private static Map<String, StructureStart> createStructureStartsFromNbt(
        AbstractChunkGenerator<?> abstractChunkGenerator, StructureManager structureManager, BiomeSource biomeSource, NbtCompound nbtCompound
    ) {
        Map<String, StructureStart> map = Maps.newHashMap();
        NbtCompound nbtCompound2 = nbtCompound.getCompound("Starts");

        for (String string : nbtCompound2.getKeys()) {
            map.put(string, StructureRegistry.getPieceFromNbt(abstractChunkGenerator, structureManager, biomeSource, nbtCompound2.getCompound(string)));
        }

        return map;
    }

    private static Map<String, LongSet> createStructureReferencesFromNbt(NbtCompound nbtCompound) {
        Map<String, LongSet> map = Maps.newHashMap();
        NbtCompound nbtCompound2 = nbtCompound.getCompound("References");

        for (String string : nbtCompound2.getKeys()) {
            map.put(string, new LongOpenHashSet(nbtCompound2.getLongArray(string)));
        }

        return map;
    }

    public static NbtList writeShortListToNbt(ShortList[] shortLists) {
        NbtList nbtList = new NbtList();

        for (ShortList shortList : shortLists) {
            NbtList nbtList2 = new NbtList();
            if (shortList != null) {
                for (Short short_ : shortList) {
                    nbtList2.add(new NbtShort(short_));
                }
            }

            nbtList.add(nbtList2);
        }

        return nbtList;
    }
}

