package net.minecraft.world.chunk.storage;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DataFixTypes;
import com.mojang.datafixers.DataFixer;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.BitSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkNibbleStorage;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.ImposterProtoChunk;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.chunk.UpgradeData;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;
import net.minecraft.world.chunk.storage.io.ChunkIo;
import net.minecraft.world.chunk.storage.io.ChunkIoTask;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.structure.LegacyStructureDataHandler;
import net.minecraft.world.gen.structure.StructureRegistry;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraft.world.storage.SavedDataStorage;
import net.minecraft.world.storage.exception.SessionLockException;
import net.minecraft.world.tick.ProtoTickList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnvilChunkStorage implements ChunkStorage, ChunkIoTask {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Object2ObjectMap<ChunkPos, NbtCompound> chunkSaveQueue = Object2ObjectMaps.synchronize(new Object2ObjectLinkedOpenHashMap<>());
    private final File dir;
    private final DataFixer dfu;
    private LegacyStructureDataHandler legacyStructureData;
    private boolean saving;

    public AnvilChunkStorage(File file, DataFixer dataFixer) {
        this.dir = file;
        this.dfu = dataFixer;
    }

    @Nullable
    private synchronized NbtCompound getChunkNbt(WorldAccess worldAccess, int i, int j) throws IOException {
        NbtCompound nbtCompound = this.chunkSaveQueue.get(new ChunkPos(i, j));
        return nbtCompound != null ? nbtCompound : this.upgradeChunkNbt(worldAccess.getDimension().getType(), worldAccess.getSavedDataStorage(), i, j);
    }

    @Nullable
    private NbtCompound upgradeChunkNbt(DimensionType dimensionType, @Nullable SavedDataStorage savedDataStorage, int i, int j) throws IOException {
        DataInputStream dataInputStream = RegionIo.getChunkInputStream(this.dir, i, j);
        if (dataInputStream == null) {
            return null;
        }

        NbtCompound nbtCompound = NbtIo.read(dataInputStream);
        dataInputStream.close();
        int k = nbtCompound.contains("DataVersion", 99) ? nbtCompound.getInt("DataVersion") : -1;
        if (k < 1493) {
            nbtCompound = NbtUtils.fix(this.dfu, DataFixTypes.CHUNK, nbtCompound, k, 1493);
            if (nbtCompound.getCompound("Level").getBoolean("hasLegacyStructureData")) {
                if (this.legacyStructureData == null) {
                    this.legacyStructureData = LegacyStructureDataHandler.forDimension(dimensionType, savedDataStorage);
                }

                nbtCompound = this.legacyStructureData.update(nbtCompound);
            }
        }

        nbtCompound = NbtUtils.fix(this.dfu, DataFixTypes.CHUNK, nbtCompound, Math.max(1493, k));
        if (k < 1518) {
            nbtCompound.putInt("DataVersion", 1518);
            this.queueChunkSave(new ChunkPos(i, j), nbtCompound);
        }

        return nbtCompound;
    }

    @Nullable
    @Override
    public synchronized WorldChunk loadChunk(WorldAccess worldAccess, int i, int j, Consumer<WorldChunk> consumer) throws IOException {
        NbtCompound nbtCompound = this.getChunkNbt(worldAccess, i, j);
        if (nbtCompound == null) {
            return null;
        }

        WorldChunk worldChunk = this.loadChunk(worldAccess, i, j, nbtCompound);
        if (worldChunk != null) {
            consumer.accept(worldChunk);
            this.readChunkFromNbt(nbtCompound.getCompound("Level"), worldChunk);
        }

        return worldChunk;
    }

    @Nullable
    @Override
    public synchronized ProtoChunk loadProtoChunk(WorldAccess worldAccess, int i, int j, Consumer<ChunkAccess> consumer) throws IOException {
        NbtCompound nbtCompound = this.getChunkNbt(worldAccess, i, j);
        if (nbtCompound == null) {
            return null;
        }

        ProtoChunk protoChunk = this.loadProtoChunk(worldAccess, i, j, nbtCompound);
        if (protoChunk != null) {
            consumer.accept(protoChunk);
        }

        return protoChunk;
    }

    @Override
    public synchronized boolean doesChunkExist(int i, int j) {
        ChunkPos chunkPos = new ChunkPos(i, j);
        NbtCompound nbtCompound = this.chunkSaveQueue.get(chunkPos);
        return nbtCompound != null ? true : RegionIo.hasChunkData(this.dir, i, j);
    }

    @Nullable
    protected WorldChunk loadChunk(WorldAccess worldAccess, int i, int j, NbtCompound nbtCompound) {
        if (nbtCompound.contains("Level", 10) && nbtCompound.getCompound("Level").contains("Status", 8)) {
            ChunkStatus.ChunkType chunkType = this.getChunkType(nbtCompound);
            if (chunkType != ChunkStatus.ChunkType.WORLD_CHUNK) {
                return null;
            }

            NbtCompound nbtCompound2 = nbtCompound.getCompound("Level");
            if (!nbtCompound2.contains("Sections", 9)) {
                LOGGER.error("Chunk file at {},{} is missing block data, skipping", i, j);
                return null;
            }

            WorldChunk worldChunk = this.createChunkFromNbt(worldAccess, nbtCompound2);
            if (!worldChunk.isAt(i, j)) {
                LOGGER.error(
                    "Chunk file at {},{} is in the wrong location; relocating. (Expected {}, {}, got {}, {})", i, j, i, j, worldChunk.chunkX, worldChunk.chunkZ
                );
                nbtCompound2.putInt("xPos", i);
                nbtCompound2.putInt("zPos", j);
                worldChunk = this.createChunkFromNbt(worldAccess, nbtCompound2);
            }

            return worldChunk;
        } else {
            LOGGER.error("Chunk file at {},{} is missing level data, skipping", i, j);
            return null;
        }
    }

    @Nullable
    protected ProtoChunk loadProtoChunk(WorldAccess worldAccess, int i, int j, NbtCompound nbtCompound) {
        if (nbtCompound.contains("Level", 10) && nbtCompound.getCompound("Level").contains("Status", 8)) {
            ChunkStatus.ChunkType chunkType = this.getChunkType(nbtCompound);
            if (chunkType == ChunkStatus.ChunkType.WORLD_CHUNK) {
                return new ImposterProtoChunk(this.loadChunk(worldAccess, i, j, nbtCompound));
            }

            NbtCompound nbtCompound2 = nbtCompound.getCompound("Level");
            return this.createProtoChunkFromNbt(worldAccess, nbtCompound2);
        } else {
            LOGGER.error("Chunk file at {},{} is missing level data, skipping", i, j);
            return null;
        }
    }

    @Override
    public synchronized void saveChunk(World world, ChunkAccess chunkAccess) throws IOException, SessionLockException {
        world.checkSessionLock();

        try {
            NbtCompound nbtCompound = new NbtCompound();
            NbtCompound nbtCompound2 = new NbtCompound();
            nbtCompound.putInt("DataVersion", 1518);
            ChunkPos chunkPos = chunkAccess.getPos();
            nbtCompound.put("Level", nbtCompound2);
            if (chunkAccess.getStatus().getChunkType() == ChunkStatus.ChunkType.WORLD_CHUNK) {
                this.writeChunkToNbt((WorldChunk)chunkAccess, world, nbtCompound2);
            } else {
                NbtCompound nbtCompound3 = this.getChunkNbt(world, chunkPos.x, chunkPos.z);
                if (nbtCompound3 != null && this.getChunkType(nbtCompound3) == ChunkStatus.ChunkType.WORLD_CHUNK) {
                    return;
                }

                this.readChunkFromNbt((ProtoChunk)chunkAccess, world, nbtCompound2);
            }

            this.queueChunkSave(chunkPos, nbtCompound);
        } catch (Exception exception) {
            LOGGER.error("Failed to save chunk", exception);
        }
    }

    protected synchronized void queueChunkSave(ChunkPos chunkPos, NbtCompound nbtCompound) {
        this.chunkSaveQueue.put(chunkPos, nbtCompound);
        ChunkIo.getInstance().registerTask(this);
    }

    @Override
    public synchronized boolean run() {
        if (this.chunkSaveQueue.isEmpty()) {
            if (this.saving) {
                LOGGER.info("ThreadedAnvilChunkStorage ({}): All chunks are saved", this.dir.getName());
            }

            return false;
        } else {
            ChunkPos chunkPos = this.chunkSaveQueue.keySet().iterator().next();

            try {
                NbtCompound nbtCompound = this.chunkSaveQueue.get(chunkPos);
                if (nbtCompound != null) {
                    try {
                        this.saveChunk(chunkPos, nbtCompound);
                    } catch (Exception exception) {
                        LOGGER.error("Failed to save chunk", exception);
                    }
                }

                return true;
            } finally {
                this.chunkSaveQueue.remove(chunkPos);
            }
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

    private void saveChunk(ChunkPos chunkPos, NbtCompound nbtCompound) throws IOException {
        DataOutputStream dataOutputStream = RegionIo.getChunkOutputStream(this.dir, chunkPos.x, chunkPos.z);
        NbtIo.write(nbtCompound, dataOutputStream);
        dataOutputStream.close();
        if (this.legacyStructureData != null) {
            this.legacyStructureData.removeIndex(chunkPos.toLong());
        }
    }

    @Override
    public void saveEntities(BlockView blockView, WorldChunk worldChunk) throws IOException {
    }

    @Override
    public void tick() {
    }

    @Override
    public void flush() {
        try {
            this.saving = true;

            while (this.run()) {
            }
        } finally {
            this.saving = false;
        }
    }

    private void readChunkFromNbt(ProtoChunk protoChunk, World world, NbtCompound nbtCompound) {
        int i = protoChunk.getPos().x;
        int j = protoChunk.getPos().z;
        nbtCompound.putInt("xPos", i);
        nbtCompound.putInt("zPos", j);
        nbtCompound.putLong("LastUpdate", world.getTime());
        nbtCompound.putLong("InhabitedTime", protoChunk.getInhabitedTime());
        nbtCompound.putString("Status", protoChunk.getStatus().getKey());
        UpgradeData upgradeData = protoChunk.getUpgradeData();
        if (!upgradeData.isEmpty()) {
            nbtCompound.put("UpgradeData", upgradeData.toNbt());
        }

        WorldChunkSection[] worldChunkSections = protoChunk.getSections();
        NbtList nbtList = this.writeSectionsToNbt(world, worldChunkSections);
        nbtCompound.put("Sections", nbtList);
        Biome[] biomes = protoChunk.getBiomes();
        int[] is = biomes != null ? new int[biomes.length] : new int[0];
        if (biomes != null) {
            for (int k = 0; k < biomes.length; k++) {
                is[k] = Biome.REGISTRY.getId(biomes[k]);
            }
        }

        nbtCompound.putIntArray("Biomes", is);
        NbtList nbtList2 = new NbtList();

        for (NbtCompound nbtCompound2 : protoChunk.getEntities()) {
            nbtList2.add(nbtCompound2);
        }

        nbtCompound.put("Entities", nbtList2);
        NbtList nbtList3 = new NbtList();

        for (BlockPos blockPos : protoChunk.loadBlockEntities()) {
            BlockEntity blockEntity = protoChunk.getBlockEntity(blockPos);
            if (blockEntity != null) {
                NbtCompound nbtCompound3 = new NbtCompound();
                blockEntity.writeNbt(nbtCompound3);
                nbtList3.add(nbtCompound3);
            } else {
                nbtList3.add(protoChunk.getPendingBlockEntity(blockPos));
            }
        }

        nbtCompound.put("TileEntities", nbtList3);
        nbtCompound.put("Lights", writeShortListToNbt(protoChunk.getPackedLights()));
        nbtCompound.put("PostProcessing", writeShortListToNbt(protoChunk.getPostProcessing()));
        nbtCompound.put("ToBeTicked", protoChunk.getBlockTicks().toNbt());
        nbtCompound.put("LiquidsToBeTicked", protoChunk.getFluidTicks().toNbt());
        NbtCompound nbtCompound4 = new NbtCompound();

        for (HeightMap.Type type : protoChunk.getHeightMapTypes()) {
            nbtCompound4.put(type.getId(), new NbtLongArray(protoChunk.getHeightMap(type).getRawData()));
        }

        nbtCompound.put("Heightmaps", nbtCompound4);
        NbtCompound nbtCompound5 = new NbtCompound();

        for (GenerationStep.Carving carving : GenerationStep.Carving.values()) {
            nbtCompound5.putByteArray(carving.toString(), protoChunk.getCarvingMask(carving).toByteArray());
        }

        nbtCompound.put("CarvingMasks", nbtCompound5);
        nbtCompound.put("Structures", this.writeStructuresToNbt(i, j, protoChunk.getStructureStarts(), protoChunk.getStructureReferences()));
    }

    private void writeChunkToNbt(WorldChunk worldChunk, World world, NbtCompound nbtCompound) {
        nbtCompound.putInt("xPos", worldChunk.chunkX);
        nbtCompound.putInt("zPos", worldChunk.chunkZ);
        nbtCompound.putLong("LastUpdate", world.getTime());
        nbtCompound.putLong("InhabitedTime", worldChunk.getInhabitedTime());
        nbtCompound.putString("Status", worldChunk.getStatus().getKey());
        UpgradeData upgradeData = worldChunk.getUpgradeData();
        if (!upgradeData.isEmpty()) {
            nbtCompound.put("UpgradeData", upgradeData.toNbt());
        }

        WorldChunkSection[] worldChunkSections = worldChunk.getSections();
        NbtList nbtList = this.writeSectionsToNbt(world, worldChunkSections);
        nbtCompound.put("Sections", nbtList);
        Biome[] biomes = worldChunk.getBiomes();
        int[] is = new int[biomes.length];

        for (int i = 0; i < biomes.length; i++) {
            is[i] = Biome.REGISTRY.getId(biomes[i]);
        }

        nbtCompound.putIntArray("Biomes", is);
        worldChunk.setHasEntities(false);
        NbtList nbtList2 = new NbtList();

        for (int j = 0; j < worldChunk.getEntities().length; j++) {
            for (Entity entity : worldChunk.getEntities()[j]) {
                NbtCompound nbtCompound2 = new NbtCompound();
                if (entity.writeNbtIfNotMount(nbtCompound2)) {
                    worldChunk.setHasEntities(true);
                    nbtList2.add(nbtCompound2);
                }
            }
        }

        nbtCompound.put("Entities", nbtList2);
        NbtList nbtList3 = new NbtList();

        for (BlockPos blockPos : worldChunk.getBlockEntityPositions()) {
            BlockEntity blockEntity = worldChunk.getBlockEntity(blockPos);
            if (blockEntity != null) {
                NbtCompound nbtCompound3 = new NbtCompound();
                blockEntity.writeNbt(nbtCompound3);
                nbtCompound3.putBoolean("keepPacked", false);
                nbtList3.add(nbtCompound3);
            } else {
                NbtCompound nbtCompound4 = worldChunk.getPendingBlockEntity(blockPos);
                if (nbtCompound4 != null) {
                    nbtCompound4.putBoolean("keepPacked", true);
                    nbtList3.add(nbtCompound4);
                }
            }
        }

        nbtCompound.put("TileEntities", nbtList3);
        if (world.getBlockTicks() instanceof ServerTickList) {
            nbtCompound.put("TileTicks", ((ServerTickList)world.getBlockTicks()).toNbt(worldChunk));
        }

        if (world.getFluidTicks() instanceof ServerTickList) {
            nbtCompound.put("LiquidTicks", ((ServerTickList)world.getFluidTicks()).toNbt(worldChunk));
        }

        nbtCompound.put("PostProcessing", writeShortListToNbt(worldChunk.getPostProcessing()));
        if (worldChunk.getBlockTicks() instanceof ProtoTickList) {
            nbtCompound.put("ToBeTicked", ((ProtoTickList)worldChunk.getBlockTicks()).toNbt());
        }

        if (worldChunk.getFluidTicks() instanceof ProtoTickList) {
            nbtCompound.put("LiquidsToBeTicked", ((ProtoTickList)worldChunk.getFluidTicks()).toNbt());
        }

        NbtCompound nbtCompound5 = new NbtCompound();

        for (HeightMap.Type type : worldChunk.getHeightMapTypes()) {
            if (type.getUsage() == HeightMap.Usage.LIVE_WORLD) {
                nbtCompound5.put(type.getId(), new NbtLongArray(worldChunk.getHeightMap(type).getRawData()));
            }
        }

        nbtCompound.put("Heightmaps", nbtCompound5);
        nbtCompound.put(
            "Structures", this.writeStructuresToNbt(worldChunk.chunkX, worldChunk.chunkZ, worldChunk.getStructureStarts(), worldChunk.getStructureReferences())
        );
    }

    private WorldChunk createChunkFromNbt(WorldAccess worldAccess, NbtCompound nbtCompound) {
        int i = nbtCompound.getInt("xPos");
        int j = nbtCompound.getInt("zPos");
        Biome[] biomes = new Biome[256];
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        if (nbtCompound.contains("Biomes", 11)) {
            int[] is = nbtCompound.getIntArray("Biomes");

            for (int k = 0; k < is.length; k++) {
                biomes[k] = Biome.get(is[k]);
                if (biomes[k] == null) {
                    biomes[k] = worldAccess.getChunkSource()
                        .getGenerator()
                        .getBiomeSource()
                        .getBiome(mutable.set((k & 15) + (i << 4), 0, (k >> 4 & 15) + (j << 4)), Biomes.PLAINS);
                }
            }
        } else {
            for (int l = 0; l < biomes.length; l++) {
                biomes[l] = worldAccess.getChunkSource()
                    .getGenerator()
                    .getBiomeSource()
                    .getBiome(mutable.set((l & 15) + (i << 4), 0, (l >> 4 & 15) + (j << 4)), Biomes.PLAINS);
            }
        }

        UpgradeData upgradeData = nbtCompound.contains("UpgradeData", 10) ? new UpgradeData(nbtCompound.getCompound("UpgradeData")) : UpgradeData.EMPTY;
        ProtoTickList<Block> protoTickList = new ProtoTickList<>(
            block -> block.defaultState().isAir(), Block.REGISTRY::getKey, Block.REGISTRY::get, new ChunkPos(i, j)
        );
        ProtoTickList<Fluid> protoTickList2 = new ProtoTickList<>(
            fluid -> fluid == Fluids.EMPTY, Fluid.REGISTRY::getKey, Fluid.REGISTRY::get, new ChunkPos(i, j)
        );
        long m = nbtCompound.getLong("InhabitedTime");
        WorldChunk worldChunk = new WorldChunk(worldAccess.getWorld(), i, j, biomes, upgradeData, protoTickList, protoTickList2, m);
        worldChunk.setStatus(nbtCompound.getString("Status"));
        NbtList nbtList = nbtCompound.getList("Sections", 10);
        worldChunk.setSections(this.createSectionsFromNbt(worldAccess, nbtList));
        NbtCompound nbtCompound2 = nbtCompound.getCompound("Heightmaps");

        for (HeightMap.Type type : HeightMap.Type.values()) {
            if (type.getUsage() == HeightMap.Usage.LIVE_WORLD) {
                String string = type.getId();
                if (nbtCompound2.contains(string, 12)) {
                    worldChunk.setHeightMap(type, nbtCompound2.getLongArray(string));
                } else {
                    worldChunk.getHeightMap(type).populate();
                }
            }
        }

        NbtCompound nbtCompound3 = nbtCompound.getCompound("Structures");
        worldChunk.setStructureStarts(this.createStructureStartsFromNbt(worldAccess, nbtCompound3));
        worldChunk.setStructureReferences(this.createStructureReferencesFromNbt(nbtCompound3));
        NbtList nbtList2 = nbtCompound.getList("PostProcessing", 9);

        for (int n = 0; n < nbtList2.size(); n++) {
            NbtList nbtList3 = nbtList2.getList(n);

            for (int o = 0; o < nbtList3.size(); o++) {
                worldChunk.markForPostProcessing(nbtList3.getShort(o), n);
            }
        }

        protoTickList.readNbt(nbtCompound.getList("ToBeTicked", 9));
        protoTickList2.readNbt(nbtCompound.getList("LiquidsToBeTicked", 9));
        if (nbtCompound.getBoolean("shouldSave")) {
            worldChunk.setDirty(true);
        }

        return worldChunk;
    }

    private void readChunkFromNbt(NbtCompound nbtCompound, WorldChunk worldChunk) {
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

    private ProtoChunk createProtoChunkFromNbt(WorldAccess worldAccess, NbtCompound nbtCompound) {
        int i = nbtCompound.getInt("xPos");
        int j = nbtCompound.getInt("zPos");
        Biome[] biomes = new Biome[256];
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        if (nbtCompound.contains("Biomes", 11)) {
            int[] is = nbtCompound.getIntArray("Biomes");

            for (int k = 0; k < is.length; k++) {
                biomes[k] = Biome.get(is[k]);
                if (biomes[k] == null) {
                    biomes[k] = worldAccess.getChunkSource()
                        .getGenerator()
                        .getBiomeSource()
                        .getBiome(mutable.set((k & 15) + (i << 4), 0, (k >> 4 & 15) + (j << 4)), Biomes.PLAINS);
                }
            }
        } else {
            for (int l = 0; l < biomes.length; l++) {
                biomes[l] = worldAccess.getChunkSource()
                    .getGenerator()
                    .getBiomeSource()
                    .getBiome(mutable.set((l & 15) + (i << 4), 0, (l >> 4 & 15) + (j << 4)), Biomes.PLAINS);
            }
        }

        UpgradeData upgradeData = nbtCompound.contains("UpgradeData", 10) ? new UpgradeData(nbtCompound.getCompound("UpgradeData")) : UpgradeData.EMPTY;
        ProtoChunk protoChunk = new ProtoChunk(i, j, upgradeData);
        protoChunk.setBiomes(biomes);
        protoChunk.setInhabitedTime(nbtCompound.getLong("InhabitedTime"));
        protoChunk.setStatus(nbtCompound.getString("Status"));
        NbtList nbtList = nbtCompound.getList("Sections", 10);
        protoChunk.setSections(this.createSectionsFromNbt(worldAccess, nbtList));
        NbtList nbtList2 = nbtCompound.getList("Entities", 10);

        for (int m = 0; m < nbtList2.size(); m++) {
            protoChunk.addEntity(nbtList2.getCompound(m));
        }

        NbtList nbtList3 = nbtCompound.getList("TileEntities", 10);

        for (int n = 0; n < nbtList3.size(); n++) {
            NbtCompound nbtCompound2 = nbtList3.getCompound(n);
            protoChunk.loadBlockEntity(nbtCompound2);
        }

        NbtList nbtList4 = nbtCompound.getList("Lights", 9);

        for (int o = 0; o < nbtList4.size(); o++) {
            NbtList nbtList5 = nbtList4.getList(o);

            for (int p = 0; p < nbtList5.size(); p++) {
                protoChunk.addLight(nbtList5.getShort(p), o);
            }
        }

        NbtList nbtList6 = nbtCompound.getList("PostProcessing", 9);

        for (int q = 0; q < nbtList6.size(); q++) {
            NbtList nbtList7 = nbtList6.getList(q);

            for (int r = 0; r < nbtList7.size(); r++) {
                protoChunk.markForPostProcessing(nbtList7.getShort(r), q);
            }
        }

        protoChunk.getBlockTicks().readNbt(nbtCompound.getList("ToBeTicked", 9));
        protoChunk.getFluidTicks().readNbt(nbtCompound.getList("LiquidsToBeTicked", 9));
        NbtCompound nbtCompound3 = nbtCompound.getCompound("Heightmaps");

        for (String string : nbtCompound3.getKeys()) {
            protoChunk.setHeightMap(HeightMap.Type.byId(string), nbtCompound3.getLongArray(string));
        }

        NbtCompound nbtCompound4 = nbtCompound.getCompound("Structures");
        protoChunk.setStructures(this.createStructureStartsFromNbt(worldAccess, nbtCompound4));
        protoChunk.setStructureReferences(this.createStructureReferencesFromNbt(nbtCompound4));
        NbtCompound nbtCompound5 = nbtCompound.getCompound("CarvingMasks");

        for (String string2 : nbtCompound5.getKeys()) {
            GenerationStep.Carving carving = GenerationStep.Carving.valueOf(string2);
            protoChunk.setCarvingMask(carving, BitSet.valueOf(nbtCompound5.getByteArray(string2)));
        }

        return protoChunk;
    }

    private NbtList writeSectionsToNbt(World world, WorldChunkSection[] worldChunkSections) {
        NbtList nbtList = new NbtList();
        boolean bl = world.dimension.hasSkyLight();

        for (WorldChunkSection worldChunkSection : worldChunkSections) {
            if (worldChunkSection != WorldChunk.EMPTY) {
                NbtCompound nbtCompound = new NbtCompound();
                nbtCompound.putByte("Y", (byte)(worldChunkSection.getOffsetY() >> 4 & 0xFF));
                worldChunkSection.getBlockStateStorage().write(nbtCompound, "Palette", "BlockStates");
                nbtCompound.putByteArray("BlockLight", worldChunkSection.getBlockLightStorage().getData());
                if (bl) {
                    nbtCompound.putByteArray("SkyLight", worldChunkSection.getSkyLightStorage().getData());
                } else {
                    nbtCompound.putByteArray("SkyLight", new byte[worldChunkSection.getBlockLightStorage().getData().length]);
                }

                nbtList.add(nbtCompound);
            }
        }

        return nbtList;
    }

    private WorldChunkSection[] createSectionsFromNbt(WorldView worldView, NbtList nbtList) {
        int i = 16;
        WorldChunkSection[] worldChunkSections = new WorldChunkSection[16];
        boolean bl = worldView.getDimension().hasSkyLight();

        for (int j = 0; j < nbtList.size(); j++) {
            NbtCompound nbtCompound = nbtList.getCompound(j);
            int k = nbtCompound.getByte("Y");
            WorldChunkSection worldChunkSection = new WorldChunkSection(k << 4, bl);
            worldChunkSection.getBlockStateStorage().read(nbtCompound, "Palette", "BlockStates");
            worldChunkSection.setBlockLightStorage(new ChunkNibbleStorage(nbtCompound.getByteArray("BlockLight")));
            if (bl) {
                worldChunkSection.setSkyLightStorage(new ChunkNibbleStorage(nbtCompound.getByteArray("SkyLight")));
            }

            worldChunkSection.validateBlockCounters();
            worldChunkSections[k] = worldChunkSection;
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

    private Map<String, StructureStart> createStructureStartsFromNbt(WorldAccess worldAccess, NbtCompound nbtCompound) {
        Map<String, StructureStart> map = Maps.newHashMap();
        NbtCompound nbtCompound2 = nbtCompound.getCompound("Starts");

        for (String string : nbtCompound2.getKeys()) {
            map.put(string, StructureRegistry.getStartFromNbt(nbtCompound2.getCompound(string), worldAccess));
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

    @Environment(EnvType.CLIENT)
    public void upgradeChunk(ChunkPos chunkPos, DimensionType dimensionType, SavedDataStorage savedDataStorage) {
        try {
            NbtCompound nbtCompound = this.upgradeChunkNbt(dimensionType, savedDataStorage, chunkPos.x, chunkPos.z);
            if (nbtCompound != null) {
                this.saveChunk(chunkPos, nbtCompound);
            }
        } catch (IOException var5) {
        }
    }
}

