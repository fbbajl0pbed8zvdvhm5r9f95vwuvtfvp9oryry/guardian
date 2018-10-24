package net.minecraft.world.gen;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.gen.surface.BadlandsSurfaceBuilder;
import net.minecraft.world.gen.surface.BaseSurfaceBuilderConfiguration;

public class ErodedBadlandsSurfaceBuilder extends BadlandsSurfaceBuilder {
    private static final BlockState WHITE_TERRACOTTA = Blocks.WHITE_TERRACOTTA.defaultState();
    private static final BlockState ORANGE_TERRACOTTA = Blocks.ORANGE_TERRACOTTA.defaultState();
    private static final BlockState HARDENED_CLAY = Blocks.HARDENED_CLAY.defaultState();

    public ErodedBadlandsSurfaceBuilder(Function<Dynamic<?>, ? extends BaseSurfaceBuilderConfiguration> function) {
        super(function);
    }

    @Override
    public void build(
        Random random,
        ChunkAccess chunkAccess,
        Biome biome,
        int i,
        int j,
        int k,
        double d,
        BlockState blockState,
        BlockState blockState2,
        int l,
        long m,
        BaseSurfaceBuilderConfiguration baseSurfaceBuilderConfiguration
    ) {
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
        BlockState blockState3 = WHITE_TERRACOTTA;
        BlockState blockState4 = biome.getSurfaceBuilderConfig().getUnderMaterial();
        int q = (int)(d / 3.0 + 3.0 + random.nextDouble() * 0.25);
        boolean bl = Math.cos(d / 3.0 * Math.PI) > 0.0;
        int r = -1;
        boolean bl2 = false;
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int s = Math.max(k, (int)e + 1); s >= 0; s--) {
            mutable.set(o, s, p);
            if (chunkAccess.getBlockState(mutable).isAir() && s < (int)e) {
                chunkAccess.setBlockState(mutable, blockState, false);
            }

            BlockState blockState5 = chunkAccess.getBlockState(mutable);
            if (blockState5.isAir()) {
                r = -1;
            } else if (blockState5.getBlock() == blockState.getBlock()) {
                if (r == -1) {
                    bl2 = false;
                    if (q <= 0) {
                        blockState3 = Blocks.AIR.defaultState();
                        blockState4 = blockState;
                    } else if (s >= l - 4 && s <= l + 1) {
                        blockState3 = WHITE_TERRACOTTA;
                        blockState4 = biome.getSurfaceBuilderConfig().getUnderMaterial();
                    }

                    if (s < l && (blockState3 == null || blockState3.isAir())) {
                        blockState3 = blockState2;
                    }

                    r = q + Math.max(0, s - l);
                    if (s >= l - 1) {
                        if (s > l + 3 + q) {
                            BlockState blockState6;
                            if (s < 64 || s > 127) {
                                blockState6 = ORANGE_TERRACOTTA;
                            } else if (bl) {
                                blockState6 = HARDENED_CLAY;
                            } else {
                                blockState6 = this.getBand(i, s, j);
                            }

                            chunkAccess.setBlockState(mutable, blockState6, false);
                        } else {
                            chunkAccess.setBlockState(mutable, biome.getSurfaceBuilderConfig().getTopMaterial(), false);
                            bl2 = true;
                        }
                    } else {
                        chunkAccess.setBlockState(mutable, blockState4, false);
                        Block block = blockState4.getBlock();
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
                            chunkAccess.setBlockState(mutable, ORANGE_TERRACOTTA, false);
                        }
                    }
                } else if (r > 0) {
                    r--;
                    if (bl2) {
                        chunkAccess.setBlockState(mutable, ORANGE_TERRACOTTA, false);
                    } else {
                        chunkAccess.setBlockState(mutable, this.getBand(i, s, j), false);
                    }
                }
            }
        }
    }
}

