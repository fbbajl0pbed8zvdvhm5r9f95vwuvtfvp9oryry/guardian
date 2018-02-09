package net.minecraft.world.gen.surface;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.gen.noise.PerlinSimplexNoise;

public class WoodedBadlandsSurfaceBuilder extends BadlandsSurfaceBuilder {
    private static final BlockState WHITE_TERRACOTTA = Blocks.WHITE_TERRACOTTA.defaultState();
    private static final BlockState ORANGE_TERRACOTTA = Blocks.ORANGE_TERRACOTTA.defaultState();
    private static final BlockState HARDENED_CLAY = Blocks.HARDENED_CLAY.defaultState();
    private static final BlockState f_84228440 = Blocks.YELLOW_TERRACOTTA.defaultState();
    private static final BlockState f_02015709 = Blocks.BROWN_TERRACOTTA.defaultState();
    private static final BlockState f_94435591 = Blocks.RED_TERRACOTTA.defaultState();
    private static final BlockState f_75085489 = Blocks.LIGHT_GRAY_TERRACOTTA.defaultState();

    @Override
    public void build(Random random, ChunkAccess chunkAccess, Biome biome, int i, int j, int k, double d, int l, long m) {
        if (this.clayBands == null || this.seed != m) {
            this.generateBands(m);
        }

        if (this.pillarNoise == null || this.pillarRoofNoise == null || this.seed != m) {
            Random random2 = new Random(m);
            this.pillarNoise = new PerlinSimplexNoise(random2, 4);
            this.pillarRoofNoise = new PerlinSimplexNoise(random2, 1);
        }

        this.seed = m;
        int n = i & 15;
        int o = j & 15;
        BlockState blockState = WHITE_TERRACOTTA;
        BlockState blockState2 = biome.getSubsurfaceBlock();
        int p = (int)(d / 3.0 + 3.0 + random.nextDouble() * 0.25);
        boolean bl = Math.cos(d / 3.0 * Math.PI) > 0.0;
        int q = -1;
        boolean bl2 = false;
        int r = 0;
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int s = 5; s >= 0; s--) {
            if (s <= random.nextInt(5)) {
                chunkAccess.setBlockState(mutable.set(n, s, o), Blocks.BEDROCK.defaultState());
            }
        }

        for (int t = k; t >= 0; t--) {
            if (r < 15) {
                mutable.set(n, t, o);
                BlockState blockState3 = chunkAccess.getBlockState(mutable);
                if (blockState3.getMaterial() == Material.AIR) {
                    q = -1;
                } else if (blockState3.getBlock() == Blocks.STONE) {
                    if (q == -1) {
                        bl2 = false;
                        if (p <= 0) {
                            blockState = Blocks.AIR.defaultState();
                            blockState2 = Blocks.STONE.defaultState();
                        } else if (t >= l - 4 && t <= l + 1) {
                            blockState = WHITE_TERRACOTTA;
                            blockState2 = biome.getSubsurfaceBlock();
                        }

                        if (t < l && (blockState == null || blockState.getMaterial() == Material.AIR)) {
                            blockState = Blocks.WATER.defaultState();
                        }

                        q = p + Math.max(0, t - l);
                        if (t < l - 1) {
                            chunkAccess.setBlockState(mutable, blockState2);
                            if (blockState2.getBlock() == WHITE_TERRACOTTA) {
                                chunkAccess.setBlockState(mutable, ORANGE_TERRACOTTA);
                            }
                        } else if (t > 86 + p * 2) {
                            if (bl) {
                                chunkAccess.setBlockState(mutable, Blocks.COARSE_DIRT.defaultState());
                            } else {
                                chunkAccess.setBlockState(mutable, Blocks.GRASS_BLOCK.defaultState());
                            }
                        } else if (t <= l + 3 + p) {
                            chunkAccess.setBlockState(mutable, biome.getSurfaceBlock());
                            bl2 = true;
                        } else {
                            BlockState blockState4;
                            if (t < 64 || t > 127) {
                                blockState4 = ORANGE_TERRACOTTA;
                            } else if (bl) {
                                blockState4 = HARDENED_CLAY;
                            } else {
                                blockState4 = this.getBand(i, t, j);
                            }

                            chunkAccess.setBlockState(mutable, blockState4);
                        }
                    } else if (q > 0) {
                        q--;
                        if (bl2) {
                            chunkAccess.setBlockState(mutable, ORANGE_TERRACOTTA);
                        } else {
                            chunkAccess.setBlockState(mutable, this.getBand(i, t, j));
                        }
                    }

                    r++;
                }
            }
        }
    }
}

