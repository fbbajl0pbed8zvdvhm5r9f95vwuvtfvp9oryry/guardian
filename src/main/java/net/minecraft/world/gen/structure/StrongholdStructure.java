package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import java.util.List;
import java.util.Random;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FlowerConfiguration;

public class StrongholdStructure extends StructureFeature<FlowerConfiguration> {
    private boolean positionsFound;
    private ChunkPos[] positions;
    private final List<StructureStart> f_80271483 = Lists.newArrayList();
    private long currentSeed;

    public StrongholdStructure(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    @Override
    protected boolean isFeatureChunk(ChunkGenerator<?> chunkGenerator, Random random, int i, int j) {
        if (this.currentSeed != chunkGenerator.getSeed()) {
            this.reset();
        }

        if (!this.positionsFound) {
            this.generatePositions(chunkGenerator);
            this.positionsFound = true;
        }

        for (ChunkPos chunkPos : this.positions) {
            if (i == chunkPos.x && j == chunkPos.z) {
                return true;
            }
        }

        return false;
    }

    private void reset() {
        this.positionsFound = false;
        this.positions = null;
        this.f_80271483.clear();
    }

    @Override
    protected boolean canGenerateStructures(WorldAccess worldAccess) {
        return worldAccess.getData().allowStructures();
    }

    @Override
    protected StructureStart createStructure(WorldAccess worldAccess, ChunkGenerator<?> chunkGenerator, WorldGenRandom worldGenRandom, int i, int j) {
        Biome biome = chunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), Biomes.DEFAULT);
        int k = 0;
        StrongholdStructure.Start start = new StrongholdStructure.Start(worldAccess, worldGenRandom, i, j, biome, k++);

        while (start.getPieces().isEmpty() || ((StrongholdPieces.Start)start.getPieces().get(0)).endPortalRoom == null) {
            start = new StrongholdStructure.Start(worldAccess, worldGenRandom, i, j, biome, k++);
        }

        this.f_80271483.add(start);
        return start;
    }

    @Override
    protected String getName() {
        return "Stronghold";
    }

    @Override
    public int getLookupRange() {
        return 8;
    }

    @Nullable
    @Override
    public BlockPos findNearestPosition(World world, ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator, BlockPos blockPos, int i, boolean bl) {
        if (!chunkGenerator.getBiomeSource().canGenerateStructure(this)) {
            return null;
        }

        if (this.currentSeed != world.getSeed()) {
            this.reset();
        }

        if (!this.positionsFound) {
            this.generatePositions(chunkGenerator);
            this.positionsFound = true;
        }

        BlockPos blockPos2 = null;
        BlockPos.Mutable mutable = new BlockPos.Mutable(0, 0, 0);
        double d = Double.MAX_VALUE;

        for (ChunkPos chunkPos : this.positions) {
            mutable.set((chunkPos.x << 4) + 8, 32, (chunkPos.z << 4) + 8);
            double e = mutable.squaredDistanceTo(blockPos);
            if (blockPos2 == null) {
                blockPos2 = new BlockPos(mutable);
                d = e;
            } else if (e < d) {
                blockPos2 = new BlockPos(mutable);
                d = e;
            }
        }

        return blockPos2;
    }

    private void generatePositions(ChunkGenerator<?> chunkGenerator) {
        this.currentSeed = chunkGenerator.getSeed();
        List<Biome> list = Lists.newArrayList();

        for (Biome biome : Registry.BIOME) {
            if (biome != null && chunkGenerator.canGenerateStructure(biome, Feature.STRONGHOLD)) {
                list.add(biome);
            }
        }

        int i = chunkGenerator.getSettings().getStrongholdsDistance();
        int j = chunkGenerator.getSettings().getStrongholdsCount();
        int k = chunkGenerator.getSettings().getStrongholdsSpread();
        this.positions = new ChunkPos[j];
        int l = 0;

        for (StructureStart structureStart : this.f_80271483) {
            if (l < this.positions.length) {
                this.positions[l++] = new ChunkPos(structureStart.getChunkX(), structureStart.getChunkZ());
            }
        }

        Random random = new Random();
        random.setSeed(chunkGenerator.getSeed());
        double d = random.nextDouble() * Math.PI * 2.0;
        int m = l;
        if (m < this.positions.length) {
            int n = 0;
            int o = 0;

            for (int p = 0; p < this.positions.length; p++) {
                double e = 4 * i + i * o * 6 + (random.nextDouble() - 0.5) * (i * 2.5);
                int q = (int)Math.round(Math.cos(d) * e);
                int r = (int)Math.round(Math.sin(d) * e);
                BlockPos blockPos = chunkGenerator.getBiomeSource().findBiome((q << 4) + 8, (r << 4) + 8, 112, list, random);
                if (blockPos != null) {
                    q = blockPos.getX() >> 4;
                    r = blockPos.getZ() >> 4;
                }

                if (p >= m) {
                    this.positions[p] = new ChunkPos(q, r);
                }

                d += (Math.PI * 2) / k;
                if (++n == k) {
                    o++;
                    n = 0;
                    k += 2 * k / (o + 1);
                    k = Math.min(k, this.positions.length - p);
                    d += random.nextDouble() * Math.PI * 2.0;
                }
            }
        }
    }

    public static class Start extends StructureStart {
        public Start() {
        }

        public Start(WorldAccess worldAccess, WorldGenRandom worldGenRandom, int i, int j, Biome biome, int k) {
            super(i, j, biome, worldGenRandom, worldAccess.getSeed() + k);
            StrongholdPieces.resetWeights();
            StrongholdPieces.Start start = new StrongholdPieces.Start(0, worldGenRandom, (i << 4) + 2, (j << 4) + 2);
            this.pieces.add(start);
            start.addChildren(start, this.pieces, worldGenRandom);
            List<StructurePiece> list = start.children;

            while (!list.isEmpty()) {
                int l = worldGenRandom.nextInt(list.size());
                StructurePiece structurePiece = list.remove(l);
                structurePiece.addChildren(start, this.pieces, worldGenRandom);
            }

            this.findBounds(worldAccess);
            this.moveBelowSeaLevel(worldAccess, worldGenRandom, 10);
        }
    }
}

