package net.minecraft.world.chunk.storage;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.ChunkNibbleStorage;

public class RegionChunkConverter {
    public static RegionChunkConverter.RegionChunk loadChunk(NbtCompound nbtCompound) {
        int i = nbtCompound.getInt("xPos");
        int j = nbtCompound.getInt("zPos");
        RegionChunkConverter.RegionChunk regionChunk = new RegionChunkConverter.RegionChunk(i, j);
        regionChunk.blocks = nbtCompound.getByteArray("Blocks");
        regionChunk.data = new AlphaChunkDataArray(nbtCompound.getByteArray("Data"), 7);
        regionChunk.skyLight = new AlphaChunkDataArray(nbtCompound.getByteArray("SkyLight"), 7);
        regionChunk.blockLight = new AlphaChunkDataArray(nbtCompound.getByteArray("BlockLight"), 7);
        regionChunk.heightMap = nbtCompound.getByteArray("HeightMap");
        regionChunk.terrainPopulated = nbtCompound.getBoolean("TerrainPopulated");
        regionChunk.entities = nbtCompound.getList("Entities", 10);
        regionChunk.blockEntities = nbtCompound.getList("TileEntities", 10);
        regionChunk.scheduledTicks = nbtCompound.getList("TileTicks", 10);

        try {
            regionChunk.lastUpdate = nbtCompound.getLong("LastUpdate");
        } catch (ClassCastException classCastException) {
            regionChunk.lastUpdate = nbtCompound.getInt("LastUpdate");
        }

        return regionChunk;
    }

    public static void convertChunkToAnvil(RegionChunkConverter.RegionChunk regionChunk, NbtCompound nbtCompound, BiomeSource biomeSource) {
        nbtCompound.putInt("xPos", regionChunk.chunkX);
        nbtCompound.putInt("zPos", regionChunk.chunkZ);
        nbtCompound.putLong("LastUpdate", regionChunk.lastUpdate);
        int[] is = new int[regionChunk.heightMap.length];

        for (int i = 0; i < regionChunk.heightMap.length; i++) {
            is[i] = regionChunk.heightMap[i];
        }

        nbtCompound.putIntArray("HeightMap", is);
        nbtCompound.putBoolean("TerrainPopulated", regionChunk.terrainPopulated);
        NbtList nbtList = new NbtList();

        for (int j = 0; j < 8; j++) {
            boolean bl = true;

            for (int k = 0; k < 16 && bl; k++) {
                for (int l = 0; l < 16 && bl; l++) {
                    for (int m = 0; m < 16; m++) {
                        int n = k << 11 | m << 7 | l + (j << 4);
                        int o = regionChunk.blocks[n];
                        if (o != 0) {
                            bl = false;
                            break;
                        }
                    }
                }
            }

            if (!bl) {
                byte[] bs = new byte[4096];
                ChunkNibbleStorage chunkNibbleStorage = new ChunkNibbleStorage();
                ChunkNibbleStorage chunkNibbleStorage2 = new ChunkNibbleStorage();
                ChunkNibbleStorage chunkNibbleStorage3 = new ChunkNibbleStorage();

                for (int p = 0; p < 16; p++) {
                    for (int q = 0; q < 16; q++) {
                        for (int r = 0; r < 16; r++) {
                            int s = p << 11 | r << 7 | q + (j << 4);
                            int t = regionChunk.blocks[s];
                            bs[q << 8 | r << 4 | p] = (byte)(t & 0xFF);
                            chunkNibbleStorage.set(p, q, r, regionChunk.data.get(p, q + (j << 4), r));
                            chunkNibbleStorage2.set(p, q, r, regionChunk.skyLight.get(p, q + (j << 4), r));
                            chunkNibbleStorage3.set(p, q, r, regionChunk.blockLight.get(p, q + (j << 4), r));
                        }
                    }
                }

                NbtCompound nbtCompound2 = new NbtCompound();
                nbtCompound2.putByte("Y", (byte)(j & 0xFF));
                nbtCompound2.putByteArray("Blocks", bs);
                nbtCompound2.putByteArray("Data", chunkNibbleStorage.getData());
                nbtCompound2.putByteArray("SkyLight", chunkNibbleStorage2.getData());
                nbtCompound2.putByteArray("BlockLight", chunkNibbleStorage3.getData());
                nbtList.add(nbtCompound2);
            }
        }

        nbtCompound.put("Sections", nbtList);
        byte[] cs = new byte[256];
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int u = 0; u < 16; u++) {
            for (int v = 0; v < 16; v++) {
                mutable.set(regionChunk.chunkX << 4 | u, 0, regionChunk.chunkZ << 4 | v);
                cs[v << 4 | u] = (byte)(Registry.BIOME.getId(biomeSource.getBiome(mutable, Biomes.DEFAULT)) & 0xFF);
            }
        }

        nbtCompound.putByteArray("Biomes", cs);
        nbtCompound.put("Entities", regionChunk.entities);
        nbtCompound.put("TileEntities", regionChunk.blockEntities);
        if (regionChunk.scheduledTicks != null) {
            nbtCompound.put("TileTicks", regionChunk.scheduledTicks);
        }

        nbtCompound.putBoolean("convertedFromAlphaFormat", true);
    }

    public static class RegionChunk {
        public long lastUpdate;
        public boolean terrainPopulated;
        public byte[] heightMap;
        public AlphaChunkDataArray blockLight;
        public AlphaChunkDataArray skyLight;
        public AlphaChunkDataArray data;
        public byte[] blocks;
        public NbtList entities;
        public NbtList blockEntities;
        public NbtList scheduledTicks;
        public final int chunkX;
        public final int chunkZ;

        public RegionChunk(int i, int j) {
            this.chunkX = i;
            this.chunkZ = j;
        }
    }
}

