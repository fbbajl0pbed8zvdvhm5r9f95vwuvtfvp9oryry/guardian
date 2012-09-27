package net.minecraft.world.chunk.storage;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ScheduledTick;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkNibbleStorage;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;
import net.minecraft.world.chunk.storage.io.ChunkIo;
import net.minecraft.world.chunk.storage.io.ChunkIoTask;

public class AnvilChunkStorage implements ChunkIoTask, ChunkStorage {
    private List chunkSaveQueue = new ArrayList();
    private Set queuedChunks = new HashSet();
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
                for (AnvilChunkStorage__ChunkNbt var8 : this.chunkSaveQueue) {
                    if (var8.pos.equals(var5)) {
                        var4 = var8.data;
                        break;
                    }
                }
            }
        }

        if (var4 == null) {
            DataInputStream var11 = RegionIo.getChunkInputStream(this.dir, var2, var3);
            if (var11 == null) {
                return null;
            }

            var4 = NbtIo.read(var11);
        }

        return this.loadChunk(var1, var2, var3, var4);
    }

    protected WorldChunk loadChunk(World var1, int var2, int var3, NbtCompound var4) {
        if (!var4.contains("Level")) {
            System.out.println("Chunk file at " + var2 + "," + var3 + " is missing level data, skipping");
            return null;
        }

        if (!var4.getCompound("Level").contains("Sections")) {
            System.out.println("Chunk file at " + var2 + "," + var3 + " is missing block data, skipping");
            return null;
        }

        WorldChunk var5 = this.createChunkFromNbt(var1, var4.getCompound("Level"));
        if (!var5.isAt(var2, var3)) {
            System.out
                .println(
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
    }

    private void writeChunkToNbt(WorldChunk var1, World var2, NbtCompound var3) {
        var3.putInt("xPos", var1.chunkX);
        var3.putInt("zPos", var1.chunkZ);
        var3.putLong("LastUpdate", var2.getTime());
        var3.putIntArray("HeightMap", var1.heightMap);
        var3.putBoolean("TerrainPopulated", var1.terrainPopulated);
        var3.putBoolean("DoLighting", var1.doLighting);
        WorldChunkSection[] var4 = var1.getSections();
        NbtList var5 = new NbtList("Sections");

        for (WorldChunkSection var9 : var4) {
            if (var9 != null) {
                NbtCompound var10 = new NbtCompound();
                var10.putByte("Y", (byte)(var9.getOffsetY() >> 4 & 0xFF));
                var10.putByteArray("Blocks", var9.getBlockIdsLower());
                if (var9.getBlockIdsUpperStorage() != null) {
                    var10.putByteArray("Add", var9.getBlockIdsUpperStorage().data);
                }

                var10.putByteArray("Data", var9.getBlockMetadataStorage().data);
                var10.putByteArray("SkyLight", var9.getSkyLightStorage().data);
                var10.putByteArray("BlockLight", var9.getBlockLightStorage().data);
                var5.addElement(var10);
            }
        }

        var3.put("Sections", var5);
        var3.putByteArray("Biomes", var1.getBiomes());
        var1.lastSaveHadEntities = false;
        NbtList var15 = new NbtList();

        for (int var16 = 0; var16 < var1.entities.length; var16++) {
            for (Entity var21 : var1.entities[var16]) {
                var1.lastSaveHadEntities = true;
                NbtCompound var24 = new NbtCompound();
                if (var21.writeNbt(var24)) {
                    var15.addElement(var24);
                }
            }
        }

        var3.put("Entities", var15);
        NbtList var17 = new NbtList();

        for (BlockEntity var22 : var1.blockEntities.values()) {
            NbtCompound var25 = new NbtCompound();
            var22.writeNbt(var25);
            var17.addElement(var25);
        }

        var3.put("TileEntities", var17);
        List var20 = var2.getScheduledTicks(var1, false);
        if (var20 != null) {
            long var23 = var2.getTime();
            NbtList var11 = new NbtList();

            for (ScheduledTick var13 : var20) {
                NbtCompound var14 = new NbtCompound();
                var14.putInt("i", var13.block);
                var14.putInt("x", var13.x);
                var14.putInt("y", var13.y);
                var14.putInt("z", var13.z);
                var14.putInt("t", (int)(var13.time - var23));
                var11.addElement(var14);
            }

            var3.put("TileTicks", var11);
        }
    }

    private WorldChunk createChunkFromNbt(World var1, NbtCompound var2) {
        int var3 = var2.getInt("xPos");
        int var4 = var2.getInt("zPos");
        WorldChunk var5 = new WorldChunk(var1, var3, var4);
        var5.heightMap = var2.getIntArray("HeightMap");
        var5.terrainPopulated = var2.getBoolean("TerrainPopulated");
        var5.doLighting = var2.contains("DoLighting") ? var2.getBoolean("DoLighting") : true;
        NbtList var6 = var2.getList("Sections");
        byte var7 = 16;
        WorldChunkSection[] var8 = new WorldChunkSection[var7];

        for (int var9 = 0; var9 < var6.size(); var9++) {
            NbtCompound var10 = (NbtCompound)var6.get(var9);
            byte var11 = var10.getByte("Y");
            WorldChunkSection var12 = new WorldChunkSection(var11 << 4);
            var12.setBlockIdsLower(var10.getByteArray("Blocks"));
            if (var10.contains("Add")) {
                var12.setBlockIdsUpperStorage(new ChunkNibbleStorage(var10.getByteArray("Add"), 4));
            }

            var12.setBlockMetadataStorage(new ChunkNibbleStorage(var10.getByteArray("Data"), 4));
            var12.setSkyLightStorage(new ChunkNibbleStorage(var10.getByteArray("SkyLight"), 4));
            var12.setBlockLightStorage(new ChunkNibbleStorage(var10.getByteArray("BlockLight"), 4));
            var12.validateBlockCounters();
            var8[var11] = var12;
        }

        var5.setSections(var8);
        if (var2.contains("Biomes")) {
            var5.setBiomes(var2.getByteArray("Biomes"));
        }

        NbtList var14 = var2.getList("Entities");
        if (var14 != null) {
            for (int var15 = 0; var15 < var14.size(); var15++) {
                NbtCompound var17 = (NbtCompound)var14.get(var15);
                Entity var20 = Entities.create(var17, var1);
                var5.lastSaveHadEntities = true;
                if (var20 != null) {
                    var5.addEntity(var20);
                }
            }
        }

        NbtList var16 = var2.getList("TileEntities");
        if (var16 != null) {
            for (int var18 = 0; var18 < var16.size(); var18++) {
                NbtCompound var21 = (NbtCompound)var16.get(var18);
                BlockEntity var13 = BlockEntity.fromNbt(var21);
                if (var13 != null) {
                    var5.addBlockEntity(var13);
                }
            }
        }

        if (var2.contains("TileTicks")) {
            NbtList var19 = var2.getList("TileTicks");
            if (var19 != null) {
                for (int var22 = 0; var22 < var19.size(); var22++) {
                    NbtCompound var23 = (NbtCompound)var19.get(var22);
                    var1.loadScheduledTick(var23.getInt("x"), var23.getInt("y"), var23.getInt("z"), var23.getInt("i"), var23.getInt("t"));
                }
            }
        }

        return var5;
    }
}

