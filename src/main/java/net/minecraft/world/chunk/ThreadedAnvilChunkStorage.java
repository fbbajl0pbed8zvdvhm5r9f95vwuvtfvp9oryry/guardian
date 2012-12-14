package net.minecraft.world.chunk;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.FileIoCallback;
import net.minecraft.util.FileIoThread;
import net.minecraft.util.ScheduledTick;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;

public class ThreadedAnvilChunkStorage implements FileIoCallback, ChunkStorage {
    private List field_4779 = new ArrayList();
    private Set chunksBeingSaved = new HashSet();
    private Object field_4781 = new Object();
    private final File saveLocation;

    public ThreadedAnvilChunkStorage(File var1) {
        this.saveLocation = var1;
    }

    @Override
    public Chunk loadChunk(World var1, int var2, int var3) {
        NbtCompound var4 = null;
        ChunkPos var5 = new ChunkPos(var2, var3);
        synchronized (this.field_4781) {
            if (this.chunksBeingSaved.contains(var5)) {
                for (int var7 = 0; var7 < this.field_4779.size(); var7++) {
                    if (((class_1206)this.field_4779.get(var7)).field_4783.equals(var5)) {
                        var4 = ((class_1206)this.field_4779.get(var7)).field_4784;
                        break;
                    }
                }
            }
        }

        if (var4 == null) {
            DataInputStream var10 = RegionIo.read(this.saveLocation, var2, var3);
            if (var10 == null) {
                return null;
            }

            var4 = NbtIo.read(var10);
        }

        return this.validateChunk(var1, var2, var3, var4);
    }

    protected Chunk validateChunk(World var1, int var2, int var3, NbtCompound var4) {
        if (!var4.contains("Level")) {
            System.out.println("Chunk file at " + var2 + "," + var3 + " is missing level data, skipping");
            return null;
        }

        if (!var4.getCompound("Level").contains("Sections")) {
            System.out.println("Chunk file at " + var2 + "," + var3 + " is missing block data, skipping");
            return null;
        }

        Chunk var5 = this.getChunk(var1, var4.getCompound("Level"));
        if (!var5.isChunkEqual(var2, var3)) {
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
            var5 = this.getChunk(var1, var4.getCompound("Level"));
        }

        return var5;
    }

    @Override
    public void writeChunk(World var1, Chunk var2) {
        var1.readSaveLock();

        try {
            NbtCompound var3 = new NbtCompound();
            NbtCompound var4 = new NbtCompound();
            var3.put("Level", (NbtElement)var4);
            this.putChunk(var2, var1, var4);
            this.registerChunkChecker(var2.getChunkPos(), var3);
        } catch (Exception var5) {
            var5.printStackTrace();
        }
    }

    protected void registerChunkChecker(ChunkPos var1, NbtCompound var2) {
        synchronized (this.field_4781) {
            if (this.chunksBeingSaved.contains(var1)) {
                for (int var4 = 0; var4 < this.field_4779.size(); var4++) {
                    if (((class_1206)this.field_4779.get(var4)).field_4783.equals(var1)) {
                        this.field_4779.set(var4, new class_1206(var1, var2));
                        return;
                    }
                }
            }

            this.field_4779.add(new class_1206(var1, var2));
            this.chunksBeingSaved.add(var1);
            FileIoThread.INSTANCE.registerCallback(this);
        }
    }

    @Override
    public boolean saveNextChunk() {
        class_1206 var1 = null;
        synchronized (this.field_4781) {
            if (this.field_4779.isEmpty()) {
                return false;
            }

            var1 = (class_1206)this.field_4779.remove(0);
            this.chunksBeingSaved.remove(var1.field_4783);
        }

        if (var1 != null) {
            try {
                this.method_3975(var1);
            } catch (Exception var4) {
                var4.printStackTrace();
            }
        }

        return true;
    }

    private void method_3975(class_1206 var1) {
        DataOutputStream var2 = RegionIo.write(this.saveLocation, var1.field_4783.x, var1.field_4783.z);
        NbtIo.method_1345(var1.field_4784, var2);
        var2.close();
    }

    @Override
    public void writeEntities(World var1, Chunk var2) {
    }

    @Override
    public void method_3950() {
    }

    @Override
    public void save() {
    }

