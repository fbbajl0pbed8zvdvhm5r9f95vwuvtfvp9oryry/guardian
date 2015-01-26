package net.minecraft.world.chunk.storage;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ScheduledTick;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkNibbleStorage;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;
import net.minecraft.world.chunk.storage.io.ChunkIo;
import net.minecraft.world.chunk.storage.io.ChunkIoTask;
import net.minecraft.world.storage.exception.SessionLockException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnvilChunkStorage implements ChunkStorage, ChunkIoTask {
    private static final Logger LOGGER = LogManager.getLogger();
    private List<AnvilChunkStorage.ChunkNbt> chunkSaveQueue = Lists.newArrayList();
    private Set<ChunkPos> queuedChunks = Sets.newHashSet();
    private Object lock = new Object();
    private final File dir;

    public AnvilChunkStorage(File file) {
        this.dir = file;
    }

    @Override
    public WorldChunk loadChunk(World world, int i, int j) throws IOException {
        NbtCompound nbtCompound = null;
        ChunkPos chunkPos = new ChunkPos(i, j);
        synchronized (this.lock) {
            if (this.queuedChunks.contains(chunkPos)) {
                for (int k = 0; k < this.chunkSaveQueue.size(); k++) {
                    if (this.chunkSaveQueue.get(k).pos.equals(chunkPos)) {
                        nbtCompound = this.chunkSaveQueue.get(k).data;
                        break;
                    }
                }
            }
        }

        if (nbtCompound == null) {
            DataInputStream dataInputStream = RegionIo.getChunkInputStream(this.dir, i, j);
            if (dataInputStream == null) {
                return null;
            }

            nbtCompound = NbtIo.read(dataInputStream);
        }

        return this.loadChunk(world, i, j, nbtCompound);
    }

    protected WorldChunk loadChunk(World world, int i, int j, NbtCompound nbtCompound) {
        if (!nbtCompound.contains("Level", 10)) {
            LOGGER.error("Chunk file at " + i + "," + j + " is missing level data, skipping");
            return null;
        }

        NbtCompound nbtCompound2 = nbtCompound.getCompound("Level");
        if (!nbtCompound2.contains("Sections", 9)) {
            LOGGER.error("Chunk file at " + i + "," + j + " is missing block data, skipping");
            return null;
        }

        WorldChunk worldChunk = this.createChunkFromNbt(world, nbtCompound2);
        if (!worldChunk.isAt(i, j)) {
            LOGGER.error(
                "Chunk file at "
                    + i
                    + ","
                    + j
                    + " is in the wrong location; relocating. (Expected "
                    + i
                    + ", "
                    + j
                    + ", got "
                    + worldChunk.chunkX
                    + ", "
                    + worldChunk.chunkZ
                    + ")"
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
            this.writeChunkToNbt(worldChunk, world, nbtCompound2);
            this.queueChunkSave(worldChunk.getPos(), nbtCompound);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    protected void queueChunkSave(ChunkPos chunkPos, NbtCompound nbtCompound) {
        synchronized (this.lock) {
            if (this.queuedChunks.contains(chunkPos)) {
                for (int i = 0; i < this.chunkSaveQueue.size(); i++) {
                    if (this.chunkSaveQueue.get(i).pos.equals(chunkPos)) {
                        this.chunkSaveQueue.set(i, new AnvilChunkStorage.ChunkNbt(chunkPos, nbtCompound));
                        return;
                    }
                }
            }

            this.chunkSaveQueue.add(new AnvilChunkStorage.ChunkNbt(chunkPos, nbtCompound));
            this.queuedChunks.add(chunkPos);
            ChunkIo.getInstance().registerTask(this);
        }
    }

    @Override
    public boolean run() {
        AnvilChunkStorage.ChunkNbt chunkNbt = null;
        synchronized (this.lock) {
            if (this.chunkSaveQueue.isEmpty()) {
                return false;
            }

            chunkNbt = this.chunkSaveQueue.remove(0);
            this.queuedChunks.remove(chunkNbt.pos);
        }

        if (chunkNbt != null) {
            try {
                this.saveChunk(chunkNbt);
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        }

        return true;
    }

    private void saveChunk(AnvilChunkStorage.ChunkNbt chunkNbt) throws IOException {
        DataOutputStream dataOutputStream = RegionIo.getChunkOutputStream(this.dir, chunkNbt.pos.x, chunkNbt.pos.z);
        NbtIo.write(chunkNbt.data, dataOutputStream);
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
        while (this.run()) {
        }
    }

    private void writeChunkToNbt(WorldChunk worldChunk, World world, NbtCompound nbtCompound) {
        nbtCompound.putByte("V", (byte)1);
        nbtCompound.putInt("xPos", worldChunk.chunkX);
        nbtCompound.putInt("zPos", worldChunk.chunkZ);
        nbtCompound.putLong("LastUpdate", world.getTime());
        nbtCompound.putIntArray("HeightMap", worldChunk.getHeightMap());
        nbtCompound.putBoolean("TerrainPopulated", worldChunk.isTerrainPopulated());
        nbtCompound.putBoolean("LightPopulated", worldChunk.isLightPopulated());
        nbtCompound.putLong("InhabitedTime", worldChunk.getInhabitedTime());
        WorldChunkSection[] worldChunkSections = worldChunk.getSections();
        NbtList nbtList = new NbtList();
        boolean bl = !world.dimension.hasNoSky();

        for (WorldChunkSection worldChunkSection : worldChunkSections) {
            if (worldChunkSection != null) {
                NbtCompound nbtCompound2 = new NbtCompound();
                nbtCompound2.putByte("Y", (byte)(worldChunkSection.getOffsetY() >> 4 & 0xFF));
                byte[] bs = new byte[worldChunkSection.getBlockStates().length];
                ChunkNibbleStorage chunkNibbleStorage = new ChunkNibbleStorage();
                ChunkNibbleStorage chunkNibbleStorage2 = null;

                for (int k = 0; k < worldChunkSection.getBlockStates().length; k++) {
                    char c = worldChunkSection.getBlockStates()[k];
                    int l = k & 15;
                    int m = k >> 8 & 15;
                    int n = k >> 4 & 15;
                    if (c >> '\f' != 0) {
                        if (chunkNibbleStorage2 == null) {
                            chunkNibbleStorage2 = new ChunkNibbleStorage();
                        }

                        chunkNibbleStorage2.set(l, m, n, c >> '\f');
                    }

                    bs[k] = (byte)(c >> 4 & 0xFF);
                    chunkNibbleStorage.set(l, m, n, c & 15);
                }

                nbtCompound2.putByteArray("Blocks", bs);
                nbtCompound2.putByteArray("Data", chunkNibbleStorage.getData());
                if (chunkNibbleStorage2 != null) {
                    nbtCompound2.putByteArray("Add", chunkNibbleStorage2.getData());
                }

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

        for (int o = 0; o < worldChunk.getEntities().length; o++) {
            for (Entity entity : worldChunk.getEntities()[o]) {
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
            NbtCompound nbtCompound4 = new NbtCompound();
            blockEntity.writeNbt(nbtCompound4);
            nbtList3.addElement(nbtCompound4);
        }

        nbtCompound.put("TileEntities", nbtList3);
        List<ScheduledTick> list = world.getScheduledTicks(worldChunk, false);
        if (list != null) {
            long p = world.getTime();
            NbtList nbtList4 = new NbtList();

            for (ScheduledTick scheduledTick : list) {
                NbtCompound nbtCompound5 = new NbtCompound();
                Identifier identifier = Block.REGISTRY.getKey(scheduledTick.getBlock());
                nbtCompound5.putString("i", identifier == null ? "" : identifier.toString());
                nbtCompound5.putInt("x", scheduledTick.pos.getX());
                nbtCompound5.putInt("y", scheduledTick.pos.getY());
                nbtCompound5.putInt("z", scheduledTick.pos.getZ());
                nbtCompound5.putInt("t", (int)(scheduledTick.time - p));
                nbtCompound5.putInt("p", scheduledTick.priority);
                nbtList4.addElement(nbtCompound5);
            }

            nbtCompound.put("TileTicks", nbtList4);
        }
    }

    private WorldChunk createChunkFromNbt(World world, NbtCompound nbtCompound) {
        int i = nbtCompound.getInt("xPos");
        int j = nbtCompound.getInt("zPos");
        WorldChunk worldChunk = new WorldChunk(world, i, j);
        worldChunk.setHeightMap(nbtCompound.getIntArray("HeightMap"));
        worldChunk.setTerrainPopulated(nbtCompound.getBoolean("TerrainPopulated"));
        worldChunk.setLightPopulated(nbtCompound.getBoolean("LightPopulated"));
        worldChunk.setInhabitedTime(nbtCompound.getLong("InhabitedTime"));
        NbtList nbtList = nbtCompound.getList("Sections", 10);
        int k = 16;
        WorldChunkSection[] worldChunkSections = new WorldChunkSection[k];
        boolean bl = !world.dimension.hasNoSky();

        for (int l = 0; l < nbtList.size(); l++) {
            NbtCompound nbtCompound2 = nbtList.getCompound(l);
            int m = nbtCompound2.getByte("Y");
            WorldChunkSection worldChunkSection = new WorldChunkSection(m << 4, bl);
            byte[] bs = nbtCompound2.getByteArray("Blocks");
            ChunkNibbleStorage chunkNibbleStorage = new ChunkNibbleStorage(nbtCompound2.getByteArray("Data"));
            ChunkNibbleStorage chunkNibbleStorage2 = nbtCompound2.contains("Add", 7) ? new ChunkNibbleStorage(nbtCompound2.getByteArray("Add")) : null;
            char[] cs = new char[bs.length];

            for (int n = 0; n < cs.length; n++) {
                int o = n & 15;
                int p = n >> 8 & 15;
                int q = n >> 4 & 15;
                int r = chunkNibbleStorage2 != null ? chunkNibbleStorage2.get(o, p, q) : 0;
                cs[n] = (char)(r << 12 | (bs[n] & 255) << 4 | chunkNibbleStorage.get(o, p, q));
            }

            worldChunkSection.setBlockStates(cs);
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

        NbtList nbtList2 = nbtCompound.getList("Entities", 10);
        if (nbtList2 != null) {
            for (int s = 0; s < nbtList2.size(); s++) {
                NbtCompound nbtCompound3 = nbtList2.getCompound(s);
                Entity entity = Entities.create(nbtCompound3, world);
                worldChunk.setHasEntities(true);
                if (entity != null) {
                    worldChunk.addEntity(entity);
                    Entity entity2 = entity;

                    for (NbtCompound nbtCompound4 = nbtCompound3; nbtCompound4.contains("Riding", 10); nbtCompound4 = nbtCompound4.getCompound("Riding")) {
                        Entity entity3 = Entities.create(nbtCompound4.getCompound("Riding"), world);
                        if (entity3 != null) {
                            worldChunk.addEntity(entity3);
                            entity2.startRiding(entity3);
                        }

                        entity2 = entity3;
                    }
                }
            }
        }

        NbtList nbtList3 = nbtCompound.getList("TileEntities", 10);
        if (nbtList3 != null) {
            for (int t = 0; t < nbtList3.size(); t++) {
                NbtCompound nbtCompound5 = nbtList3.getCompound(t);
                BlockEntity blockEntity = BlockEntity.fromNbt(nbtCompound5);
                if (blockEntity != null) {
                    worldChunk.addBlockEntity(blockEntity);
                }
            }
        }

        if (nbtCompound.contains("TileTicks", 9)) {
            NbtList nbtList4 = nbtCompound.getList("TileTicks", 10);
            if (nbtList4 != null) {
                for (int u = 0; u < nbtList4.size(); u++) {
                    NbtCompound nbtCompound6 = nbtList4.getCompound(u);
                    Block block;
                    if (nbtCompound6.contains("i", 8)) {
                        block = Block.byKey(nbtCompound6.getString("i"));
                    } else {
                        block = Block.byId(nbtCompound6.getInt("i"));
                    }

                    world.loadScheduledTick(
                        new BlockPos(nbtCompound6.getInt("x"), nbtCompound6.getInt("y"), nbtCompound6.getInt("z")),
                        block,
                        nbtCompound6.getInt("t"),
                        nbtCompound6.getInt("p")
                    );
                }
            }
        }

        return worldChunk;
    }

    static class ChunkNbt {
        public final ChunkPos pos;
        public final NbtCompound data;

        public ChunkNbt(ChunkPos chunkPos, NbtCompound nbtCompound) {
            this.pos = chunkPos;
            this.data = nbtCompound;
        }
    }
}

