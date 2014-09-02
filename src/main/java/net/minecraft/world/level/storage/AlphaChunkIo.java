package net.minecraft.world.level.storage;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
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
                ChunkNibbleArray var22 = new ChunkNibbleArray();
                ChunkNibbleArray var23 = new ChunkNibbleArray();

                for (int var24 = 0; var24 < 16; var24++) {
                    for (int var12 = 0; var12 < 16; var12++) {
                        for (int var13 = 0; var13 < 16; var13++) {
                            int var14 = var24 << 11 | var13 << 7 | var12 + (var5 << 4);
                            byte var15 = var0.field_4761[var14];
                            var19[var12 << 8 | var13 << 4 | var24] = (byte)(var15 & 0xFF);
                            var21.set(var24, var12, var13, var0.field_4760.get(var24, var12 + (var5 << 4), var13));
                            var22.set(var24, var12, var13, var0.field_4759.get(var24, var12 + (var5 << 4), var13));
                            var23.set(var24, var12, var13, var0.field_4758.get(var24, var12 + (var5 << 4), var13));
                        }
                    }
                }

                NbtCompound var25 = new NbtCompound();
                var25.putByte("Y", (byte)(var5 & 0xFF));
                var25.putByteArray("Blocks", var19);
                var25.putByteArray("Data", var21.getValue());
                var25.putByteArray("SkyLight", var22.getValue());
                var25.putByteArray("BlockLight", var23.getValue());
                var16.add(var25);
            }
        }

        var1.put("Sections", var16);
        byte[] var17 = new byte[256];

        for (int var18 = 0; var18 < 16; var18++) {
            for (int var20 = 0; var20 < 16; var20++) {
                var17[var20 << 4 | var18] = (byte)(
                    var2.getBiomeAt(new BlockPos(var0.field_4765 << 4 | var18, 0, var0.field_4766 << 4 | var20), Biome.DEFAULT).id & 0xFF
                );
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