    private void putChunk(Chunk var1, World var2, NbtCompound var3) {
        var3.putInt("xPos", var1.chunkX);
        var3.putInt("zPos", var1.chunkZ);
        var3.putLong("LastUpdate", var2.getLastUpdateTime());
        var3.putIntArray("HeightMap", var1.heightmap);
        var3.putBoolean("TerrainPopulated", var1.terrainPopulated);
        ChunkSection[] var4 = var1.getBlockStorage();
        NbtList var5 = new NbtList("Sections");

        for (ChunkSection var9 : var4) {
            if (var9 != null) {
                NbtCompound var10 = new NbtCompound();
                var10.putByte("Y", (byte)(var9.getYOffset() >> 4 & 0xFF));
                var10.putByteArray("Blocks", var9.getBlocks());
                if (var9.method_3944() != null) {
                    var10.putByteArray("Add", var9.method_3944().bytes);
                }

                var10.putByteArray("Data", var9.getBlockData().bytes);
                var10.putByteArray("SkyLight", var9.getSkyLight().bytes);
                var10.putByteArray("BlockLight", var9.getBlockLight().bytes);
                var5.addItem(var10);
            }
        }

        var3.put("Sections", var5);
        var3.putByteArray("Biomes", var1.getBiomeArray());
        var1.containsEntities = false;
        NbtList var15 = new NbtList();

        for (int var16 = 0; var16 < var1.entities.length; var16++) {
            for (Entity var21 : var1.entities[var16]) {
                var1.containsEntities = true;
                NbtCompound var24 = new NbtCompound();
                if (var21.saveToNbt(var24)) {
                    var15.addItem(var24);
                }
            }
        }

        var3.put("Entities", var15);
        NbtList var17 = new NbtList();

        for (BlockEntity var22 : var1.blockEntities.values()) {
            NbtCompound var25 = new NbtCompound();
            var22.toNbt(var25);
            var17.addItem(var25);
        }

        var3.put("TileEntities", var17);
        List var20 = var2.getScheduledTicks(var1, false);
        if (var20 != null) {
            long var23 = var2.getLastUpdateTime();
            NbtList var11 = new NbtList();

            for (ScheduledTick var13 : var20) {
                NbtCompound var14 = new NbtCompound();
                var14.putInt("i", var13.blockId);
                var14.putInt("x", var13.x);
                var14.putInt("y", var13.y);
                var14.putInt("z", var13.z);
                var14.putInt("t", (int)(var13.time - var23));
                var11.addItem(var14);
            }

            var3.put("TileTicks", var11);
        }
    }

    private Chunk getChunk(World var1, NbtCompound var2) {
        int var3 = var2.getInt("xPos");
        int var4 = var2.getInt("zPos");
        Chunk var5 = new Chunk(var1, var3, var4);
        var5.heightmap = var2.getIntArray("HeightMap");
        var5.terrainPopulated = var2.getBoolean("TerrainPopulated");
        NbtList var6 = var2.getList("Sections");
        byte var7 = 16;
        ChunkSection[] var8 = new ChunkSection[var7];

        for (int var9 = 0; var9 < var6.size(); var9++) {
            NbtCompound var10 = (NbtCompound)var6.getItem(var9);
            byte var11 = var10.getByte("Y");
            ChunkSection var12 = new ChunkSection(var11 << 4);
            var12.setBlocks(var10.getByteArray("Blocks"));
            if (var10.contains("Add")) {
                var12.method_3928(new ChunkNibbleArray(var10.getByteArray("Add"), 4));
            }

            var12.setBlockData(new ChunkNibbleArray(var10.getByteArray("Data"), 4));
            var12.setSkyLight(new ChunkNibbleArray(var10.getByteArray("SkyLight"), 4));
            var12.setBlockLight(new ChunkNibbleArray(var10.getByteArray("BlockLight"), 4));
            var12.calculateCounts();
            var8[var11] = var12;
        }

        var5.setLevelChunkSections(var8);
        if (var2.contains("Biomes")) {
            var5.setBiomeArray(var2.getByteArray("Biomes"));
        }

        NbtList var14 = var2.getList("Entities");
        if (var14 != null) {
            for (int var15 = 0; var15 < var14.size(); var15++) {
                NbtCompound var17 = (NbtCompound)var14.getItem(var15);
                Entity var20 = EntityType.createInstanceFromNbt(var17, var1);
                var5.containsEntities = true;
                if (var20 != null) {
                    var5.addEntity(var20);
                }
            }
        }

        NbtList var16 = var2.getList("TileEntities");
        if (var16 != null) {
            for (int var18 = 0; var18 < var16.size(); var18++) {
                NbtCompound var21 = (NbtCompound)var16.getItem(var18);
                BlockEntity var13 = BlockEntity.createFromNbt(var21);
                if (var13 != null) {
                    var5.addBlockEntity(var13);
                }
            }
        }

        if (var2.contains("TileTicks")) {
            NbtList var19 = var2.getList("TileTicks");
            if (var19 != null) {
                for (int var22 = 0; var22 < var19.size(); var22++) {
                    NbtCompound var23 = (NbtCompound)var19.getItem(var22);
                    var1.method_3653(var23.getInt("x"), var23.getInt("y"), var23.getInt("z"), var23.getInt("i"), var23.getInt("t"));
                }
            }
        }

        return var5;
    }
}

