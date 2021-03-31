package net.minecraft.world.level.levelgen.surfacebuilders;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

public class DefaultSurfaceBuilder extends SurfaceBuilder<SurfaceBuilderBaseConfiguration> {
    private static final int LOWEST_Y_TO_BUILD_SURFACE_ON = 50;

    public DefaultSurfaceBuilder(Codec<SurfaceBuilderBaseConfiguration> codec) {
        super(codec);
    }

    public void apply(Random random, ChunkAccess chunkAccess, Biome biome, int i, int j, int k, double d, BlockState blockState, BlockState blockState2, int l, long m, SurfaceBuilderBaseConfiguration surfaceBuilderBaseConfiguration) {
        this.apply(random, chunkAccess, biome, i, j, k, d, blockState, blockState2, surfaceBuilderBaseConfiguration.getTopMaterial(), surfaceBuilderBaseConfiguration.getUnderMaterial(), surfaceBuilderBaseConfiguration.getUnderwaterMaterial(), l);
    }

    protected void apply(Random random, ChunkAccess chunkAccess, Biome biome, int i, int j, int k, double d, BlockState blockState, BlockState blockState2, BlockState blockState3, BlockState blockState4, BlockState blockState5, int l) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int m = (int)(d / 3.0 + 3.0 + random.nextDouble() * 0.25);
        int n;
        BlockState blockState10;
        if (m == 0) {
            boolean bl = false;

            for(n = k; n >= 50; --n) {
                mutableBlockPos.set(i, n, j);
                BlockState blockState6 = chunkAccess.getBlockState(mutableBlockPos);
                if (blockState6.isAir()) {
                    bl = false;
                } else if (blockState6.is(blockState.getBlock())) {
                    if (!bl) {
                        if (n >= l) {
                            blockState10 = Blocks.AIR.defaultBlockState();
                        } else if (n == l - 1) {
                            blockState10 = biome.getTemperature(mutableBlockPos) < 0.15F ? Blocks.ICE.defaultBlockState() : blockState2;
                        } else if (n >= l - (7 + m)) {
                            blockState10 = blockState;
                        } else {
                            blockState10 = blockState5;
                        }

                        chunkAccess.setBlockState(mutableBlockPos, blockState10, false);
                    }

                    bl = true;
                }
            }
        } else {
            BlockState blockState11 = blockState4;
            n = -1;

            for(int p = k; p >= 50; --p) {
                mutableBlockPos.set(i, p, j);
                blockState10 = chunkAccess.getBlockState(mutableBlockPos);
                if (blockState10.isAir()) {
                    n = -1;
                } else if (blockState10.is(blockState.getBlock())) {
                    if (n == -1) {
                        n = m;
                        BlockState blockState17;
                        if (p >= l + 2) {
                            blockState17 = blockState3;
                        } else if (p >= l - 1) {
                            blockState11 = blockState4;
                            blockState17 = blockState3;
                        } else if (p >= l - 4) {
                            blockState11 = blockState4;
                            blockState17 = blockState4;
                        } else if (p >= l - (7 + m)) {
                            blockState17 = blockState11;
                        } else {
                            blockState11 = blockState;
                            blockState17 = blockState5;
                        }

                        chunkAccess.setBlockState(mutableBlockPos, blockState17, false);
                    } else if (n > 0) {
                        --n;
                        chunkAccess.setBlockState(mutableBlockPos, blockState11, false);
                        if (n == 0 && blockState11.is(Blocks.SAND) && m > 1) {
                            n = random.nextInt(4) + Math.max(0, p - l);
                            blockState11 = blockState11.is(Blocks.RED_SAND) ? Blocks.RED_SANDSTONE.defaultBlockState() : Blocks.SANDSTONE.defaultBlockState();
                        }
                    }
                }
            }
        }

    }
}

