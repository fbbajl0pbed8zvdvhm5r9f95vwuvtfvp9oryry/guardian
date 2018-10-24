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
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FlowerConfiguration;

public class MansionStructure extends StructureFeature<FlowerConfiguration> {
    public MansionStructure(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    @Override
    protected ChunkPos getPotentialFeatureChunkPos(ChunkGenerator<?> chunkGenerator, Random random, int i, int j, int k, int l) {
        int m = chunkGenerator.getSettings().getWoodlandMansionSpacing();
        int n = chunkGenerator.getSettings().getWoodlandMansionSeparation();
        int o = i + m * k;
        int p = j + m * l;
        int q = o < 0 ? o - m + 1 : o;
        int r = p < 0 ? p - m + 1 : p;
        int s = q / m;
        int t = r / m;
        ((WorldGenRandom)random).setLargeFeatureWithSalt(chunkGenerator.getSeed(), s, t, 10387319);
        s *= m;
        t *= m;
        s += (random.nextInt(m - n) + random.nextInt(m - n)) / 2;
        t += (random.nextInt(m - n) + random.nextInt(m - n)) / 2;
        return new ChunkPos(s, t);
    }

    @Override
    protected boolean isFeatureChunk(ChunkGenerator<?> chunkGenerator, Random random, int i, int j) {
        ChunkPos chunkPos = this.getPotentialFeatureChunkPos(chunkGenerator, random, i, j, 0, 0);
        if (i == chunkPos.x && j == chunkPos.z) {
            for (Biome biome : chunkGenerator.getBiomeSource().getBiomesWithin(i * 16 + 9, j * 16 + 9, 32)) {
                if (!chunkGenerator.canGenerateStructure(biome, Feature.MANSION)) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    protected boolean canGenerateStructures(WorldAccess worldAccess) {
        return worldAccess.getData().allowStructures();
    }

    @Override
    protected StructureStart createStructure(WorldAccess worldAccess, ChunkGenerator<?> chunkGenerator, WorldGenRandom worldGenRandom, int i, int j) {
        Biome biome = chunkGenerator.getBiomeSource().getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9), Biomes.DEFAULT);
        return new MansionStructure.Start(worldAccess, chunkGenerator, worldGenRandom, i, j, biome);
    }

    @Override
    protected String getName() {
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

        public Start(WorldAccess worldAccess, ChunkGenerator<?> chunkGenerator, WorldGenRandom worldGenRandom, int i, int j, Biome biome) {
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

            HeightMap heightMap = chunkGenerator.m_07821243(i, j, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
            int m = heightMap.m_36446424(7, 7);
            int n = heightMap.m_36446424(7, 7 + l);
            int o = heightMap.m_36446424(7 + k, 7);
            int p = heightMap.m_36446424(7 + k, 7 + l);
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

