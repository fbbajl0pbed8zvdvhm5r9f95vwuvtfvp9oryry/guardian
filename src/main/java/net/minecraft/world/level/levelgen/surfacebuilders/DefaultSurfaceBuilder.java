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

    public void apply(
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
        SurfaceBuilderBaseConfiguration surfaceBuilderBaseConfiguration
    ) {
        this.apply(
            random,
            chunkAccess,
            biome,
            i,
            j,
            k,
            d,
            blockState,
            blockState2,
            surfaceBuilderBaseConfiguration.getTopMaterial(),
            surfaceBuilderBaseConfiguration.getUnderMaterial(),
            surfaceBuilderBaseConfiguration.getUnderwaterMaterial(),
            l
        );
    }

    protected void apply(
        Random random,
        ChunkAccess chunkAccess,
        Biome biome,
        int i,
        int j,
        int k,
        double d,
        BlockState blockState,
        BlockState blockState2,
        BlockState blockState3,
        BlockState blockState4,
        BlockState blockState5,
        int l
    ) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int m = (int)(d / 3.0 + 3.0 + random.nextDouble() * 0.25);
        if (m == 0) {
            boolean bl = false;

            for (int n = k; n >= 50; n--) {
                mutableBlockPos.set(i, n, j);
                BlockState blockState6 = chunkAccess.getBlockState(mutableBlockPos);
                if (blockState6.isAir()) {
                    bl = false;
                } else if (blockState6.is(blockState.getBlock())) {
                    if (!bl) {
                        BlockState blockState7;
                        if (n >= l) {
                            blockState7 = Blocks.AIR.defaultBlockState();
                        } else if (n == l - 1) {
                            blockState7 = biome.getTemperature(mutableBlockPos) < 0.15F ? Blocks.ICE.defaultBlockState() : blockState2;
                        } else if (n >= l - (7 + m)) {
                            blockState7 = blockState;
                        } else {
                            blockState7 = blockState5;
                        }

                        chunkAccess.setBlockState(mutableBlockPos, blockState7, false);
                    }

                    bl = true;
                }
            }
        } else {
            BlockState blockState11 = blockState4;
            int o = -1;

            for (int p = k; p >= 50; p--) {
                mutableBlockPos.set(i, p, j);
                BlockState blockState12 = chunkAccess.getBlockState(mutableBlockPos);
                if (blockState12.isAir()) {
                    o = -1;
                } else if (blockState12.is(blockState.getBlock())) {
                    if (o == -1) {
                        o = m;
                        BlockState blockState13;
                        if (p >= l + 2) {
                            blockState13 = blockState3;
                        } else if (p >= l - 1) {
                            blockState11 = blockState4;
                            blockState13 = blockState3;
                        } else if (p >= l - 4) {
                            blockState11 = blockState4;
                            blockState13 = blockState4;
                        } else if (p >= l - (7 + m)) {
                            blockState13 = blockState11;
                        } else {
                            blockState11 = blockState;
                            blockState13 = blockState5;
                        }

                        chunkAccess.setBlockState(mutableBlockPos, blockState13, false);
                    } else if (o > 0) {
                        o--;
                        chunkAccess.setBlockState(mutableBlockPos, blockState11, false);
                        if (o == 0 && blockState11.is(Blocks.SAND) && m > 1) {
                            o = random.nextInt(4) + Math.max(0, p - l);
                            blockState11 = blockState11.is(Blocks.RED_SAND) ? Blocks.RED_SANDSTONE.defaultBlockState() : Blocks.SANDSTONE.defaultBlockState();
                        }
                    }
                }
            }
        }
    }
}

