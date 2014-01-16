package net.minecraft.world.chunk.storage;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ScheduledTick;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkNibbleStorage;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;
import net.minecraft.world.chunk.storage.io.ChunkIo;
import net.minecraft.world.chunk.storage.io.ChunkIoTask;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnvilChunkStorage implements ChunkStorage, ChunkIoTask {
    private static final Logger LOGGER = LogManager.getLogger();
    private List chunkSaveQueue = Lists.newArrayList();
    private Set queuedChunks = Sets.newHashSet();
    private Object lock = new Object();
    private final File dir;

    public AnvilChunkStorage(File var1) {
        this.dir = var1;
    }

    @Override
    public WorldChunk loadChunk(World var1, int var2, int var3) {
        NbtCompound var4 = null;
        ChunkPos var5 = new ChunkPos(var2, var3);
        synchronized (this.lock) {
            if (this.queuedChunks.contains(var5)) {
                for (int var7 = 0; var7 < this.chunkSaveQueue.size(); var7++) {
                    if (((AnvilChunkStorage__ChunkNbt)this.chunkSaveQueue.get(var7)).pos.equals(var5)) {
                        var4 = ((AnvilChunkStorage__ChunkNbt)this.chunkSaveQueue.get(var7)).data;
                        break;
                    }
                }
            }
        }

        if (var4 == null) {
            DataInputStream var10 = RegionIo.getChunkInputStream(this.dir, var2, var3);
            if (var10 == null) {
                return null;
            }

            var4 = NbtIo.read(var10);
        }

        return this.loadChunk(var1, var2, var3, var4);
    }

    protected WorldChunk loadChunk(World var1, int var2, int var3, NbtCompound var4) {
        if (!var4.contains("Level", 10)) {
            LOGGER.error("Chunk file at " + var2 + "," + var3 + " is missing level data, skipping");
            return null;
        }

        if (!var4.getCompound("Level").contains("Sections", 9)) {
            LOGGER.error("Chunk file at " + var2 + "," + var3 + " is missing block data, skipping");
            return null;
        }

        WorldChunk var5 = this.createChunkFromNbt(var1, var4.getCompound("Level"));
        if (!var5.isAt(var2, var3)) {
            LOGGER.error(
                "Chunk file at "
                    + var2
                    + ","
                    + var3
                    + " is in the wrong location; relocating. (Expected "
                    + var2
                    + ", "
                    + var3
                    + ", got "
                    + var5.chunkX
                    + ", "
                    + var5.chunkZ
                    + ")"
            );
            var4.putInt("xPos", var2);
            var4.putInt("zPos", var3);
            var5 = this.createChunkFromNbt(var1, var4.getCompound("Level"));
        }

        return var5;
    }

    @Override
    public void saveChunk(World var1, WorldChunk var2) {
        var1.checkSessionLock();

        try {
            NbtCompound var3 = new NbtCompound();
            NbtCompound var4 = new NbtCompound();
            var3.put("Level", var4);
            this.writeChunkToNbt(var2, var1, var4);
            this.queueChunkSave(var2.getPos(), var3);
        } catch (Exception var5) {
            var5.printStackTrace();
        }
    }

    protected void queueChunkSave(ChunkPos var1, NbtCompound var2) {
        synchronized (this.lock) {
            if (this.queuedChunks.contains(var1)) {
                for (int var4 = 0; var4 < this.chunkSaveQueue.size(); var4++) {
                    if (((AnvilChunkStorage__ChunkNbt)this.chunkSaveQueue.get(var4)).pos.equals(var1)) {
                        this.chunkSaveQueue.set(var4, new AnvilChunkStorage__ChunkNbt(var1, var2));
                        return;
                    }
                }
            }

            this.chunkSaveQueue.add(new AnvilChunkStorage__ChunkNbt(var1, var2));
            this.queuedChunks.add(var1);
            ChunkIo.INSTANCE.registerTask(this);
        }
    }

    @Override
    public boolean run() {
        AnvilChunkStorage__ChunkNbt var1 = null;
        synchronized (this.lock) {
            if (this.chunkSaveQueue.isEmpty()) {
                return false;
            }

            var1 = (AnvilChunkStorage__ChunkNbt)this.chunkSaveQueue.remove(0);
            this.queuedChunks.remove(var1.pos);
        }

        if (var1 != null) {
            try {
                this.saveChunk(var1);
            } catch (Exception var4) {
                var4.printStackTrace();
            }
        }

        return true;
    }

    private void saveChunk(AnvilChunkStorage__ChunkNbt var1) {
        DataOutputStream var2 = RegionIo.getChunkOutputStream(this.dir, var1.pos.x, var1.pos.z);
        NbtIo.write(var1.data, var2);
        var2.close();
    }

    @Override
    public void saveEntities(World var1, WorldChunk var2) {
    }

    @Override
    public void tick() {
    }

    @Override
    public void flush() {
        while (this.run()) {
        }
    }

    private void writeChunkToNbt(WorldChunk var1, World var2, NbtCompound var3) {
        var3.putByte("V", (byte)1);
        var3.putInt("xPos", var1.chunkX);
        var3.putInt("zPos", var1.chunkZ);
        var3.putLong("LastUpdate", var2.getTime());
        var3.putIntArray("HeightMap", var1.getHeightMap());
        var3.putBoolean("TerrainPopulated", var1.isTerrainPopulated());
        var3.putBoolean("LightPopulated", var1.isLightPopulated());
        var3.putLong("InhabitedTime", var1.getInhabitedTime());
        WorldChunkSection[] var4 = var1.getSections();
        NbtList var5 = new NbtList();
        boolean var6 = !var2.dimension.hasNoSky();

        for (WorldChunkSection var10 : var4) {
            if (var10 != null) {
                NbtCompound var11 = new NbtCompound();
                var11.putByte("Y", (byte)(var10.getOffsetY() >> 4 & 0xFF));
                var11.putByteArray("Blocks", var10.getBlockIdsLower());
                if (var10.getBlockIdsUpperStorage() != null) {
                    var11.putByteArray("Add", var10.getBlockIdsUpperStorage().getData());
                }

                var11.putByteArray("Data", var10.getBlockMetadataStorage().getData());
                var11.putByteArray("BlockLight", var10.getBlockLightStorage().getData());
                if (var6) {
                    var11.putByteArray("SkyLight", var10.getSkyLightStorage().getData());
                } else {
                    var11.putByteArray("SkyLight", new byte[var10.getBlockLightStorage().getData().length]);
                }

                var5.addElement(var11);
            }
        }

        var3.put("Sections", var5);
        var3.putByteArray("Biomes", var1.getBiomes());
        var1.setHasEntities(false);
        NbtList var17 = new NbtList();

        for (int var18 = 0; var18 < var1.getEntities().length; var18++) {
            for (Entity var23 : var1.getEntities()[var18]) {
                NbtCompound var26 = new NbtCompound();
                if (var23.writeNbtIfNotMount(var26)) {
                    var1.setHasEntities(true);
                    var17.addElement(var26);
                }
            }
        }

        var3.put("Entities", var17);
        NbtList var19 = new NbtList();

        for (BlockEntity var24 : var1.getBlockEntities().values()) {
            NbtCompound var27 = new NbtCompound();
            var24.writeNbt(var27);
            var19.addElement(var27);
        }

        var3.put("TileEntities", var19);
        List var22 = var2.getScheduledTicks(var1, false);
        if (var22 != null) {
            long var25 = var2.getTime();
            NbtList var12 = new NbtList();

            for (ScheduledTick var14 : var22) {
                NbtCompound var15 = new NbtCompound();
                String var16 = Block.REGISTRY.getKey(var14.getBlock());
                var15.putString("i", var16 == null ? "" : var16);
                var15.putInt("x", var14.pos.getX());
                var15.putInt("y", var14.pos.getY());
                var15.putInt("z", var14.pos.getZ());
                var15.putInt("t", (int)(var14.time - var25));
                var15.putInt("p", var14.priority);
                var12.addElement(var15);
            }

            var3.put("TileTicks", var12);
        }
    }

    private WorldChunk createChunkFromNbt(World var1, NbtCompound var2) {
        int var3 = var2.getInt("xPos");
        int var4 = var2.getInt("zPos");
        WorldChunk var5 = new WorldChunk(var1, var3, var4);
        var5.setHeightMap(var2.getIntArray("HeightMap"));
        var5.setTerrainPopulated(var2.getBoolean("TerrainPopulated"));
        var5.setLightPopulated(var2.getBoolean("LightPopulated"));
        var5.setInhabitedTime(var2.getLong("InhabitedTime"));
        NbtList var6 = var2.getList("Sections", 10);
        byte var7 = 16;
        WorldChunkSection[] var8 = new WorldChunkSection[var7];
        boolean var9 = !var1.dimension.hasNoSky();

        for (int var10 = 0; var10 < var6.size(); var10++) {
            NbtCompound var11 = var6.getCompound(var10);
            byte var12 = var11.getByte("Y");
            WorldChunkSection var13 = new WorldChunkSection(var12 << 4, var9);
            var13.setBlockIdsLower(var11.getByteArray("Blocks"));
            if (var11.contains("Add", 7)) {
                var13.setBlockIdsUpperStorage(new ChunkNibbleStorage(var11.getByteArray("Add"), 4));
            }

            var13.setBlockMetadataStorage(new ChunkNibbleStorage(var11.getByteArray("Data"), 4));
            var13.setBlockLightStorage(new ChunkNibbleStorage(var11.getByteArray("BlockLight"), 4));
            if (var9) {
                var13.setSkyLightStorage(new ChunkNibbleStorage(var11.getByteArray("SkyLight"), 4));
            }

            var13.validateBlockCounters();
            var8[var12] = var13;
        }

        var5.setSections(var8);
        if (var2.contains("Biomes", 7)) {
            var5.setBiomes(var2.getByteArray("Biomes"));
        }

        NbtList var17 = var2.getList("Entities", 10);
        if (var17 != null) {
            for (int var18 = 0; var18 < var17.size(); var18++) {
                NbtCompound var20 = var17.getCompound(var18);
                Entity var23 = Entities.create(var20, var1);
                var5.setHasEntities(true);
                if (var23 != null) {
                    var5.addEntity(var23);
                    Entity var14 = var23;

                    for (NbtCompound var15 = var20; var15.contains("Riding", 10); var15 = var15.getCompound("Riding")) {
                        Entity var16 = Entities.create(var15.getCompound("Riding"), var1);
                        if (var16 != null) {
                            var5.addEntity(var16);
                            var14.startRiding(var16);
                        }

                        var14 = var16;
                    }
                }
            }
        }

        NbtList var19 = var2.getList("TileEntities", 10);
        if (var19 != null) {
            for (int var21 = 0; var21 < var19.size(); var21++) {
                NbtCompound var24 = var19.getCompound(var21);
                BlockEntity var26 = BlockEntity.fromNbt(var24);
                if (var26 != null) {
                    var5.addBlockEntity(var26);
                }
            }
        }

        if (var2.contains("TileTicks", 9)) {
            NbtList var22 = var2.getList("TileTicks", 10);
            if (var22 != null) {
                for (int var25 = 0; var25 < var22.size(); var25++) {
                    NbtCompound var27 = var22.getCompound(var25);
                    Block var28;
                    if (var27.contains("i", 8)) {
                        var28 = Block.byKey(var27.getString("i"));
                    } else {
                        var28 = Block.byId(var27.getInt("i"));
                    }

                    var1.loadScheduledTick(new BlockPos(var27.getInt("x"), var27.getInt("y"), var27.getInt("z")), var28, var27.getInt("t"), var27.getInt("p"));
                }
            }
        }

        return var5;
    }
}

