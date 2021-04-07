package net.minecraft.world.level.levelgen.surfacebuilders;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

public class DefaultSurfaceBuilder extends SurfaceBuilder<SurfaceBuilderBaseConfiguration> {
    public DefaultSurfaceBuilder(Codec<SurfaceBuilderBaseConfiguration> codec) {
        super(codec);
    }

    public void apply(Random random, ChunkAccess chunkAccess, Biome biome, int i, int j, int k, double d, BlockState blockState, BlockState blockState2, int l, int m, long n, SurfaceBuilderBaseConfiguration surfaceBuilderBaseConfiguration) {
        this.apply(random, chunkAccess, biome, i, j, k, d, blockState, blockState2, surfaceBuilderBaseConfiguration.getTopMaterial(), surfaceBuilderBaseConfiguration.getUnderMaterial(), surfaceBuilderBaseConfiguration.getUnderwaterMaterial(), l, m);
    }

    protected void apply(Random random, ChunkAccess chunkAccess, Biome biome, int i, int j, int k, double d, BlockState blockState, BlockState blockState2, BlockState blockState3, BlockState blockState4, BlockState blockState5, int l, int m) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int n = (int)(d / 3.0 + 3.0 + random.nextDouble() * 0.25);
        int o;
        BlockState blockState10;
        if (n == 0) {
            boolean bl = false;

            for(o = k; o >= m; --o) {
                mutableBlockPos.set(i, o, j);
                BlockState blockState6 = chunkAccess.getBlockState(mutableBlockPos);
                if (blockState6.isAir()) {
                    bl = false;
                } else if (blockState6.is(blockState.getBlock())) {
                    if (!bl) {
                        if (o >= l) {
                            blockState10 = Blocks.AIR.defaultBlockState();
                        } else if (o == l - 1) {
                            blockState10 = biome.getTemperature(mutableBlockPos) < 0.15F ? Blocks.ICE.defaultBlockState() : blockState2;
                        } else if (o >= l - (7 + n)) {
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
            o = -1;

            for(int q = k; q >= m; --q) {
                mutableBlockPos.set(i, q, j);
                blockState10 = chunkAccess.getBlockState(mutableBlockPos);
                if (blockState10.isAir()) {
                    o = -1;
                } else if (blockState10.is(blockState.getBlock())) {
                    if (o == -1) {
                        o = n;
                        BlockState blockState17;
                        if (q >= l + 2) {
                            blockState17 = blockState3;
                        } else if (q >= l - 1) {
                            blockState11 = blockState4;
                            blockState17 = blockState3;
                        } else if (q >= l - 4) {
                            blockState11 = blockState4;
                            blockState17 = blockState4;
                        } else if (q >= l - (7 + n)) {
                            blockState17 = blockState11;
                        } else {
                            blockState11 = blockState;
                            blockState17 = blockState5;
                        }

                        chunkAccess.setBlockState(mutableBlockPos, blockState17, false);
                    } else if (o > 0) {
                        --o;
                        chunkAccess.setBlockState(mutableBlockPos, blockState11, false);
                        if (o == 0 && blockState11.is(Blocks.SAND) && n > 1) {
                            o = random.nextInt(4) + Math.max(0, q - l);
                            blockState11 = blockState11.is(Blocks.RED_SAND) ? Blocks.RED_SANDSTONE.defaultBlockState() : Blocks.SANDSTONE.defaultBlockState();
                        }
                    }
                }
            }
        }

    }
}

