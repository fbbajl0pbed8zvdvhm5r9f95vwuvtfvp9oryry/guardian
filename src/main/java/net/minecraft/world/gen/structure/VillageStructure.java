package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.Feature;

public class VillageStructure extends StructureFeature<VillageConfiguration> {
    private final int minDistance = 8;

    @Override
    public String getName() {
        return "Village";
    }

    @Override
    protected int getLookupRange() {
        return 8;
    }

    @Override
    protected boolean canGenerateStructures(WorldAccess worldAccess) {
        return worldAccess.getData().allowStructures();
    }

    @Override
    protected boolean isFeatureChunk(ChunkGenerator<?> chunkGenerator, Random random, int i, int j) {
        int k = chunkGenerator.getSettings().getVillagesSpacing();
        int l = i < 0 ? i - k - 1 : i;
        int m = j < 0 ? j - k - 1 : j;
        int n = l / k;
        int o = m / k;
        ((WorldGenRandom)random).setLargeFeatureWithSalt(chunkGenerator.getSeed(), n, o, 10387312);
        n *= k;
        o *= k;
        n += random.nextInt(k - 8);
        o += random.nextInt(k - 8);
        if (i == n && j == o) {
            Biome biome = chunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), Biomes.DEFAULT);
            return chunkGenerator.canGenerateStructure(biome, Feature.VILLAGE);
        } else {
            return false;
        }
    }

    @Override
    protected StructureStart createStructure(WorldAccess worldAccess, ChunkGenerator<?> chunkGenerator, WorldGenRandom worldGenRandom, int i, int j) {
        Biome biome = chunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), Biomes.DEFAULT);
        return new VillageStructure.Start(worldAccess, chunkGenerator, worldGenRandom, i, j, biome);
    }

    public static class Start extends StructureStart {
        private boolean valid;

        public Start() {
        }

        public Start(WorldAccess worldAccess, ChunkGenerator<?> chunkGenerator, WorldGenRandom worldGenRandom, int i, int j, Biome biome) {
            super(i, j, biome, worldGenRandom, worldAccess.getSeed());
            VillageConfiguration villageConfiguration = (VillageConfiguration)chunkGenerator.getStructureConfiguration(biome, Feature.VILLAGE);
            List<VillagePieces.VillagePieceWeight> list = VillagePieces.getPieceWeights(worldGenRandom, villageConfiguration.size);
            VillagePieces.Start start = new VillagePieces.Start(0, worldGenRandom, (i << 4) + 2, (j << 4) + 2, list, villageConfiguration);
            this.pieces.add(start);
            start.addChildren(start, this.pieces, worldGenRandom);
            List<StructurePiece> list2 = start.roadPieces;
            List<StructurePiece> list3 = start.buildingPieces;

            while (!list2.isEmpty() || !list3.isEmpty()) {
                if (list2.isEmpty()) {
                    int k = worldGenRandom.nextInt(list3.size());
                    StructurePiece structurePiece = list3.remove(k);
                    structurePiece.addChildren(start, this.pieces, worldGenRandom);
                } else {
                    int l = worldGenRandom.nextInt(list2.size());
                    StructurePiece structurePiece2 = list2.remove(l);
                    structurePiece2.addChildren(start, this.pieces, worldGenRandom);
                }
            }

            this.findBounds(worldAccess);
            int m = 0;

            for (StructurePiece structurePiece3 : this.pieces) {
                if (!(structurePiece3 instanceof VillagePieces.RoadPiece)) {
                    m++;
                }
            }

            this.valid = m > 2;
        }

        @Override
        public boolean isValid() {
            return this.valid;
        }

        @Override
        public void writeValidityNbt(NbtCompound nbtCompound) {
            super.writeValidityNbt(nbtCompound);
            nbtCompound.putBoolean("Valid", this.valid);
        }

        @Override
        public void readValidityNbt(NbtCompound nbtCompound) {
            super.readValidityNbt(nbtCompound);
            this.valid = nbtCompound.getBoolean("Valid");
        }
    }
}

