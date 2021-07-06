package net.minecraft.world.level.levelgen.surfacebuilders;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

public class ErodedBadlandsSurfaceBuilder extends BadlandsSurfaceBuilder {
    private static final BlockState WHITE_TERRACOTTA = Blocks.WHITE_TERRACOTTA.defaultBlockState();
    private static final BlockState ORANGE_TERRACOTTA = Blocks.ORANGE_TERRACOTTA.defaultBlockState();
    private static final BlockState TERRACOTTA = Blocks.TERRACOTTA.defaultBlockState();

    public ErodedBadlandsSurfaceBuilder(Codec<SurfaceBuilderBaseConfiguration> codec) {
        super(codec);
    }

    @Override
    public void apply(
        Random random,
        ChunkAccess chunk,
        Biome biome,
        int x,
        int z,
        int height,
        double noise,
        BlockState defaultBlock,
        BlockState defaultFluid,
        int seaLevel,
        int minSurfaceLevel,
        long seed,
        SurfaceBuilderBaseConfiguration config
    ) {
        double d = 0.0;
        double e = Math.min(Math.abs(noise), this.pillarNoise.getValue(x * 0.25, z * 0.25, false) * 15.0);
        if (e > 0.0) {
            double f = 0.001953125;
            double g = Math.abs(this.pillarRoofNoise.getValue(x * 0.001953125, z * 0.001953125, false));
            d = e * e * 2.5;
            double h = Math.ceil(g * 50.0) + 14.0;
            if (d > h) {
                d = h;
            }

            d += 64.0;
        }

        int i = x & 15;
        int j = z & 15;
        BlockState blockState = WHITE_TERRACOTTA;
        SurfaceBuilderConfiguration surfaceBuilderConfiguration = biome.getGenerationSettings().getSurfaceBuilderConfig();
        BlockState blockState2 = surfaceBuilderConfiguration.getUnderMaterial();
        BlockState blockState3 = surfaceBuilderConfiguration.getTopMaterial();
        BlockState blockState4 = blockState2;
        int k = (int)(noise / 3.0 + 3.0 + random.nextDouble() * 0.25);
        boolean bl = Math.cos(noise / 3.0 * Math.PI) > 0.0;
        int l = -1;
        boolean bl2 = false;
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int m = Math.max(height, (int)d + 1); m >= minSurfaceLevel; m--) {
            mutableBlockPos.set(i, m, j);
            if (chunk.getBlockState(mutableBlockPos).isAir() && m < (int)d) {
                chunk.setBlockState(mutableBlockPos, defaultBlock, false);
            }

            BlockState blockState5 = chunk.getBlockState(mutableBlockPos);
            if (blockState5.isAir()) {
                l = -1;
            } else if (blockState5.is(defaultBlock.getBlock())) {
                if (l == -1) {
                    bl2 = false;
                    if (k <= 0) {
                        blockState = Blocks.AIR.defaultBlockState();
                        blockState4 = defaultBlock;
                    } else if (m >= seaLevel - 4 && m <= seaLevel + 1) {
                        blockState = WHITE_TERRACOTTA;
                        blockState4 = blockState2;
                    }

                    if (m < seaLevel && (blockState == null || blockState.isAir())) {
                        blockState = defaultFluid;
                    }

                    l = k + Math.max(0, m - seaLevel);
                    if (m >= seaLevel - 1) {
                        if (m > seaLevel + 3 + k) {
                            BlockState blockState6;
                            if (m < 64 || m > 127) {
                                blockState6 = ORANGE_TERRACOTTA;
                            } else if (bl) {
                                blockState6 = TERRACOTTA;
                            } else {
                                blockState6 = this.getBand(x, m, z);
                            }

                            chunk.setBlockState(mutableBlockPos, blockState6, false);
                        } else {
                            chunk.setBlockState(mutableBlockPos, blockState3, false);
                            bl2 = true;
                        }
                    } else {
                        chunk.setBlockState(mutableBlockPos, blockState4, false);
                        if (blockState4.is(Blocks.WHITE_TERRACOTTA)
                            || blockState4.is(Blocks.ORANGE_TERRACOTTA)
                            || blockState4.is(Blocks.MAGENTA_TERRACOTTA)
                            || blockState4.is(Blocks.LIGHT_BLUE_TERRACOTTA)
                            || blockState4.is(Blocks.YELLOW_TERRACOTTA)
                            || blockState4.is(Blocks.LIME_TERRACOTTA)
                            || blockState4.is(Blocks.PINK_TERRACOTTA)
                            || blockState4.is(Blocks.GRAY_TERRACOTTA)
                            || blockState4.is(Blocks.LIGHT_GRAY_TERRACOTTA)
                            || blockState4.is(Blocks.CYAN_TERRACOTTA)
                            || blockState4.is(Blocks.PURPLE_TERRACOTTA)
                            || blockState4.is(Blocks.BLUE_TERRACOTTA)
                            || blockState4.is(Blocks.BROWN_TERRACOTTA)
                            || blockState4.is(Blocks.GREEN_TERRACOTTA)
                            || blockState4.is(Blocks.RED_TERRACOTTA)
                            || blockState4.is(Blocks.BLACK_TERRACOTTA)) {
                            chunk.setBlockState(mutableBlockPos, ORANGE_TERRACOTTA, false);
                        }
                    }
                } else if (l > 0) {
                    l--;
                    if (bl2) {
                        chunk.setBlockState(mutableBlockPos, ORANGE_TERRACOTTA, false);
                    } else {
                        chunk.setBlockState(mutableBlockPos, this.getBand(x, m, z), false);
                    }
                }
            }
        }
    }
}

