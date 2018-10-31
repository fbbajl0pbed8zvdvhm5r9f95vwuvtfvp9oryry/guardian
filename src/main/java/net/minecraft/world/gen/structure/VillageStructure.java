package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import java.util.List;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.Feature;

public class VillageStructure extends StructureFeature<VillageConfiguration> {
    private static final List<Biome.SpawnEntry> f_1865284 = Lists.newArrayList(new Biome.SpawnEntry(EntityType.f_1035284, 1, 1, 5));

    public VillageStructure(Function<Dynamic<?>, ? extends VillageConfiguration> function) {
        super(function);
    }

    @Override
    public String getName() {
        return "Village";
    }

    @Override
    public int getLookupRange() {
        return 8;
    }

    @Override
    public List<Biome.SpawnEntry> m_9055656() {
        return f_1865284;
    }

    @Override
    public boolean canGenerateStructures(WorldAccess worldAccess) {
        return worldAccess.getData().allowStructures();
    }

    @Override
    protected ChunkPos getPotentialFeatureChunkPos(ChunkGenerator<?> chunkGenerator, Random random, int i, int j, int k, int l) {
        int m = chunkGenerator.getSettings().getVillagesSpacing();
        int n = chunkGenerator.getSettings().getVillagesSeparation();
        int o = i + m * k;
        int p = j + m * l;
        int q = o < 0 ? o - m + 1 : o;
        int r = p < 0 ? p - m + 1 : p;
        int s = q / m;
        int t = r / m;
        ((WorldGenRandom)random).setLargeFeatureWithSalt(chunkGenerator.getSeed(), s, t, 10387312);
        s *= m;
        t *= m;
        s += random.nextInt(m - n);
        t += random.nextInt(m - n);
        return new ChunkPos(s, t);
    }

    @Override
    public boolean isFeatureChunk(ChunkGenerator<?> chunkGenerator, Random random, int i, int j) {
        ChunkPos chunkPos = this.getPotentialFeatureChunkPos(chunkGenerator, random, i, j, 0, 0);
        if (i == chunkPos.x && j == chunkPos.z) {
            Biome biome = chunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), Biomes.DEFAULT);
            return chunkGenerator.canGenerateStructure(biome, Feature.VILLAGE);
        } else {
            return false;
        }
    }

    @Override
    public StructureStart createStructure(WorldAccess worldAccess, ChunkGenerator<?> chunkGenerator, WorldGenRandom worldGenRandom, int i, int j) {
        Biome biome = chunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), Biomes.DEFAULT);
        return new VillageStructure.Start(worldAccess, chunkGenerator, worldGenRandom, i, j, biome);
    }

    public static class Start extends StructureStart {
        private boolean valid;

        public Start() {
        }

        public Start(WorldAccess worldAccess, ChunkGenerator<?> chunkGenerator, WorldGenRandom worldGenRandom, int i, int j, Biome biome) {
            super(i, j, biome, worldGenRandom, worldAccess.getSeed());
            VillageConfiguration villageConfiguration = chunkGenerator.getStructureConfiguration(biome, Feature.VILLAGE);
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

