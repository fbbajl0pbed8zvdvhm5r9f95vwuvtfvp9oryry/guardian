package net.minecraft.world.level.storage;

import net.minecraft.class_2553;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.world.LayeredBiomeSource;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkNibbleArray;
import net.minecraft.world.level.class_1201;

public class AlphaChunkIo {
    public static class_1201 method_3955(NbtCompound var0) {
        int var1 = var0.getInt("xPos");
        int var2 = var0.getInt("zPos");
        class_1201 var3 = new class_1201(var1, var2);
        var3.field_4761 = var0.getByteArray("Blocks");
        var3.field_4760 = new AlphaChunkDataArray(var0.getByteArray("Data"), 7);
        var3.field_4759 = new AlphaChunkDataArray(var0.getByteArray("SkyLight"), 7);
        var3.field_4758 = new AlphaChunkDataArray(var0.getByteArray("BlockLight"), 7);
        var3.field_4757 = var0.getByteArray("HeightMap");
        var3.field_4756 = var0.getBoolean("TerrainPopulated");
        var3.field_4762 = var0.getList("Entities", 10);
        var3.field_4763 = var0.getList("TileEntities", 10);
        var3.field_4764 = var0.getList("TileTicks", 10);

        try {
            var3.field_4755 = var0.getLong("LastUpdate");
        } catch (ClassCastException var5) {
            var3.field_4755 = var0.getInt("LastUpdate");
        }

        return var3;
    }

    public static void method_3956(class_1201 var0, NbtCompound var1, LayeredBiomeSource var2) {
        var1.putInt("xPos", var0.field_4765);
        var1.putInt("zPos", var0.field_4766);
        var1.putLong("LastUpdate", var0.field_4755);
        int[] var3 = new int[var0.field_4757.length];

        for (int var4 = 0; var4 < var0.field_4757.length; var4++) {
            var3[var4] = var0.field_4757[var4];
        }

        var1.putIntArray("HeightMap", var3);
        var1.putBoolean("TerrainPopulated", var0.field_4756);
        NbtList var16 = new NbtList();

        for (int var5 = 0; var5 < 8; var5++) {
            boolean var6 = true;

            for (int var7 = 0; var7 < 16 && var6; var7++) {
                for (int var8 = 0; var8 < 16 && var6; var8++) {
                    for (int var9 = 0; var9 < 16; var9++) {
                        int var10 = var7 << 11 | var9 << 7 | var8 + (var5 << 4);
                        byte var11 = var0.field_4761[var10];
                        if (var11 != 0) {
                            var6 = false;
                            break;
                        }
                    }
                }
            }

            if (!var6) {
                byte[] var19 = new byte[4096];
                ChunkNibbleArray var21 = new ChunkNibbleArray();
                ChunkNibbleArray var23 = new ChunkNibbleArray();
                ChunkNibbleArray var24 = new ChunkNibbleArray();

                for (int var25 = 0; var25 < 16; var25++) {
                    for (int var12 = 0; var12 < 16; var12++) {
                        for (int var13 = 0; var13 < 16; var13++) {
                            int var14 = var25 << 11 | var13 << 7 | var12 + (var5 << 4);
                            byte var15 = var0.field_4761[var14];
                            var19[var12 << 8 | var13 << 4 | var25] = (byte)(var15 & 0xFF);
                            var21.set(var25, var12, var13, var0.field_4760.get(var25, var12 + (var5 << 4), var13));
                            var23.set(var25, var12, var13, var0.field_4759.get(var25, var12 + (var5 << 4), var13));
                            var24.set(var25, var12, var13, var0.field_4758.get(var25, var12 + (var5 << 4), var13));
                        }
                    }
                }

                NbtCompound var26 = new NbtCompound();
                var26.putByte("Y", (byte)(var5 & 0xFF));
                var26.putByteArray("Blocks", var19);
                var26.putByteArray("Data", var21.getValue());
                var26.putByteArray("SkyLight", var23.getValue());
                var26.putByteArray("BlockLight", var24.getValue());
                var16.add(var26);
            }
        }

        var1.put("Sections", var16);
        byte[] var17 = new byte[256];
        class_2553 var18 = new class_2553();

        for (int var20 = 0; var20 < 16; var20++) {
            for (int var22 = 0; var22 < 16; var22++) {
                var18.method_10512(var0.field_4765 << 4 | var20, 0, var0.field_4766 << 4 | var22);
                var17[var22 << 4 | var20] = (byte)(var2.getBiomeAt(var18, Biome.DEFAULT).id & 0xFF);
            }
        }

        var1.putByteArray("Biomes", var17);
        var1.put("Entities", var0.field_4762);
        var1.put("TileEntities", var0.field_4763);
        if (var0.field_4764 != null) {
            var1.put("TileTicks", var0.field_4764);
        }
    }
}

