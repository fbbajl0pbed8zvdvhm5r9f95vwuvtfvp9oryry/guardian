package net.minecraft.world.chunk.storage;

import com.google.common.collect.Maps;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ScheduledTick;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.Schema;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkNibbleStorage;
import net.minecraft.world.chunk.UpgradeData;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;
import net.minecraft.world.chunk.storage.io.ChunkIo;
import net.minecraft.world.chunk.storage.io.ChunkIoTask;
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
    @Override
    public WorldChunk loadChunk(World world, int i, int j, Consumer<WorldChunk> consumer) throws IOException {
        ChunkPos chunkPos = new ChunkPos(i, j);
        NbtCompound nbtCompound = this.chunkSaveQueue.get(chunkPos);
        if (nbtCompound == null) {
            DataInputStream dataInputStream = RegionIo.getChunkInputStream(this.dir, i, j);
            if (dataInputStream == null) {
                return null;
            }

            nbtCompound = this.dfu.run(References.CHUNK, NbtIo.read(dataInputStream));
        }

        WorldChunk worldChunk = this.loadChunk(world, i, j, nbtCompound);
        if (worldChunk != null) {
            consumer.accept(worldChunk);
            this.readChunkFromNbt(nbtCompound.getCompound("Level"), worldChunk);
        }

        return worldChunk;
    }

    @Override
    public boolean doesChunkExist(int i, int j) {
        ChunkPos chunkPos = new ChunkPos(i, j);
        NbtCompound nbtCompound = this.chunkSaveQueue.get(chunkPos);
        return nbtCompound != null ? true : RegionIo.hasChunkData(this.dir, i, j);
    }

    @Nullable
    protected WorldChunk loadChunk(World world, int i, int j, NbtCompound nbtCompound) {
        if (!nbtCompound.contains("Level", 10)) {
            LOGGER.error("Chunk file at {},{} is missing level data, skipping", i, j);
            return null;
        }

        NbtCompound nbtCompound2 = nbtCompound.getCompound("Level");
        if (!nbtCompound2.contains("Sections", 9)) {
            LOGGER.error("Chunk file at {},{} is missing block data, skipping", i, j);
            return null;
        }

        WorldChunk worldChunk = this.createChunkFromNbt(world, nbtCompound2);
        if (!worldChunk.isAt(i, j)) {
            LOGGER.error(
                "Chunk file at {},{} is in the wrong location; relocating. (Expected {}, {}, got {}, {})", i, j, i, j, worldChunk.chunkX, worldChunk.chunkZ
            );
            nbtCompound2.putInt("xPos", i);
            nbtCompound2.putInt("zPos", j);
            worldChunk = this.createChunkFromNbt(world, nbtCompound2);
        }

        return worldChunk;
    }

    @Override
    public void saveChunk(World world, WorldChunk worldChunk) throws IOException, SessionLockException {
        world.checkSessionLock();

        try {
            NbtCompound nbtCompound = new NbtCompound();
            NbtCompound nbtCompound2 = new NbtCompound();
            nbtCompound.put("Level", nbtCompound2);
            nbtCompound.putInt("DataVersion", 1463);
            this.writeChunkToNbt(worldChunk, world, nbtCompound2);
            this.queueChunkSave(worldChunk.getPos(), nbtCompound);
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

    private void saveChunk(ChunkPos chunkPos, NbtCompound nbtCompound) throws IOException {
        DataOutputStream dataOutputStream = RegionIo.getChunkOutputStream(this.dir, chunkPos.x, chunkPos.z);
        NbtIo.write(nbtCompound, dataOutputStream);
        dataOutputStream.close();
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

    private void writeChunkToNbt(WorldChunk worldChunk, World world, NbtCompound nbtCompound) {
        nbtCompound.putInt("xPos", worldChunk.chunkX);
        nbtCompound.putInt("zPos", worldChunk.chunkZ);
        nbtCompound.putLong("LastUpdate", world.getTime());
        nbtCompound.putIntArray("HeightMap", worldChunk.getHeightMap());
        nbtCompound.putBoolean("TerrainPopulated", worldChunk.isTerrainPopulated());
        nbtCompound.putBoolean("LightPopulated", worldChunk.isLightPopulated());
        nbtCompound.putLong("InhabitedTime", worldChunk.getInhabitedTime());
        UpgradeData upgradeData = worldChunk.getUpgradeData();
        if (!upgradeData.isEmpty()) {
            nbtCompound.put("UpgradeData", upgradeData.toNbt());
        }

        WorldChunkSection[] worldChunkSections = worldChunk.getSections();
        NbtList nbtList = new NbtList();
        boolean bl = world.dimension.hasSkyLight();

        for (WorldChunkSection worldChunkSection : worldChunkSections) {
            if (worldChunkSection != WorldChunk.EMPTY) {
                NbtCompound nbtCompound2 = new NbtCompound();
                nbtCompound2.putByte("Y", (byte)(worldChunkSection.getOffsetY() >> 4 & 0xFF));
                worldChunkSection.getBlockStateStorage().write(nbtCompound2);
                nbtCompound2.putByteArray("BlockLight", worldChunkSection.getBlockLightStorage().getData());
                if (bl) {
                    nbtCompound2.putByteArray("SkyLight", worldChunkSection.getSkyLightStorage().getData());
                } else {
                    nbtCompound2.putByteArray("SkyLight", new byte[worldChunkSection.getBlockLightStorage().getData().length]);
                }

                nbtList.addElement(nbtCompound2);
            }
        }

        nbtCompound.put("Sections", nbtList);
        nbtCompound.putByteArray("Biomes", worldChunk.getBiomes());
        worldChunk.setHasEntities(false);
        NbtList nbtList2 = new NbtList();

        for (int i = 0; i < worldChunk.getEntities().length; i++) {
            for (Entity entity : worldChunk.getEntities()[i]) {
                NbtCompound nbtCompound3 = new NbtCompound();
                if (entity.writeNbtIfNotMount(nbtCompound3)) {
                    worldChunk.setHasEntities(true);
                    nbtList2.addElement(nbtCompound3);
                }
            }
        }

        nbtCompound.put("Entities", nbtList2);
        NbtList nbtList3 = new NbtList();

        for (BlockEntity blockEntity : worldChunk.getBlockEntities().values()) {
            NbtCompound nbtCompound4 = blockEntity.writeNbt(new NbtCompound());
            nbtList3.addElement(nbtCompound4);
        }

        nbtCompound.put("TileEntities", nbtList3);
        List<ScheduledTick> list = world.getScheduledTicks(worldChunk, false);
        if (list != null) {
            long l = world.getTime();
            NbtList nbtList4 = new NbtList();

            for (ScheduledTick scheduledTick : list) {
                NbtCompound nbtCompound5 = new NbtCompound();
                Identifier identifier = Block.REGISTRY.getKey(scheduledTick.getBlock());
                nbtCompound5.putString("i", identifier.toString());
                nbtCompound5.putInt("x", scheduledTick.pos.getX());
                nbtCompound5.putInt("y", scheduledTick.pos.getY());
                nbtCompound5.putInt("z", scheduledTick.pos.getZ());
                nbtCompound5.putInt("t", (int)(scheduledTick.time - l));
                nbtCompound5.putInt("p", scheduledTick.priority);
                nbtList4.addElement(nbtCompound5);
            }

            nbtCompound.put("TileTicks", nbtList4);
        }
    }

    private WorldChunk createChunkFromNbt(World world, NbtCompound nbtCompound) {
        int i = nbtCompound.getInt("xPos");
        int j = nbtCompound.getInt("zPos");
        UpgradeData upgradeData = nbtCompound.contains("UpgradeData", 10) ? new UpgradeData(nbtCompound.getCompound("UpgradeData")) : UpgradeData.EMPTY;
        WorldChunk worldChunk = new WorldChunk(world, i, j, upgradeData);
        worldChunk.setHeightMap(nbtCompound.getIntArray("HeightMap"));
        worldChunk.setTerrainPopulated(nbtCompound.getBoolean("TerrainPopulated"));
        worldChunk.setLightPopulated(nbtCompound.getBoolean("LightPopulated"));
        worldChunk.setInhabitedTime(nbtCompound.getLong("InhabitedTime"));
        NbtList nbtList = nbtCompound.getList("Sections", 10);
        int k = 16;
        WorldChunkSection[] worldChunkSections = new WorldChunkSection[16];
        boolean bl = world.dimension.hasSkyLight();

        for (int l = 0; l < nbtList.size(); l++) {
            NbtCompound nbtCompound2 = nbtList.getCompound(l);
            int m = nbtCompound2.getByte("Y");
            WorldChunkSection worldChunkSection = new WorldChunkSection(m << 4, bl);
            worldChunkSection.getBlockStateStorage().read(nbtCompound2);
            worldChunkSection.setBlockLightStorage(new ChunkNibbleStorage(nbtCompound2.getByteArray("BlockLight")));
            if (bl) {
                worldChunkSection.setSkyLightStorage(new ChunkNibbleStorage(nbtCompound2.getByteArray("SkyLight")));
            }

            worldChunkSection.validateBlockCounters();
            worldChunkSections[m] = worldChunkSection;
        }

        worldChunk.setSections(worldChunkSections);
        if (nbtCompound.contains("Biomes", 7)) {
            worldChunk.setBiomes(nbtCompound.getByteArray("Biomes"));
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

