package net.minecraft.world.chunk.storage;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DataFixTypes;
import com.mojang.datafixers.DataFixer;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.BitSet;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtLongArray;
import net.minecraft.nbt.NbtShort;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.world.tick.ServerTickList;
import net.minecraft.unmapped.C_04050123;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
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
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.structure.LegacyStructureDataHandler;
import net.minecraft.world.gen.structure.StructureRegistry;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.storage.DimensionDataStorage;
import net.minecraft.world.storage.exception.SessionLockException;
import net.minecraft.world.tick.ProtoTickList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnvilChunkStorage implements ChunkStorage {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map<ChunkPos, NbtCompound> chunkSaveQueue = Maps.newHashMap();
    private final File dir;
    private final DataFixer dfu;
    private LegacyStructureDataHandler legacyStructureData;
    private boolean saving;

    public AnvilChunkStorage(File file, DataFixer dataFixer) {
        this.dir = file;
        this.dfu = dataFixer;
    }

    @Nullable
    private NbtCompound getChunkNbt(WorldAccess worldAccess, int i, int j) throws IOException {
        return this.upgradeChunkNbt(worldAccess.getDimension().getType(), worldAccess.getDimensionDataStorage(), i, j);
    }

    @Nullable
    private NbtCompound upgradeChunkNbt(DimensionType dimensionType, @Nullable DimensionDataStorage dimensionDataStorage, int i, int j) throws IOException {
        NbtCompound nbtCompound = this.chunkSaveQueue.get(new ChunkPos(i, j));
        if (nbtCompound != null) {
            return nbtCompound;
        }

        DataInputStream dataInputStream = RegionIo.getChunkInputStream(this.dir, i, j);
        if (dataInputStream == null) {
            return null;
        }

        NbtCompound nbtCompound2 = NbtIo.read(dataInputStream);
        dataInputStream.close();
        int k = nbtCompound2.contains("DataVersion", 99) ? nbtCompound2.getInt("DataVersion") : -1;
        if (k < 1493) {
            nbtCompound2 = NbtUtils.fix(this.dfu, DataFixTypes.CHUNK, nbtCompound2, k, 1493);
            if (nbtCompound2.getCompound("Level").getBoolean("hasLegacyStructureData")) {
                this.getDataVersion(dimensionType, dimensionDataStorage);
                nbtCompound2 = this.legacyStructureData.update(nbtCompound2);
            }
        }

        nbtCompound2 = NbtUtils.fix(this.dfu, DataFixTypes.CHUNK, nbtCompound2, Math.max(1493, k));
        if (k < SharedConstants.m_66841122().getWorldVersion()) {
            nbtCompound2.putInt("DataVersion", SharedConstants.m_66841122().getWorldVersion());
            this.queueChunkSave(new ChunkPos(i, j), nbtCompound2);
        }

        return nbtCompound2;
    }

    public void getDataVersion(DimensionType dimensionType, @Nullable DimensionDataStorage dimensionDataStorage) {
        if (this.legacyStructureData == null) {
            this.legacyStructureData = LegacyStructureDataHandler.forDimension(dimensionType, dimensionDataStorage);
        }
    }

    @Nullable
    @Override
    public ProtoChunk loadProtoChunk(WorldAccess worldAccess, int i, int j) {
        try {
            StructureManager structureManager = worldAccess.getStorage().getStructureManager();
            AbstractChunkGenerator<?> abstractChunkGenerator = worldAccess.getChunkSource().getGenerator();
            BiomeSource biomeSource = abstractChunkGenerator.getBiomeSource();
            NbtCompound nbtCompound = this.getChunkNbt(worldAccess, i, j);
            if (nbtCompound == null) {
                return null;
            }

            ChunkStatus.ChunkType chunkType = this.getChunkType(nbtCompound);
            boolean bl = nbtCompound.contains("Level", 10) && nbtCompound.getCompound("Level").contains("Status", 8);
            if (!bl) {
                LOGGER.error("Chunk file at {},{} is missing level data, skipping", i, j);
                return null;
            }

            NbtCompound nbtCompound2 = nbtCompound.getCompound("Level");
            int k = nbtCompound2.getInt("xPos");
            int l = nbtCompound2.getInt("zPos");
            if (k != i || l != j) {
                LOGGER.error("Chunk file at {},{} is in the wrong location; relocating. (Expected {}, {}, got {}, {})", i, j, i, j, k, l);
            }

            Biome[] biomes = new Biome[256];
            BlockPos.Mutable mutable = new BlockPos.Mutable();
            if (nbtCompound2.contains("Biomes", 11)) {
                int[] is = nbtCompound2.getIntArray("Biomes");

                for (int m = 0; m < is.length; m++) {
                    biomes[m] = Registry.BIOME.get(is[m]);
                    if (biomes[m] == null) {
                        biomes[m] = biomeSource.getBiome(mutable.set((m & 15) + (i << 4), 0, (m >> 4 & 15) + (j << 4)));
                    }
                }
            } else {
                for (int n = 0; n < biomes.length; n++) {
                    biomes[n] = biomeSource.getBiome(mutable.set((n & 15) + (i << 4), 0, (n >> 4 & 15) + (j << 4)));
                }
            }

            UpgradeData upgradeData = nbtCompound2.contains("UpgradeData", 10) ? new UpgradeData(nbtCompound2.getCompound("UpgradeData")) : UpgradeData.EMPTY;
            ChunkPos chunkPos = new ChunkPos(i, j);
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
            boolean bl2 = nbtCompound2.getBoolean("isLightOn");
            NbtList nbtList = nbtCompound2.getList("Sections", 10);
            WorldChunkSection[] worldChunkSections = createSectionsFromNbt(worldAccess, i, j, nbtList, bl2);
            long o = nbtCompound2.getLong("InhabitedTime");
            ChunkAccess chunkAccess;
            if (chunkType == ChunkStatus.ChunkType.WORLD_CHUNK) {
                chunkAccess = new WorldChunk(
                    worldAccess.getWorld(),
                    i,
                    j,
                    biomes,
                    upgradeData,
                    protoTickList,
                    protoTickList2,
                    o,
                    worldChunkSections,
                    worldChunk -> readChunkFromNbt(nbtCompound2, worldChunk)
                );
            } else {
                ProtoChunk protoChunk = new ProtoChunk(i, j, upgradeData, worldChunkSections, protoTickList, protoTickList2);
                chunkAccess = protoChunk;
                chunkAccess.setBiomes(biomes);
                chunkAccess.setInhabitedTime(o);
                protoChunk.setStatus(ChunkStatus.byKey(nbtCompound2.getString("Status")));
                if (!bl2 && chunkAccess.getStatus().isAtLeast(ChunkStatus.LIGHTED)) {
                    for (BlockPos blockPos : BlockPos.Mutable.iterateRegion(i << 4, 0, j << 4, (i + 1 << 4) - 1, 255, (j + 1 << 4) - 1)) {
                        if (chunkAccess.getBlockState(blockPos).getLight() != 0) {
                            protoChunk.addLight(blockPos);
                        }
                    }
                }
            }

            chunkAccess.setUpdateHeightMaps(bl2);
            NbtCompound nbtCompound3 = nbtCompound2.getCompound("Heightmaps");
            EnumSet<HeightMap.Type> enumSet = EnumSet.noneOf(HeightMap.Type.class);

            for (HeightMap.Type type : HeightMap.Type.values()) {
                String string = type.getId();
                if (nbtCompound3.contains(string, 12)) {
                    if (chunkType == ChunkStatus.ChunkType.PROTO_CHUNK || type.m_00067108()) {
                        chunkAccess.setHeightMap(type, nbtCompound3.getLongArray(string));
                    }
                } else if (chunkType == ChunkStatus.ChunkType.WORLD_CHUNK && type.m_00067108()) {
                    enumSet.add(type);
                }
            }

            HeightMap.m_45632978(chunkAccess, enumSet);
            NbtCompound nbtCompound4 = nbtCompound2.getCompound("Structures");
            chunkAccess.setStructures(this.createStructureStartsFromNbt(abstractChunkGenerator, structureManager, biomeSource, nbtCompound4));
            chunkAccess.setStructureReferences(this.createStructureReferencesFromNbt(nbtCompound4));
            if (nbtCompound2.getBoolean("shouldSave")) {
                chunkAccess.setDirty(true);
            }

            NbtList nbtList2 = nbtCompound2.getList("PostProcessing", 9);

            for (int p = 0; p < nbtList2.size(); p++) {
                NbtList nbtList3 = nbtList2.getList(p);

                for (int q = 0; q < nbtList3.size(); q++) {
                    chunkAccess.markForPostProcessing(nbtList3.getShort(q), p);
                }
            }

            if (chunkType == ChunkStatus.ChunkType.WORLD_CHUNK) {
                return new ImposterProtoChunk((WorldChunk)chunkAccess);
            }

            ProtoChunk protoChunk2 = (ProtoChunk)chunkAccess;
            NbtList nbtList4 = nbtCompound2.getList("Entities", 10);

            for (int r = 0; r < nbtList4.size(); r++) {
                protoChunk2.addEntity(nbtList4.getCompound(r));
            }

            NbtList nbtList5 = nbtCompound2.getList("TileEntities", 10);

            for (int s = 0; s < nbtList5.size(); s++) {
                NbtCompound nbtCompound5 = nbtList5.getCompound(s);
                chunkAccess.loadBlockEntity(nbtCompound5);
            }

            NbtList nbtList6 = nbtCompound2.getList("Lights", 9);

            for (int t = 0; t < nbtList6.size(); t++) {
                NbtList nbtList7 = nbtList6.getList(t);

                for (int u = 0; u < nbtList7.size(); u++) {
                    protoChunk2.addLight(nbtList7.getShort(u), t);
                }
            }

            NbtCompound nbtCompound6 = nbtCompound2.getCompound("CarvingMasks");

            for (String string2 : nbtCompound6.getKeys()) {
                GenerationStep.Carving carving = GenerationStep.Carving.valueOf(string2);
                protoChunk2.setCarvingMask(carving, BitSet.valueOf(nbtCompound6.getByteArray(string2)));
            }

            return protoChunk2;
        } catch (CrashException crashException) {
            throw crashException;
        } catch (Exception exception) {
            LOGGER.error("Couldn't load chunk", exception);
            return null;
        }
    }

    @Override
    public void saveChunk(World world, ChunkAccess chunkAccess) throws IOException, SessionLockException {
        world.checkSessionLock();

        try {
            NbtCompound nbtCompound = new NbtCompound();
            NbtCompound nbtCompound2 = new NbtCompound();
            nbtCompound.putInt("DataVersion", SharedConstants.m_66841122().getWorldVersion());
            ChunkPos chunkPos = chunkAccess.getPos();
            nbtCompound.put("Level", nbtCompound2);
            if (chunkAccess.getStatus().getChunkType() != ChunkStatus.ChunkType.WORLD_CHUNK) {
                NbtCompound nbtCompound3 = this.getChunkNbt(world, chunkPos.x, chunkPos.z);
                if (nbtCompound3 != null && this.getChunkType(nbtCompound3) == ChunkStatus.ChunkType.WORLD_CHUNK) {
                    return;
                }

                if (chunkAccess.getStatus() == ChunkStatus.EMPTY && chunkAccess.getStructureStarts().values().stream().noneMatch(StructureStart::m_42672907)) {
                    return;
                }
            }

            int i = chunkPos.x;
            int j = chunkPos.z;
            nbtCompound2.putInt("xPos", i);
            nbtCompound2.putInt("zPos", j);
            nbtCompound2.putLong("LastUpdate", world.getTime());
            nbtCompound2.putLong("InhabitedTime", chunkAccess.getInhabitedTime());
            nbtCompound2.putString("Status", chunkAccess.getStatus().getKey());
            UpgradeData upgradeData = chunkAccess.getUpgradeData();
            if (!upgradeData.isEmpty()) {
                nbtCompound2.put("UpgradeData", upgradeData.toNbt());
            }

            WorldChunkSection[] worldChunkSections = chunkAccess.getSections();
            NbtList nbtList = this.writeSectionsToNbt(world, i, j, worldChunkSections);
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

            if (world.getFluidTicks() instanceof ServerTickList) {
                nbtCompound2.put("LiquidTicks", ((ServerTickList)world.getFluidTicks()).toNbt(chunkPos));
            }

            if (chunkAccess.getFluidTicks() instanceof ProtoTickList) {
                nbtCompound2.put("LiquidsToBeTicked", ((ProtoTickList)chunkAccess.getFluidTicks()).toNbt());
            }

            nbtCompound2.put("PostProcessing", writeShortListToNbt(chunkAccess.getPostProcessing()));
            NbtCompound nbtCompound9 = new NbtCompound();

            for (Entry<HeightMap.Type, HeightMap> entry : chunkAccess.getHeightMapTypes()) {
                if (chunkAccess.getStatus().getChunkType() == ChunkStatus.ChunkType.PROTO_CHUNK || entry.getKey().m_00067108()) {
                    nbtCompound9.put(entry.getKey().getId(), new NbtLongArray(entry.getValue().getRawData()));
                }
            }

            nbtCompound2.put("Heightmaps", nbtCompound9);
            nbtCompound2.put("Structures", this.writeStructuresToNbt(i, j, chunkAccess.getStructureStarts(), chunkAccess.getStructureReferences()));
            this.queueChunkSave(chunkPos, nbtCompound);
        } catch (Exception exception) {
            LOGGER.error("Failed to save chunk", exception);
        }
    }

    private void queueChunkSave(ChunkPos chunkPos, NbtCompound nbtCompound) {
        this.chunkSaveQueue.put(chunkPos, nbtCompound);
    }

    @Override
    public boolean m_82924037() {
        Iterator<Entry<ChunkPos, NbtCompound>> iterator = this.chunkSaveQueue.entrySet().iterator();
        if (!iterator.hasNext()) {
            if (this.saving) {
                LOGGER.info("ThreadedAnvilChunkStorage ({}): All chunks are saved", this.dir.getName());
            }

            return false;
        } else {
            Entry<ChunkPos, NbtCompound> entry = iterator.next();
            iterator.remove();
            ChunkPos chunkPos = entry.getKey();
            NbtCompound nbtCompound = entry.getValue();
            if (nbtCompound == null) {
                return true;
            }

            try {
                DataOutputStream dataOutputStream = RegionIo.getChunkOutputStream(this.dir, chunkPos.x, chunkPos.z);
                NbtIo.write(nbtCompound, dataOutputStream);
                dataOutputStream.close();
                if (this.legacyStructureData != null) {
                    this.legacyStructureData.removeIndex(chunkPos.toLong());
                }
            } catch (Exception exception) {
                LOGGER.error("Failed to save chunk", exception);
            }

            return true;
        }
    }

    private ChunkStatus.ChunkType getChunkType(@Nullable NbtCompound nbtCompound) {
        if (nbtCompound != null) {
            ChunkStatus chunkStatus = ChunkStatus.byKey(nbtCompound.getCompound("Level").getString("Status"));
            if (chunkStatus != null) {
                return chunkStatus.getChunkType();
            }
        }

        return ChunkStatus.ChunkType.PROTO_CHUNK;
    }

    @Override
    public void flush() {
        try {
            this.saving = true;

            while (this.m_82924037()) {
            }
        } finally {
            this.saving = false;
        }
    }

    public static void readChunkFromNbt(NbtCompound nbtCompound, WorldChunk worldChunk) {
        NbtList nbtList = nbtCompound.getList("Entities", 10);
        World world = worldChunk.getWorld();

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound2 = nbtList.getCompound(i);
            loadEntity(nbtCompound2, world, worldChunk);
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

    private NbtList writeSectionsToNbt(World world, int i, int j, WorldChunkSection[] worldChunkSections) {
        NbtList nbtList = new NbtList();
        C_04050123 c_04050123 = world.getChunkSource().m_42492483();

        for (int k = -1; k < 17; k++) {
            int l = k;
            WorldChunkSection worldChunkSection = Arrays.stream(worldChunkSections)
                .filter(worldChunkSectionx -> worldChunkSectionx != null && worldChunkSectionx.getOffsetY() >> 4 == l)
                .findFirst()
                .orElse(WorldChunk.EMPTY);
            ChunkNibbleStorage chunkNibbleStorage = c_04050123.m_29793286(LightType.BLOCK).m_51678358(i, l, j);
            ChunkNibbleStorage chunkNibbleStorage2 = c_04050123.m_29793286(LightType.SKY).m_51678358(i, l, j);
            if (worldChunkSection != WorldChunk.EMPTY || chunkNibbleStorage != null || chunkNibbleStorage2 != null) {
                NbtCompound nbtCompound = new NbtCompound();
                nbtCompound.putByte("Y", (byte)(l & 0xFF));
                if (worldChunkSection != WorldChunk.EMPTY) {
                    worldChunkSection.getBlockStateStorage().write(nbtCompound, "Palette", "BlockStates");
                }

                if (chunkNibbleStorage != null && !chunkNibbleStorage.m_89775998()) {
                    nbtCompound.putByteArray("BlockLight", chunkNibbleStorage.getData());
                }

                if (chunkNibbleStorage2 != null && !chunkNibbleStorage2.m_89775998()) {
                    nbtCompound.putByteArray("SkyLight", chunkNibbleStorage2.getData());
                }

                nbtList.add(nbtCompound);
            }
        }

        return nbtList;
    }

    private static WorldChunkSection[] createSectionsFromNbt(WorldAccess worldAccess, int i, int j, NbtList nbtList, boolean bl) {
        int k = 16;
        WorldChunkSection[] worldChunkSections = new WorldChunkSection[16];
        boolean bl2 = worldAccess.getDimension().hasSkyLight();
        ChunkSource chunkSource = worldAccess.getChunkSource();

        for (int l = 0; l < nbtList.size(); l++) {
            NbtCompound nbtCompound = nbtList.getCompound(l);
            int m = nbtCompound.getByte("Y");
            if (nbtCompound.contains("Palette", 9) && nbtCompound.contains("BlockStates", 12)) {
                WorldChunkSection worldChunkSection = new WorldChunkSection(m << 4);
                worldChunkSection.getBlockStateStorage().read(nbtCompound.getList("Palette", 10), nbtCompound.getLongArray("BlockStates"));
                worldChunkSection.validateBlockCounters();
                worldChunkSections[m] = worldChunkSection;
            }

            if (bl) {
                if (nbtCompound.contains("BlockLight", 7)) {
                    chunkSource.m_42492483().m_99490266(LightType.BLOCK, i, m, j, new ChunkNibbleStorage(nbtCompound.getByteArray("BlockLight")));
                }

                if (bl2 && nbtCompound.contains("SkyLight", 7)) {
                    chunkSource.m_42492483().m_99490266(LightType.SKY, i, m, j, new ChunkNibbleStorage(nbtCompound.getByteArray("SkyLight")));
                }
            }
        }

        return worldChunkSections;
    }

    private NbtCompound writeStructuresToNbt(int i, int j, Map<String, StructureStart> map, Map<String, LongSet> map2) {
        NbtCompound nbtCompound = new NbtCompound();
        NbtCompound nbtCompound2 = new NbtCompound();

        for (Entry<String, StructureStart> entry : map.entrySet()) {
            nbtCompound2.put(entry.getKey(), entry.getValue().toNbt(i, j));
        }

        nbtCompound.put("Starts", nbtCompound2);
        NbtCompound nbtCompound3 = new NbtCompound();

        for (Entry<String, LongSet> entry2 : map2.entrySet()) {
            nbtCompound3.put(entry2.getKey(), new NbtLongArray(entry2.getValue()));
        }

        nbtCompound.put("References", nbtCompound3);
        return nbtCompound;
    }

    private Map<String, StructureStart> createStructureStartsFromNbt(
        AbstractChunkGenerator<?> abstractChunkGenerator, StructureManager structureManager, BiomeSource biomeSource, NbtCompound nbtCompound
    ) {
        Map<String, StructureStart> map = Maps.newHashMap();
        NbtCompound nbtCompound2 = nbtCompound.getCompound("Starts");

        for (String string : nbtCompound2.getKeys()) {
            map.put(string, StructureRegistry.getPieceFromNbt(abstractChunkGenerator, structureManager, biomeSource, nbtCompound2.getCompound(string)));
        }

        return map;
    }

    private Map<String, LongSet> createStructureReferencesFromNbt(NbtCompound nbtCompound) {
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

    @Nullable
    private static Entity loadEntity(NbtCompound nbtCompound, World world, Function<Entity, Entity> function) {
        Entity entity = createEntity(nbtCompound, world);
        if (entity == null) {
            return null;
        }

        entity = function.apply(entity);
        if (entity != null && nbtCompound.contains("Passengers", 9)) {
            NbtList nbtList = nbtCompound.getList("Passengers", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                Entity entity2 = loadEntity(nbtList.getCompound(i), world, function);
                if (entity2 != null) {
                    entity2.startRiding(entity, true);
                }
            }
        }

        return entity;
    }

    @Nullable
    public static Entity loadEntity(NbtCompound nbtCompound, World world, WorldChunk worldChunk) {
        return loadEntity(nbtCompound, world, entity -> {
            worldChunk.addEntity(entity);
            return entity;
        });
    }

    @Nullable
    public static Entity loadEntity(NbtCompound nbtCompound, World world, double d, double e, double f, boolean bl) {
        return loadEntity(nbtCompound, world, entity -> {
            entity.setPositionAndAngles(d, e, f, entity.yaw, entity.pitch);
            return bl && !world.addEntity(entity) ? null : entity;
        });
    }

    @Nullable
    public static Entity loadEntity(NbtCompound nbtCompound, World world, boolean bl) {
        return loadEntity(nbtCompound, world, entity -> bl && !world.addEntity(entity) ? null : entity);
    }

    @Nullable
    protected static Entity createEntity(NbtCompound nbtCompound, World world) {
        try {
            return EntityType.create(nbtCompound, world);
        } catch (RuntimeException runtimeException) {
            LOGGER.warn("Exception loading entity: ", runtimeException);
            return null;
        }
    }

    public static void addEntityWithPassengers(Entity entity, WorldAccess worldAccess) {
        if (worldAccess.addEntity(entity) && entity.hasPassengers()) {
            for (Entity entity2 : entity.getPassengers()) {
                addEntityWithPassengers(entity2, worldAccess);
            }
        }
    }

    public boolean upgradeChunk(ChunkPos chunkPos, DimensionType dimensionType, DimensionDataStorage dimensionDataStorage) {
        boolean bl = false;

        try {
            this.upgradeChunkNbt(dimensionType, dimensionDataStorage, chunkPos.x, chunkPos.z);

            while (this.m_82924037()) {
                bl = true;
            }
        } catch (IOException var6) {
        }

        return bl;
    }

    @Override
    public void close() {
        while (this.m_82924037()) {
        }
    }
}

