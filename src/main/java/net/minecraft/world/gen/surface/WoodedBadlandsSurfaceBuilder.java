package net.minecraft.world.gen.surface;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.gen.noise.PerlinSimplexNoise;

public class WoodedBadlandsSurfaceBuilder extends BadlandsSurfaceBuilder {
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
        int n = i & 15;
        int o = j & 15;
        BlockState blockState = WHITE_TERRACOTTA;
        BlockState blockState2 = biome.getSurfaceBuilderConfig().getUnderMaterial();
        int p = (int)(d / 3.0 + 3.0 + random.nextDouble() * 0.25);
        boolean bl = Math.cos(d / 3.0 * Math.PI) > 0.0;
        int q = -1;
        boolean bl2 = false;
        int r = 0;
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        this.placeBedrock(random, chunkAccess, mutable, n, o);

        for (int s = k; s >= 0; s--) {
            if (r < 15) {
                mutable.set(n, s, o);
                BlockState blockState3 = chunkAccess.getBlockState(mutable);
                if (blockState3.isAir()) {
                    q = -1;
                } else if (blockState3.getBlock() == Blocks.STONE) {
                    if (q == -1) {
                        bl2 = false;
                        if (p <= 0) {
                            blockState = Blocks.AIR.defaultState();
                            blockState2 = Blocks.STONE.defaultState();
                        } else if (s >= l - 4 && s <= l + 1) {
                            blockState = WHITE_TERRACOTTA;
                            blockState2 = biome.getSurfaceBuilderConfig().getUnderMaterial();
                        }

                        if (s < l && (blockState == null || blockState.isAir())) {
                            blockState = Blocks.WATER.defaultState();
                        }

                        q = p + Math.max(0, s - l);
                        if (s < l - 1) {
                            chunkAccess.setBlockState(mutable, blockState2);
                            if (blockState2.getBlock() == WHITE_TERRACOTTA) {
                                chunkAccess.setBlockState(mutable, ORANGE_TERRACOTTA);
                            }
                        } else if (s > 86 + p * 2) {
                            if (bl) {
                                chunkAccess.setBlockState(mutable, Blocks.COARSE_DIRT.defaultState());
                            } else {
                                chunkAccess.setBlockState(mutable, Blocks.GRASS_BLOCK.defaultState());
                            }
                        } else if (s <= l + 3 + p) {
                            chunkAccess.setBlockState(mutable, biome.getSurfaceBuilderConfig().getTopMaterial());
                            bl2 = true;
                        } else {
                            BlockState blockState4;
                            if (s < 64 || s > 127) {
                                blockState4 = ORANGE_TERRACOTTA;
                            } else if (bl) {
                                blockState4 = HARDENED_CLAY;
                            } else {
                                blockState4 = this.getBand(i, s, j);
                            }

                            chunkAccess.setBlockState(mutable, blockState4);
                        }
                    } else if (q > 0) {
                        q--;
                        if (bl2) {
                            chunkAccess.setBlockState(mutable, ORANGE_TERRACOTTA);
                        } else {
                            chunkAccess.setBlockState(mutable, this.getBand(i, s, j));
                        }
                    }

                    r++;
                }
            }
        }
    }
}

