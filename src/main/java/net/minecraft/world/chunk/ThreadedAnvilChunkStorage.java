package net.minecraft.world.chunk;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.FileIoCallback;
import net.minecraft.util.FileIoThread;
import net.minecraft.util.ScheduledTick;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ThreadedAnvilChunkStorage implements ChunkStorage, FileIoCallback {
    private static final Logger LOGGER = LogManager.getLogger();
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

            var4 = NbtIo.method_7362(var10);
        }

        return this.validateChunk(var1, var2, var3, var4);
    }

    protected Chunk validateChunk(World var1, int var2, int var3, NbtCompound var4) {
        if (!var4.contains("Level", 10)) {
            LOGGER.error("Chunk file at " + var2 + "," + var3 + " is missing level data, skipping");
            return null;
        }

        if (!var4.getCompound("Level").contains("Sections", 9)) {
            LOGGER.error("Chunk file at " + var2 + "," + var3 + " is missing block data, skipping");
            return null;
        }

        Chunk var5 = this.getChunk(var1, var4.getCompound("Level"));
        if (!var5.isChunkEqual(var2, var3)) {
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
            var3.put("Level", var4);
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
        NbtIo.write(var1.field_4784, var2);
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
        while (this.saveNextChunk()) {
        }
    }

    private void putChunk(Chunk var1, World var2, NbtCompound var3) {
        var3.putByte("V", (byte)1);
        var3.putInt("xPos", var1.chunkX);
        var3.putInt("zPos", var1.chunkZ);
        var3.putLong("LastUpdate", var2.getLastUpdateTime());
        var3.putIntArray("HeightMap", var1.heightmap);
        var3.putBoolean("TerrainPopulated", var1.terrainPopulated);
        var3.putBoolean("LightPopulated", var1.lightPopulated);
        var3.putLong("InhabitedTime", var1.inhabitedTime);
        ChunkSection[] var4 = var1.getBlockStorage();
        NbtList var5 = new NbtList();
        boolean var6 = !var2.dimension.hasNoSkylight;

        for (ChunkSection var10 : var4) {
            if (var10 != null) {
                NbtCompound var11 = new NbtCompound();
                var11.putByte("Y", (byte)(var10.getYOffset() >> 4 & 0xFF));
                var11.putByteArray("Blocks", var10.getBlocks());
                if (var10.method_3944() != null) {
                    var11.putByteArray("Add", var10.method_3944().bytes);
                }

                var11.putByteArray("Data", var10.getBlockData().bytes);
                var11.putByteArray("BlockLight", var10.getBlockLight().bytes);
                if (var6) {
                    var11.putByteArray("SkyLight", var10.getSkyLight().bytes);
                } else {
                    var11.putByteArray("SkyLight", new byte[var10.getBlockLight().bytes.length]);
                }

                var5.add(var11);
            }
        }

        var3.put("Sections", var5);
        var3.putByteArray("Biomes", var1.getBiomeArray());
        var1.containsEntities = false;
        NbtList var16 = new NbtList();

        for (int var17 = 0; var17 < var1.entities.length; var17++) {
            for (Entity var22 : var1.entities[var17]) {
                NbtCompound var25 = new NbtCompound();
                if (var22.saveToNbt(var25)) {
                    var1.containsEntities = true;
                    var16.add(var25);
                }
            }
        }

        var3.put("Entities", var16);
        NbtList var18 = new NbtList();

        for (BlockEntity var23 : var1.blockEntities.values()) {
            NbtCompound var26 = new NbtCompound();
            var23.toNbt(var26);
            var18.add(var26);
        }

        var3.put("TileEntities", var18);
        List var21 = var2.getScheduledTicks(var1, false);
        if (var21 != null) {
            long var24 = var2.getLastUpdateTime();
            NbtList var12 = new NbtList();

            for (ScheduledTick var14 : var21) {
                NbtCompound var15 = new NbtCompound();
                var15.putInt("i", Block.getIdByBlock(var14.getBlock()));
                var15.putInt("x", var14.x);
                var15.putInt("y", var14.y);
                var15.putInt("z", var14.z);
                var15.putInt("t", (int)(var14.time - var24));
                var15.putInt("p", var14.priority);
                var12.add(var15);
            }

            var3.put("TileTicks", var12);
        }
    }

    private Chunk getChunk(World var1, NbtCompound var2) {
        int var3 = var2.getInt("xPos");
        int var4 = var2.getInt("zPos");
        Chunk var5 = new Chunk(var1, var3, var4);
        var5.heightmap = var2.getIntArray("HeightMap");
        var5.terrainPopulated = var2.getBoolean("TerrainPopulated");
        var5.lightPopulated = var2.getBoolean("LightPopulated");
        var5.inhabitedTime = var2.getLong("InhabitedTime");
        NbtList var6 = var2.getList("Sections", 10);
        byte var7 = 16;
        ChunkSection[] var8 = new ChunkSection[var7];
        boolean var9 = !var1.dimension.hasNoSkylight;

        for (int var10 = 0; var10 < var6.size(); var10++) {
            NbtCompound var11 = var6.getCompound(var10);
            byte var12 = var11.getByte("Y");
            ChunkSection var13 = new ChunkSection(var12 << 4, var9);
            var13.setBlocks(var11.getByteArray("Blocks"));
            if (var11.contains("Add", 7)) {
                var13.method_3928(new ChunkNibbleArray(var11.getByteArray("Add"), 4));
            }

            var13.setBlockData(new ChunkNibbleArray(var11.getByteArray("Data"), 4));
            var13.setBlockLight(new ChunkNibbleArray(var11.getByteArray("BlockLight"), 4));
            if (var9) {
                var13.setSkyLight(new ChunkNibbleArray(var11.getByteArray("SkyLight"), 4));
            }

            var13.calculateCounts();
            var8[var12] = var13;
        }

        var5.setLevelChunkSections(var8);
        if (var2.contains("Biomes", 7)) {
            var5.setBiomeArray(var2.getByteArray("Biomes"));
        }

        NbtList var17 = var2.getList("Entities", 10);
        if (var17 != null) {
            for (int var18 = 0; var18 < var17.size(); var18++) {
                NbtCompound var20 = var17.getCompound(var18);
                Entity var23 = EntityType.createInstanceFromNbt(var20, var1);
                var5.containsEntities = true;
                if (var23 != null) {
                    var5.addEntity(var23);
                    Entity var14 = var23;

                    for (NbtCompound var15 = var20; var15.contains("Riding", 10); var15 = var15.getCompound("Riding")) {
                        Entity var16 = EntityType.createInstanceFromNbt(var15.getCompound("Riding"), var1);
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
                BlockEntity var26 = BlockEntity.createFromNbt(var24);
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
                    var1.method_3653(
                        var27.getInt("x"), var27.getInt("y"), var27.getInt("z"), Block.getById(var27.getInt("i")), var27.getInt("t"), var27.getInt("p")
                    );
                }
            }
        }

        return var5;
    }
}

