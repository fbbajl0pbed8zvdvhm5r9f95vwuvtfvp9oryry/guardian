package net.minecraft.world.level.chunk.storage;

import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkBiomeContainer;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.OldDataLayer;

public class OldChunkStorage {
    private static final int DATALAYER_BITS = 7;
    private static final LevelHeightAccessor OLD_LEVEL_HEIGHT = new LevelHeightAccessor() {
        @Override
        public int getMinBuildHeight() {
            return 0;
        }

        @Override
        public int getHeight() {
            return 128;
        }
    };

    public static OldChunkStorage.OldLevelChunk load(CompoundTag chunkData) {
        int i = chunkData.getInt("xPos");
        int j = chunkData.getInt("zPos");
        OldChunkStorage.OldLevelChunk oldLevelChunk = new OldChunkStorage.OldLevelChunk(i, j);
        oldLevelChunk.blocks = chunkData.getByteArray("Blocks");
        oldLevelChunk.data = new OldDataLayer(chunkData.getByteArray("Data"), 7);
        oldLevelChunk.skyLight = new OldDataLayer(chunkData.getByteArray("SkyLight"), 7);
        oldLevelChunk.blockLight = new OldDataLayer(chunkData.getByteArray("BlockLight"), 7);
        oldLevelChunk.heightmap = chunkData.getByteArray("HeightMap");
        oldLevelChunk.terrainPopulated = chunkData.getBoolean("TerrainPopulated");
        oldLevelChunk.entities = chunkData.getList("Entities", 10);
        oldLevelChunk.blockEntities = chunkData.getList("TileEntities", 10);
        oldLevelChunk.blockTicks = chunkData.getList("TileTicks", 10);

        try {
            oldLevelChunk.lastUpdated = chunkData.getLong("LastUpdate");
        } catch (ClassCastException classCastException) {
            oldLevelChunk.lastUpdated = chunkData.getInt("LastUpdate");
        }

        return oldLevelChunk;
    }

    public static void convertToAnvilFormat(
        RegistryAccess.RegistryHolder registryHolder, OldChunkStorage.OldLevelChunk oldChunk, CompoundTag newChunkData, BiomeSource biomeSource
    ) {
        newChunkData.putInt("xPos", oldChunk.x);
        newChunkData.putInt("zPos", oldChunk.z);
        newChunkData.putLong("LastUpdate", oldChunk.lastUpdated);
        int[] is = new int[oldChunk.heightmap.length];

        for (int i = 0; i < oldChunk.heightmap.length; i++) {
            is[i] = oldChunk.heightmap[i];
        }

        newChunkData.putIntArray("HeightMap", is);
        newChunkData.putBoolean("TerrainPopulated", oldChunk.terrainPopulated);
        ListTag listTag = new ListTag();

        for (int j = 0; j < 8; j++) {
            boolean bl = true;

            for (int k = 0; k < 16 && bl; k++) {
                for (int l = 0; l < 16 && bl; l++) {
                    for (int m = 0; m < 16; m++) {
                        int n = k << 11 | m << 7 | l + (j << 4);
                        int o = oldChunk.blocks[n];
                        if (o != 0) {
                            bl = false;
                            break;
                        }
                    }
                }
            }

            if (!bl) {
                byte[] bs = new byte[4096];
                DataLayer dataLayer = new DataLayer();
                DataLayer dataLayer2 = new DataLayer();
                DataLayer dataLayer3 = new DataLayer();

                for (int p = 0; p < 16; p++) {
                    for (int q = 0; q < 16; q++) {
                        for (int r = 0; r < 16; r++) {
                            int s = p << 11 | r << 7 | q + (j << 4);
                            int t = oldChunk.blocks[s];
                            bs[q << 8 | r << 4 | p] = (byte)(t & 0xFF);
                            dataLayer.set(p, q, r, oldChunk.data.get(p, q + (j << 4), r));
                            dataLayer2.set(p, q, r, oldChunk.skyLight.get(p, q + (j << 4), r));
                            dataLayer3.set(p, q, r, oldChunk.blockLight.get(p, q + (j << 4), r));
                        }
                    }
                }

                CompoundTag compoundTag = new CompoundTag();
                compoundTag.putByte("Y", (byte)(j & 0xFF));
                compoundTag.putByteArray("Blocks", bs);
                compoundTag.putByteArray("Data", dataLayer.getData());
                compoundTag.putByteArray("SkyLight", dataLayer2.getData());
                compoundTag.putByteArray("BlockLight", dataLayer3.getData());
                listTag.add(compoundTag);
            }
        }

        newChunkData.put("Sections", listTag);
        newChunkData.putIntArray(
            "Biomes",
            new ChunkBiomeContainer(
                    registryHolder.registryOrThrow(Registry.BIOME_REGISTRY), OLD_LEVEL_HEIGHT, new ChunkPos(oldChunk.x, oldChunk.z), biomeSource
                )
                .writeBiomes()
        );
        newChunkData.put("Entities", oldChunk.entities);
        newChunkData.put("TileEntities", oldChunk.blockEntities);
        if (oldChunk.blockTicks != null) {
            newChunkData.put("TileTicks", oldChunk.blockTicks);
        }

        newChunkData.putBoolean("convertedFromAlphaFormat", true);
    }

    public static class OldLevelChunk {
        public long lastUpdated;
        public boolean terrainPopulated;
        public byte[] heightmap;
        public OldDataLayer blockLight;
        public OldDataLayer skyLight;
        public OldDataLayer data;
        public byte[] blocks;
        public ListTag entities;
        public ListTag blockEntities;
        public ListTag blockTicks;
        public final int x;
        public final int z;

        public OldLevelChunk(int x, int z) {
            this.x = x;
            this.z = z;
        }
    }
}

