package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.gen.noise.PerlinSimplexNoise;
import net.minecraft.world.gen.surface.BadlandsSurfaceBuilder;
import net.minecraft.world.gen.surface.SurfaceBuilderConfiguration;

public class ErodedBadlandsSurfaceBuilder extends BadlandsSurfaceBuilder {
    private static final BlockState WHITE_TERRACOTTA = Blocks.WHITE_TERRACOTTA.defaultState();
    private static final BlockState ORANGE_TERRACOTTA = Blocks.ORANGE_TERRACOTTA.defaultState();
    private static final BlockState HARDENED_CLAY = Blocks.HARDENED_CLAY.defaultState();

    @Override
    public void build(
        Random random,
        ChunkAccess chunkAccess,
        Biome biome,
        int i,
        int j,
        int k,
        double d,
        int l,
        long m,
        SurfaceBuilderConfiguration surfaceBuilderConfiguration
    ) {
        if (this.clayBands == null || this.seed != m) {
            this.generateBands(m);
        }

        if (this.pillarNoise == null || this.pillarRoofNoise == null || this.seed != m) {
            Random random2 = new Random(m);
            this.pillarNoise = new PerlinSimplexNoise(random2, 4);
            this.pillarRoofNoise = new PerlinSimplexNoise(random2, 1);
        }

        this.seed = m;
        double e = 0.0;
        double f = Math.min(Math.abs(d), this.pillarNoise.getValue(i * 0.25, j * 0.25));
        if (f > 0.0) {
            double g = 0.001953125;
            double h = Math.abs(this.pillarRoofNoise.getValue(i * 0.001953125, j * 0.001953125));
            e = f * f * 2.5;
            double n = Math.ceil(h * 50.0) + 14.0;
            if (e > n) {
                e = n;
            }

            e += 64.0;
        }

        int o = i & 15;
        int p = j & 15;
        BlockState blockState = WHITE_TERRACOTTA;
        BlockState blockState2 = biome.getSurfaceBuilderConfig().getUnderMaterial();
        int q = (int)(d / 3.0 + 3.0 + random.nextDouble() * 0.25);
        boolean bl = Math.cos(d / 3.0 * Math.PI) > 0.0;
        int r = -1;
        boolean bl2 = false;
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        this.placeBedrock(random, chunkAccess, mutable, o, p);

        for (int s = Math.max(k, (int)e + 1); s >= 0; s--) {
            mutable.set(o, s, p);
            if (chunkAccess.getBlockState(mutable).isAir() && s < (int)e) {
                chunkAccess.setBlockState(mutable, Blocks.STONE.defaultState());
            }

            BlockState blockState3 = chunkAccess.getBlockState(mutable);
            if (blockState3.isAir()) {
                r = -1;
            } else if (blockState3.getBlock() == Blocks.STONE) {
                if (r == -1) {
                    bl2 = false;
                    if (q <= 0) {
                        blockState = Blocks.AIR.defaultState();
                        blockState2 = Blocks.STONE.defaultState();
                    } else if (s >= l - 4 && s <= l + 1) {
                        blockState = WHITE_TERRACOTTA;
                        blockState2 = biome.getSurfaceBuilderConfig().getUnderMaterial();
                    }

                    if (s < l && (blockState == null || blockState.isAir())) {
                        blockState = Blocks.WATER.defaultState();
                    }

                    r = q + Math.max(0, s - l);
                    if (s >= l - 1) {
                        if (s > l + 3 + q) {
                            BlockState blockState4;
                            if (s < 64 || s > 127) {
                                blockState4 = ORANGE_TERRACOTTA;
                            } else if (bl) {
                                blockState4 = HARDENED_CLAY;
                            } else {
                                blockState4 = this.getBand(i, s, j);
                            }

                            chunkAccess.setBlockState(mutable, blockState4);
                        } else {
                            chunkAccess.setBlockState(mutable, biome.getSurfaceBuilderConfig().getTopMaterial());
                            bl2 = true;
                        }
                    } else {
                        chunkAccess.setBlockState(mutable, blockState2);
                        Block block = blockState2.getBlock();
                        if (block == Blocks.WHITE_TERRACOTTA
                            || block == Blocks.ORANGE_TERRACOTTA
                            || block == Blocks.MAGENTA_TERRACOTTA
                            || block == Blocks.LIGHT_BLUE_TERRACOTTA
                            || block == Blocks.YELLOW_TERRACOTTA
                            || block == Blocks.LIME_TERRACOTTA
                            || block == Blocks.PINK_TERRACOTTA
                            || block == Blocks.GRAY_TERRACOTTA
                            || block == Blocks.LIGHT_GRAY_TERRACOTTA
                            || block == Blocks.CYAN_TERRACOTTA
                            || block == Blocks.PURPLE_TERRACOTTA
                            || block == Blocks.BLUE_TERRACOTTA
                            || block == Blocks.BROWN_TERRACOTTA
                            || block == Blocks.GREEN_TERRACOTTA
                            || block == Blocks.RED_TERRACOTTA
                            || block == Blocks.BLACK_TERRACOTTA) {
                            chunkAccess.setBlockState(mutable, ORANGE_TERRACOTTA);
                        }
                    }
                } else if (r > 0) {
                    r--;
                    if (bl2) {
                        chunkAccess.setBlockState(mutable, ORANGE_TERRACOTTA);
                    } else {
                        chunkAccess.setBlockState(mutable, this.getBand(i, s, j));
                    }
                }
            }
        }
    }
}

