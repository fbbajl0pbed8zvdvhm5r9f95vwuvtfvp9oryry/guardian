package net.minecraft.world.level.levelgen.surfacebuilders;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

public class WoodedBadlandsSurfaceBuilder extends BadlandsSurfaceBuilder {
    private static final BlockState WHITE_TERRACOTTA = Blocks.WHITE_TERRACOTTA.defaultBlockState();
    private static final BlockState ORANGE_TERRACOTTA = Blocks.ORANGE_TERRACOTTA.defaultBlockState();
    private static final BlockState TERRACOTTA = Blocks.TERRACOTTA.defaultBlockState();

    public WoodedBadlandsSurfaceBuilder(Codec<SurfaceBuilderBaseConfiguration> codec) {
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
        int m = 0;
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int n = height; n >= minSurfaceLevel; n--) {
            if (m < 15) {
                mutableBlockPos.set(i, n, j);
                BlockState blockState5 = chunk.getBlockState(mutableBlockPos);
                if (blockState5.isAir()) {
                    l = -1;
                } else if (blockState5.is(defaultBlock.getBlock())) {
                    if (l == -1) {
                        bl2 = false;
                        if (k <= 0) {
                            blockState = Blocks.AIR.defaultBlockState();
                            blockState4 = defaultBlock;
                        } else if (n >= seaLevel - 4 && n <= seaLevel + 1) {
                            blockState = WHITE_TERRACOTTA;
                            blockState4 = blockState2;
                        }

                        if (n < seaLevel && (blockState == null || blockState.isAir())) {
                            blockState = defaultFluid;
                        }

                        l = k + Math.max(0, n - seaLevel);
                        if (n < seaLevel - 1) {
                            chunk.setBlockState(mutableBlockPos, blockState4, false);
                            if (blockState4 == WHITE_TERRACOTTA) {
                                chunk.setBlockState(mutableBlockPos, ORANGE_TERRACOTTA, false);
                            }
                        } else if (n > 86 + k * 2) {
                            if (bl) {
                                chunk.setBlockState(mutableBlockPos, Blocks.COARSE_DIRT.defaultBlockState(), false);
                            } else {
                                chunk.setBlockState(mutableBlockPos, Blocks.GRASS_BLOCK.defaultBlockState(), false);
                            }
                        } else if (n <= seaLevel + 3 + k) {
                            chunk.setBlockState(mutableBlockPos, blockState3, false);
                            bl2 = true;
                        } else {
                            BlockState blockState6;
                            if (n < 64 || n > 127) {
                                blockState6 = ORANGE_TERRACOTTA;
                            } else if (bl) {
                                blockState6 = TERRACOTTA;
                            } else {
                                blockState6 = this.getBand(x, n, z);
                            }

                            chunk.setBlockState(mutableBlockPos, blockState6, false);
                        }
                    } else if (l > 0) {
                        l--;
                        if (bl2) {
                            chunk.setBlockState(mutableBlockPos, ORANGE_TERRACOTTA, false);
                        } else {
                            chunk.setBlockState(mutableBlockPos, this.getBand(x, n, z), false);
                        }
                    }

                    m++;
                }
            }
        }
    }
}

