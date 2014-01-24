package net.minecraft.world.chunk.storage;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.ChunkNibbleStorage;

public class RegionChunkConverter {
    public static RegionChunkConverter__RegionChunk loadChunk(NbtCompound var0) {
        int var1 = var0.getInt("xPos");
        int var2 = var0.getInt("zPos");
        RegionChunkConverter__RegionChunk var3 = new RegionChunkConverter__RegionChunk(var1, var2);
        var3.blocks = var0.getByteArray("Blocks");
        var3.data = new AlphaChunkDataArray(var0.getByteArray("Data"), 7);
        var3.skyLight = new AlphaChunkDataArray(var0.getByteArray("SkyLight"), 7);
        var3.blockLight = new AlphaChunkDataArray(var0.getByteArray("BlockLight"), 7);
        var3.heightMap = var0.getByteArray("HeightMap");
        var3.terrainPopulated = var0.getBoolean("TerrainPopulated");
        var3.entities = var0.getList("Entities", 10);
        var3.blockEntities = var0.getList("TileEntities", 10);
        var3.scheduledTicks = var0.getList("TileTicks", 10);

        try {
            var3.lastUpdate = var0.getLong("LastUpdate");
        } catch (ClassCastException var5) {
            var3.lastUpdate = var0.getInt("LastUpdate");
        }

        return var3;
    }

    public static void convertChunkToAnvil(RegionChunkConverter__RegionChunk var0, NbtCompound var1, BiomeSource var2) {
        var1.putInt("xPos", var0.chunkX);
        var1.putInt("zPos", var0.chunkZ);
        var1.putLong("LastUpdate", var0.lastUpdate);
        int[] var3 = new int[var0.heightMap.length];

        for (int var4 = 0; var4 < var0.heightMap.length; var4++) {
            var3[var4] = var0.heightMap[var4];
        }

        var1.putIntArray("HeightMap", var3);
        var1.putBoolean("TerrainPopulated", var0.terrainPopulated);
        NbtList var16 = new NbtList();

        for (int var5 = 0; var5 < 8; var5++) {
            boolean var6 = true;

            for (int var7 = 0; var7 < 16 && var6; var7++) {
                for (int var8 = 0; var8 < 16 && var6; var8++) {
                    for (int var9 = 0; var9 < 16; var9++) {
                        int var10 = var7 << 11 | var9 << 7 | var8 + (var5 << 4);
                        byte var11 = var0.blocks[var10];
                        if (var11 != 0) {
                            var6 = false;
                            break;
                        }
                    }
                }
            }

            if (!var6) {
                byte[] var19 = new byte[4096];
                ChunkNibbleStorage var21 = new ChunkNibbleStorage(var19.length, 4);
                ChunkNibbleStorage var22 = new ChunkNibbleStorage(var19.length, 4);
                ChunkNibbleStorage var23 = new ChunkNibbleStorage(var19.length, 4);

                for (int var24 = 0; var24 < 16; var24++) {
                    for (int var12 = 0; var12 < 16; var12++) {
                        for (int var13 = 0; var13 < 16; var13++) {
                            int var14 = var24 << 11 | var13 << 7 | var12 + (var5 << 4);
                            byte var15 = var0.blocks[var14];
                            var19[var12 << 8 | var13 << 4 | var24] = (byte)(var15 & 0xFF);
                            var21.set(var24, var12, var13, var0.data.get(var24, var12 + (var5 << 4), var13));
                            var22.set(var24, var12, var13, var0.skyLight.get(var24, var12 + (var5 << 4), var13));
                            var23.set(var24, var12, var13, var0.blockLight.get(var24, var12 + (var5 << 4), var13));
                        }
                    }
                }

                NbtCompound var25 = new NbtCompound();
                var25.putByte("Y", (byte)(var5 & 0xFF));
                var25.putByteArray("Blocks", var19);
                var25.putByteArray("Data", var21.getData());
                var25.putByteArray("SkyLight", var22.getData());
                var25.putByteArray("BlockLight", var23.getData());
                var16.addElement(var25);
            }
        }

        var1.put("Sections", var16);
        byte[] var17 = new byte[256];

        for (int var18 = 0; var18 < 16; var18++) {
            for (int var20 = 0; var20 < 16; var20++) {
                var17[var20 << 4 | var18] = (byte)(var2.getBiome(new BlockPos(var0.chunkX << 4 | var18, 0, var0.chunkZ << 4 | var20), Biome.DEFAULT).id & 0xFF);
            }
        }

        var1.putByteArray("Biomes", var17);
        var1.put("Entities", var0.entities);
        var1.put("TileEntities", var0.blockEntities);
        if (var0.scheduledTicks != null) {
            var1.put("TileTicks", var0.scheduledTicks);
        }
    }
}

