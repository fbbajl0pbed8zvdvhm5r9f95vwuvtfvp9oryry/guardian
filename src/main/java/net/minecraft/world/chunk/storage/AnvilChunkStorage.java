package net.minecraft.world.chunk.storage;

import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtLongArray;
import net.minecraft.nbt.NbtShort;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ScheduledTick;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.Schema;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkNibbleStorage;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.chunk.UpgradeData;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;
import net.minecraft.world.chunk.storage.io.ChunkIo;
import net.minecraft.world.chunk.storage.io.ChunkIoTask;
import net.minecraft.world.gen.structure.StructureRegistry;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraft.world.storage.exception.SessionLockException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnvilChunkStorage implements ChunkStorage, ChunkIoTask {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map<ChunkPos, NbtCompound> chunkSaveQueue = Maps.newConcurrentMap();
    private final Set<ChunkPos> queuedChunks = Collections.newSetFromMap(Maps.newConcurrentMap());
    private final File dir;
    private final DataFixerUpper dfu;
    private boolean saving;

    public AnvilChunkStorage(File file, DataFixerUpper dataFixerUpper) {
        this.dir = file;
        this.dfu = dataFixerUpper;
    }

    @Nullable
    private NbtCompound getChunkNbt(int i, int j) throws IOException {
        NbtCompound nbtCompound = this.chunkSaveQueue.get(new ChunkPos(i, j));
        return nbtCompound != null ? nbtCompound : this.upgradeChunkNbt(i, j);
    }

    @Nullable
    private NbtCompound upgradeChunkNbt(int i, int j) throws IOException {
        DataInputStream dataInputStream = RegionIo.getChunkInputStream(this.dir, i, j);
        return dataInputStream != null ? this.dfu.run(References.CHUNK, NbtIo.read(dataInputStream)) : null;
    }

    @Nullable
    @Override
    public synchronized WorldChunk loadChunk(WorldAccess worldAccess, int i, int j, Consumer<WorldChunk> consumer) throws IOException {
        NbtCompound nbtCompound = this.getChunkNbt(i, j);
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
    public synchronized ChunkAccess loadProtoChunk(WorldAccess worldAccess, int i, int j, Consumer<ChunkAccess> consumer) throws IOException {
        NbtCompound nbtCompound = this.getChunkNbt(i, j);
        if (nbtCompound == null) {
            return null;
        }

        ChunkAccess chunkAccess = this.loadProtoChunk(worldAccess, i, j, nbtCompound);
        if (chunkAccess != null) {
            consumer.accept(chunkAccess);
        }

        return chunkAccess;
    }

    @Override
    public boolean doesChunkExist(int i, int j) {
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
    protected ChunkAccess loadProtoChunk(WorldAccess worldAccess, int i, int j, NbtCompound nbtCompound) {
        if (nbtCompound.contains("Level", 10) && nbtCompound.getCompound("Level").contains("Status", 8)) {
            ChunkStatus.ChunkType chunkType = this.getChunkType(nbtCompound);
            if (chunkType == ChunkStatus.ChunkType.WORLD_CHUNK) {
                return null;
            }

            NbtCompound nbtCompound2 = nbtCompound.getCompound("Level");
            return this.createProtoChunkFromNbt(worldAccess, nbtCompound2);
        } else {
            LOGGER.error("Chunk file at {},{} is missing level data, skipping", i, j);
            return null;
        }
    }

    @Override
    public void saveChunk(World world, ChunkAccess chunkAccess) throws IOException, SessionLockException {
        world.checkSessionLock();

        try {
            NbtCompound nbtCompound = new NbtCompound();
            NbtCompound nbtCompound2 = new NbtCompound();
            nbtCompound.putInt("DataVersion", 1467);
            ChunkPos chunkPos = chunkAccess.getPos();
            nbtCompound.put("Level", nbtCompound2);
            if (chunkAccess instanceof WorldChunk) {
                this.writeChunkToNbt((WorldChunk)chunkAccess, world, nbtCompound2);
            } else {
                if (this.chunkSaveQueue.containsKey(chunkPos) && this.getChunkType(this.chunkSaveQueue.get(chunkPos)) == ChunkStatus.ChunkType.WORLD_CHUNK) {
                    return;
                }

                this.readChunkFromNbt((ProtoChunk)chunkAccess, world, nbtCompound2);
            }

            this.queueChunkSave(chunkPos, nbtCompound);
        } catch (Exception exception) {
            LOGGER.error("Failed to save chunk", exception);
        }
    }

    protected void queueChunkSave(ChunkPos chunkPos, NbtCompound nbtCompound) {
        if (!this.queuedChunks.contains(chunkPos)) {
            this.chunkSaveQueue.put(chunkPos, nbtCompound);
        }

        ChunkIo.getInstance().registerTask(this);
    }

    @Override
    public boolean run() {
        if (this.chunkSaveQueue.isEmpty()) {
            if (this.saving) {
                LOGGER.info("ThreadedAnvilChunkStorage ({}): All chunks are saved", this.dir.getName());
            }

            return false;
        } else {
            ChunkPos chunkPos = this.chunkSaveQueue.keySet().iterator().next();

            try {
                this.queuedChunks.add(chunkPos);
                NbtCompound nbtCompound = this.chunkSaveQueue.remove(chunkPos);
                if (nbtCompound != null) {
                    try {
                        this.saveChunk(chunkPos, nbtCompound);
                    } catch (Exception exception) {
                        LOGGER.error("Failed to save chunk", exception);
                    }
                }

                return true;
            } finally {
                this.queuedChunks.remove(chunkPos);
            }
        }
    }

    private ChunkStatus.ChunkType getChunkType(@Nullable NbtCompound nbtCompound) {
        return nbtCompound != null ? ChunkStatus.byKey(nbtCompound.getCompound("Level").getString("Status")).getChunkType() : ChunkStatus.ChunkType.PROTO_CHUNK;
    }

    private void saveChunk(ChunkPos chunkPos, NbtCompound nbtCompound) throws IOException {
        if (this.getChunkType(nbtCompound) != ChunkStatus.ChunkType.PROTO_CHUNK
            || this.getChunkType(this.upgradeChunkNbt(chunkPos.x, chunkPos.z)) != ChunkStatus.ChunkType.WORLD_CHUNK) {
            DataOutputStream dataOutputStream = RegionIo.getChunkOutputStream(this.dir, chunkPos.x, chunkPos.z);
            NbtIo.write(nbtCompound, dataOutputStream);
            dataOutputStream.close();
        }
    }

    @Override
    public void saveEntities(World world, WorldChunk worldChunk) throws IOException {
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

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.CHUNK, new Schema() {
            @Override
            public NbtCompound run(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
                if (nbtCompound.contains("Level", 10)) {
                    NbtCompound nbtCompound2 = nbtCompound.getCompound("Level");
                    if (nbtCompound2.contains("Entities", 9)) {
                        NbtList nbtList = nbtCompound2.getList("Entities", 10);

                        for (int j = 0; j < nbtList.size(); j++) {
                            nbtList.setElement(j, dataFixer.run(References.ENTITY, (NbtCompound)nbtList.getElement(j), i));
                        }
                    }

                    if (nbtCompound2.contains("TileEntities", 9)) {
                        NbtList nbtList2 = nbtCompound2.getList("TileEntities", 10);

                        for (int k = 0; k < nbtList2.size(); k++) {
                            nbtList2.setElement(k, dataFixer.run(References.BLOCK_ENTITY, (NbtCompound)nbtList2.getElement(k), i));
                        }
                    }

                    if (nbtCompound2.contains("Sections", 9)) {
                        NbtList nbtList3 = nbtCompound2.getList("Sections", 10);

                        for (int l = 0; l < nbtList3.size(); l++) {
                            NbtCompound nbtCompound3 = nbtList3.getCompound(l);
                            if (nbtCompound3.contains("Palette")) {
                                NbtList nbtList4 = nbtCompound3.getList("Palette", 10);

                                for (int m = 0; m < nbtList4.size(); m++) {
                                    nbtList4.setElement(m, dataFixer.run(References.BLOCK_STATE_PALETTE, nbtList4.getCompound(m), i));
                                }
                            }
                        }
                    }
                }

                return nbtCompound;
            }
        });
    }

    private void readChunkFromNbt(ProtoChunk protoChunk, World world, NbtCompound nbtCompound) {
        int i = protoChunk.getPos().x;
        int j = protoChunk.getPos().z;
        nbtCompound.putInt("xPos", i);
        nbtCompound.putInt("zPos", j);
        nbtCompound.putLong("LastUpdate", world.getTime());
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
            nbtList2.addElement(nbtCompound2);
        }

        nbtCompound.put("Entities", nbtList2);
        NbtList nbtList3 = new NbtList();

        for (BlockPos blockPos : protoChunk.loadBlockEntities()) {
            BlockEntity blockEntity = protoChunk.getBlockEntity(blockPos);
            if (blockEntity != null) {
                NbtCompound nbtCompound3 = new NbtCompound();
                blockEntity.writeNbt(nbtCompound3);
                nbtList3.addElement(nbtCompound3);
            } else {
                nbtList3.addElement(protoChunk.getPendingBlockEntity(blockPos));
            }
        }

        nbtCompound.put("TileEntities", nbtList3);
        nbtCompound.put("Lights", this.writeShortListToNbt(protoChunk.getPackedLights()));
        nbtCompound.put("PostProcessing", this.writeShortListToNbt(protoChunk.getPostProcessing()));
        nbtCompound.put("ToBeTicked", this.writeShortListToNbt(protoChunk.getToBeTicked()));
        NbtCompound nbtCompound4 = new NbtCompound();

        for (HeightMap.Type type : protoChunk.getHeightMapTypes()) {
            nbtCompound4.put(type.toString(), new NbtLongArray(protoChunk.getHeightMap(type).getRawData()));
        }

        nbtCompound.put("Heightmaps", nbtCompound4);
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
                    nbtList2.addElement(nbtCompound2);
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
                nbtList3.addElement(nbtCompound3);
            } else {
                nbtList3.addElement(worldChunk.getPendingBlockEntity(blockPos));
            }
        }

        nbtCompound.put("TileEntities", nbtList3);
        List<ScheduledTick> list = world.getScheduledTicks(worldChunk, false);
        if (list != null) {
            long l = world.getTime();
            NbtList nbtList4 = new NbtList();

            for (ScheduledTick scheduledTick : list) {
                NbtCompound nbtCompound4 = new NbtCompound();
                Identifier identifier = Block.REGISTRY.getKey(scheduledTick.getBlock());
                nbtCompound4.putString("i", identifier.toString());
                nbtCompound4.putInt("x", scheduledTick.pos.getX());
                nbtCompound4.putInt("y", scheduledTick.pos.getY());
                nbtCompound4.putInt("z", scheduledTick.pos.getZ());
                nbtCompound4.putInt("t", (int)(scheduledTick.time - l));
                nbtCompound4.putInt("p", scheduledTick.priority);
                nbtList4.addElement(nbtCompound4);
            }

            nbtCompound.put("TileTicks", nbtList4);
        }

        nbtCompound.put("PostProcessing", this.writeShortListToNbt(worldChunk.getPostProcessing()));
        nbtCompound.put("ToBeTicked", this.writeShortListToNbt(worldChunk.getToBeTicked()));
        NbtCompound nbtCompound5 = new NbtCompound();

        for (HeightMap.Type type : worldChunk.getHeightMapTypes()) {
            nbtCompound5.put(type.toString(), new NbtLongArray(worldChunk.getHeightMap(type).getRawData()));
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
        if (nbtCompound.contains("Biomes", 11)) {
            int[] is = nbtCompound.getIntArray("Biomes");

            for (int k = 0; k < is.length; k++) {
                biomes[k] = Biome.get(is[k]);
            }
        } else {
            Arrays.fill(biomes, Biomes.PLAINS);
        }

        UpgradeData upgradeData = nbtCompound.contains("UpgradeData", 10) ? new UpgradeData(nbtCompound.getCompound("UpgradeData")) : UpgradeData.EMPTY;
        WorldChunk worldChunk = new WorldChunk(worldAccess.getWorld(), i, j, biomes, upgradeData);
        worldChunk.setInhabitedTime(nbtCompound.getLong("InhabitedTime"));
        worldChunk.setStatus(nbtCompound.getString("Status"));
        NbtList nbtList = nbtCompound.getList("Sections", 10);
        worldChunk.setSections(this.createSectionsFromNbt(worldAccess, nbtList));
        NbtCompound nbtCompound2 = nbtCompound.getCompound("Heightmaps");

        for (String string : nbtCompound2.getKeys()) {
            worldChunk.setHeightMap(HeightMap.Type.valueOf(string), nbtCompound2.getLongArray(string));
        }

        NbtCompound nbtCompound3 = nbtCompound.getCompound("Structures");
        worldChunk.setStructureStarts(this.createStructureStartsFromNbt(worldAccess, nbtCompound3));
        worldChunk.setStructureReferences(this.createStructureReferencesFromNbt(nbtCompound3));
        NbtList nbtList2 = nbtCompound.getList("PostProcessing", 9);

        for (int l = 0; l < nbtList2.size(); l++) {
            NbtList nbtList3 = nbtList2.getList(l);

            for (int m = 0; m < nbtList3.size(); m++) {
                worldChunk.markForPostProcessing(nbtList3.getShort(m), l);
            }
        }

        NbtList nbtList4 = nbtCompound.getList("ToBeTicked", 9);

        for (int n = 0; n < nbtList4.size(); n++) {
            NbtList nbtList5 = nbtList4.getList(n);

            for (int o = 0; o < nbtList5.size(); o++) {
                worldChunk.markToBeTicked(nbtList5.getShort(o), n);
            }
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
            BlockEntity blockEntity = BlockEntity.fromNbt(world, nbtCompound3);
            if (blockEntity != null) {
                worldChunk.addBlockEntity(blockEntity);
            }
        }

        if (nbtCompound.contains("TileTicks", 9)) {
            NbtList nbtList3 = nbtCompound.getList("TileTicks", 10);

            for (int k = 0; k < nbtList3.size(); k++) {
                NbtCompound nbtCompound4 = nbtList3.getCompound(k);
                Block block = Block.byKey(nbtCompound4.getString("i"));
                if (block != null) {
                    world.loadScheduledTick(
                        new BlockPos(nbtCompound4.getInt("x"), nbtCompound4.getInt("y"), nbtCompound4.getInt("z")),
                        block,
                        nbtCompound4.getInt("t"),
                        nbtCompound4.getInt("p")
                    );
                }
            }
        }
    }

    private ProtoChunk createProtoChunkFromNbt(WorldAccess worldAccess, NbtCompound nbtCompound) {
        int i = nbtCompound.getInt("xPos");
        int j = nbtCompound.getInt("zPos");
        Biome[] biomes = new Biome[256];
        int[] is = nbtCompound.getIntArray("Biomes");

        for (int k = 0; k < is.length; k++) {
            biomes[k] = Biome.get(is[k]);
        }

        UpgradeData upgradeData = nbtCompound.contains("UpgradeData", 10) ? new UpgradeData(nbtCompound.getCompound("UpgradeData")) : UpgradeData.EMPTY;
        ProtoChunk protoChunk = new ProtoChunk(i, j, upgradeData);
        protoChunk.setBiomes(biomes);
        protoChunk.setStatus(nbtCompound.getString("Status"));
        NbtList nbtList = nbtCompound.getList("Sections", 10);
        protoChunk.setSections(this.createSectionsFromNbt(worldAccess, nbtList));
        NbtList nbtList2 = nbtCompound.getList("Entities", 10);

        for (int l = 0; l < nbtList2.size(); l++) {
            protoChunk.addEntity(nbtList2.getCompound(l));
        }

        NbtList nbtList3 = nbtCompound.getList("TileEntities", 10);

        for (int m = 0; m < nbtList3.size(); m++) {
            NbtCompound nbtCompound2 = nbtList3.getCompound(m);
            protoChunk.loadBlockEntity(nbtCompound2);
        }

        NbtList nbtList4 = nbtCompound.getList("Lights", 9);

        for (int n = 0; n < nbtList4.size(); n++) {
            NbtList nbtList5 = nbtList4.getList(n);

            for (int o = 0; o < nbtList5.size(); o++) {
                protoChunk.addLight(nbtList5.getShort(o), n);
            }
        }

        NbtList nbtList6 = nbtCompound.getList("PostProcessing", 9);

        for (int p = 0; p < nbtList6.size(); p++) {
            NbtList nbtList7 = nbtList6.getList(p);

            for (int q = 0; q < nbtList7.size(); q++) {
                protoChunk.markForPostProcessing(nbtList7.getShort(q), p);
            }
        }

        NbtList nbtList8 = nbtCompound.getList("ToBeTicked", 9);

        for (int r = 0; r < nbtList8.size(); r++) {
            NbtList nbtList9 = nbtList8.getList(r);

            for (int s = 0; s < nbtList9.size(); s++) {
                protoChunk.m_17493110(nbtList9.getShort(s), r);
            }
        }

        NbtCompound nbtCompound3 = nbtCompound.getCompound("Heightmaps");

        for (String string : nbtCompound3.getKeys()) {
            protoChunk.setHeightMap(HeightMap.Type.valueOf(string), nbtCompound3.getLongArray(string));
        }

        NbtCompound nbtCompound4 = nbtCompound.getCompound("Structures");
        protoChunk.setStructures(this.createStructureStartsFromNbt(worldAccess, nbtCompound4));
        protoChunk.setStructureReferences(this.createStructureReferencesFromNbt(nbtCompound4));
        return protoChunk;
    }

    private NbtList writeSectionsToNbt(World world, WorldChunkSection[] worldChunkSections) {
        NbtList nbtList = new NbtList();
        boolean bl = world.dimension.hasSkyLight();

        for (WorldChunkSection worldChunkSection : worldChunkSections) {
            if (worldChunkSection != WorldChunk.EMPTY) {
                NbtCompound nbtCompound = new NbtCompound();
                nbtCompound.putByte("Y", (byte)(worldChunkSection.getOffsetY() >> 4 & 0xFF));
                worldChunkSection.getBlockStateStorage().write(nbtCompound);
                nbtCompound.putByteArray("BlockLight", worldChunkSection.getBlockLightStorage().getData());
                if (bl) {
                    nbtCompound.putByteArray("SkyLight", worldChunkSection.getSkyLightStorage().getData());
                } else {
                    nbtCompound.putByteArray("SkyLight", new byte[worldChunkSection.getBlockLightStorage().getData().length]);
                }

                nbtList.addElement(nbtCompound);
            }
        }

        return nbtList;
    }

    private WorldChunkSection[] createSectionsFromNbt(WorldAccess worldAccess, NbtList nbtList) {
        int i = 16;
        WorldChunkSection[] worldChunkSections = new WorldChunkSection[16];
        boolean bl = worldAccess.getDimension().hasSkyLight();

        for (int j = 0; j < nbtList.size(); j++) {
            NbtCompound nbtCompound = nbtList.getCompound(j);
            int k = nbtCompound.getByte("Y");
            WorldChunkSection worldChunkSection = new WorldChunkSection(k << 4, bl);
            worldChunkSection.getBlockStateStorage().read(nbtCompound);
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

    private NbtList writeShortListToNbt(ShortList[] shortLists) {
        NbtList nbtList = new NbtList();

        for (ShortList shortList : shortLists) {
            NbtList nbtList2 = new NbtList();
            if (shortList != null) {
                for (Short short_ : shortList) {
                    nbtList2.addElement(new NbtShort(short_));
                }
            }

            nbtList.addElement(nbtList2);
        }

        return nbtList;
    }

    @Nullable
    public static Entity loadEntity(NbtCompound nbtCompound, World world, WorldChunk worldChunk) {
        Entity entity = createEntity(nbtCompound, world);
        if (entity == null) {
            return null;
        }

        worldChunk.addEntity(entity);
        if (nbtCompound.contains("Passengers", 9)) {
            NbtList nbtList = nbtCompound.getList("Passengers", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                Entity entity2 = loadEntity(nbtList.getCompound(i), world, worldChunk);
                if (entity2 != null) {
                    entity2.startRiding(entity, true);
                }
            }
        }

        return entity;
    }

    @Nullable
    public static Entity loadEntity(NbtCompound nbtCompound, World world, double d, double e, double f, boolean bl) {
        Entity entity = createEntity(nbtCompound, world);
        if (entity == null) {
            return null;
        }

        entity.setPositionAndAngles(d, e, f, entity.yaw, entity.pitch);
        if (bl && !world.addEntity(entity)) {
            return null;
        }

        if (nbtCompound.contains("Passengers", 9)) {
            NbtList nbtList = nbtCompound.getList("Passengers", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                Entity entity2 = loadEntity(nbtList.getCompound(i), world, d, e, f, bl);
                if (entity2 != null) {
                    entity2.startRiding(entity, true);
                }
            }
        }

        return entity;
    }

    @Nullable
    protected static Entity createEntity(NbtCompound nbtCompound, World world) {
        try {
            return EntityType.create(nbtCompound, world);
        } catch (RuntimeException runtimeException) {
            return null;
        }
    }

    public static void addEntityWithPassengers(Entity entity, World world) {
        if (world.addEntity(entity) && entity.hasPassengers()) {
            for (Entity entity2 : entity.getPassengers()) {
                addEntityWithPassengers(entity2, world);
            }
        }
    }

    @Nullable
    public static Entity loadEntity(NbtCompound nbtCompound, World world, boolean bl) {
        Entity entity = createEntity(nbtCompound, world);
        if (entity == null) {
            return null;
        }

        if (bl && !world.addEntity(entity)) {
            return null;
        }

        if (nbtCompound.contains("Passengers", 9)) {
            NbtList nbtList = nbtCompound.getList("Passengers", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                Entity entity2 = loadEntity(nbtList.getCompound(i), world, bl);
                if (entity2 != null) {
                    entity2.startRiding(entity, true);
                }
            }
        }

        return entity;
    }
}

