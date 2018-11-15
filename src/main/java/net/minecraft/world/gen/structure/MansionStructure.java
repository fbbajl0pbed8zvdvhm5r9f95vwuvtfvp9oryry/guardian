package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import java.util.List;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FlowerConfiguration;

public class MansionStructure extends StructureFeature<FlowerConfiguration> {
    public MansionStructure(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    @Override
    protected ChunkPos getPotentialFeatureChunkPos(AbstractChunkGenerator<?> abstractChunkGenerator, Random random, int i, int j, int k, int l) {
        int m = abstractChunkGenerator.m_85794930().m_04779783();
        int n = abstractChunkGenerator.m_85794930().m_23102647();
        int o = i + m * k;
        int p = j + m * l;
        int q = o < 0 ? o - m + 1 : o;
        int r = p < 0 ? p - m + 1 : p;
        int s = q / m;
        int t = r / m;
        ((WorldGenRandom)random).setLargeFeatureWithSalt(abstractChunkGenerator.getSeed(), s, t, 10387319);
        s *= m;
        t *= m;
        s += (random.nextInt(m - n) + random.nextInt(m - n)) / 2;
        t += (random.nextInt(m - n) + random.nextInt(m - n)) / 2;
        return new ChunkPos(s, t);
    }

    @Override
    public boolean isFeatureChunk(AbstractChunkGenerator<?> abstractChunkGenerator, Random random, int i, int j) {
        ChunkPos chunkPos = this.getPotentialFeatureChunkPos(abstractChunkGenerator, random, i, j, 0, 0);
        if (i == chunkPos.x && j == chunkPos.z) {
            for (Biome biome : abstractChunkGenerator.getBiomeSource().getBiomesWithin(i * 16 + 9, j * 16 + 9, 32)) {
                if (!abstractChunkGenerator.m_00739587(biome, Feature.MANSION)) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean canGenerateStructures(WorldAccess worldAccess) {
        return worldAccess.getData().allowStructures();
    }

    @Override
    public StructureStart createStructure(
        WorldAccess worldAccess, AbstractChunkGenerator<?> abstractChunkGenerator, WorldGenRandom worldGenRandom, int i, int j
    ) {
        Biome biome = abstractChunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), Biomes.DEFAULT);
        return new MansionStructure.Start(worldAccess, abstractChunkGenerator, worldGenRandom, i, j, biome);
    }

    @Override
    public String getName() {
        return "Mansion";
    }

    @Override
    public int getLookupRange() {
        return 8;
    }

    public static class Start extends StructureStart {
        private boolean valid;

        public Start() {
        }

        public Start(WorldAccess worldAccess, AbstractChunkGenerator<?> abstractChunkGenerator, WorldGenRandom worldGenRandom, int i, int j, Biome biome) {
            super(i, j, biome, worldGenRandom, worldAccess.getSeed());
            BlockRotation blockRotation = BlockRotation.values()[worldGenRandom.nextInt(BlockRotation.values().length)];
            int k = 5;
            int l = 5;
            if (blockRotation == BlockRotation.CLOCKWISE_90) {
                k = -5;
            } else if (blockRotation == BlockRotation.CLOCKWISE_180) {
                k = -5;
                l = -5;
            } else if (blockRotation == BlockRotation.COUNTERCLOCKWISE_90) {
                l = -5;
            }

            int m = abstractChunkGenerator.m_07203520(i + 7, j + 7, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
            int n = abstractChunkGenerator.m_07203520(i + 7, j + 7 + l, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
            int o = abstractChunkGenerator.m_07203520(i + 7 + k, j + 7, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
            int p = abstractChunkGenerator.m_07203520(i + 7 + k, j + 7 + l, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
            int q = Math.min(Math.min(m, n), Math.min(o, p));
            if (q < 60) {
                this.valid = false;
            } else {
                BlockPos blockPos = new BlockPos(i * 16 + 8, q + 1, j * 16 + 8);
                List<MansionPieces.MansionPiece> list = Lists.newLinkedList();
                MansionPieces.generateMansion(worldAccess.getStorage().getStructureManager(), blockPos, blockRotation, list, worldGenRandom);
                this.pieces.addAll(list);
                this.findBounds(worldAccess);
                this.valid = true;
            }
        }

        @Override
        public void postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
            super.postProcess(worldAccess, random, structureBox, chunkPos);
            int i = this.bounds.minY;

            for (int j = structureBox.minX; j <= structureBox.maxX; j++) {
                for (int k = structureBox.minZ; k <= structureBox.maxZ; k++) {
                    BlockPos blockPos = new BlockPos(j, i, k);
                    if (!worldAccess.isAir(blockPos) && this.bounds.contains(blockPos)) {
                        boolean bl = false;

                        for (StructurePiece structurePiece : this.pieces) {
                            if (structurePiece.getBounds().contains(blockPos)) {
                                bl = true;
                                break;
                            }
                        }

                        if (bl) {
                            for (int l = i - 1; l > 1; l--) {
                                BlockPos blockPos2 = new BlockPos(j, l, k);
                                if (!worldAccess.isAir(blockPos2) && !worldAccess.getBlockState(blockPos2).getMaterial().isLiquid()) {
                                    break;
                                }

                                worldAccess.setBlockState(blockPos2, Blocks.COBBLESTONE.defaultState(), 2);
                            }
                        }
                    }
                }
            }
        }

        @Override
        public boolean isValid() {
            return this.valid;
        }
    }
}

