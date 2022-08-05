package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.material.Material;

@Deprecated
public class LakeFeature extends Feature<LakeFeature.Configuration> {
    private static final BlockState AIR = Blocks.CAVE_AIR.defaultBlockState();

    public LakeFeature(Codec<LakeFeature.Configuration> codec) {
        super(codec);
    }

    /**
     * Places the given feature at the given location.
     * During world generation, features are provided with a 3x3 region of chunks, centered on the chunk being generated, that they can safely generate into.
     * 
     * @param context A context object with a reference to the level and the position the feature is being placed at
     */
    @Override
    public boolean place(FeaturePlaceContext<LakeFeature.Configuration> context) {
        BlockPos blockPos = context.origin();
        WorldGenLevel worldGenLevel = context.level();
        RandomSource randomSource = context.random();
        LakeFeature.Configuration configuration = context.config();
        if (blockPos.getY() <= worldGenLevel.getMinBuildHeight() + 4) {
            return false;
        }

        blockPos = blockPos.below(4);
        boolean[] bls = new boolean[2048];
        int i = randomSource.nextInt(4) + 4;

        for (int j = 0; j < i; j++) {
            double d = randomSource.nextDouble() * 6.0 + 3.0;
            double e = randomSource.nextDouble() * 4.0 + 2.0;
            double f = randomSource.nextDouble() * 6.0 + 3.0;
            double g = randomSource.nextDouble() * (16.0 - d - 2.0) + 1.0 + d / 2.0;
            double h = randomSource.nextDouble() * (8.0 - e - 4.0) + 2.0 + e / 2.0;
            double k = randomSource.nextDouble() * (16.0 - f - 2.0) + 1.0 + f / 2.0;

            for (int l = 1; l < 15; l++) {
                for (int m = 1; m < 15; m++) {
                    for (int n = 1; n < 7; n++) {
                        double o = (l - g) / (d / 2.0);
                        double p = (n - h) / (e / 2.0);
                        double q = (m - k) / (f / 2.0);
                        double r = o * o + p * p + q * q;
                        if (r < 1.0) {
                            bls[(l * 16 + m) * 8 + n] = true;
                        }
                    }
                }
            }
        }

        BlockState blockState = configuration.fluid().getState(randomSource, blockPos);

        for (int s = 0; s < 16; s++) {
            for (int t = 0; t < 16; t++) {
                for (int u = 0; u < 8; u++) {
                    boolean bl = !bls[(s * 16 + t) * 8 + u]
                        && (
                            s < 15 && bls[((s + 1) * 16 + t) * 8 + u]
                                || s > 0 && bls[((s - 1) * 16 + t) * 8 + u]
                                || t < 15 && bls[(s * 16 + t + 1) * 8 + u]
                                || t > 0 && bls[(s * 16 + (t - 1)) * 8 + u]
                                || u < 7 && bls[(s * 16 + t) * 8 + u + 1]
                                || u > 0 && bls[(s * 16 + t) * 8 + (u - 1)]
                        );
                    if (bl) {
                        Material material = worldGenLevel.getBlockState(blockPos.offset(s, u, t)).getMaterial();
                        if (u >= 4 && material.isLiquid()) {
                            return false;
                        }

                        if (u < 4 && !material.isSolid() && worldGenLevel.getBlockState(blockPos.offset(s, u, t)) != blockState) {
                            return false;
                        }
                    }
                }
            }
        }

        for (int v = 0; v < 16; v++) {
            for (int w = 0; w < 16; w++) {
                for (int x = 0; x < 8; x++) {
                    if (bls[(v * 16 + w) * 8 + x]) {
                        BlockPos blockPos2 = blockPos.offset(v, x, w);
                        if (this.canReplaceBlock(worldGenLevel.getBlockState(blockPos2))) {
                            boolean bl2 = x >= 4;
                            worldGenLevel.setBlock(blockPos2, bl2 ? AIR : blockState, 2);
                            if (bl2) {
                                worldGenLevel.scheduleTick(blockPos2, AIR.getBlock(), 0);
                                this.markAboveForPostProcessing(worldGenLevel, blockPos2);
                            }
                        }
                    }
                }
            }
        }

        BlockState blockState2 = configuration.barrier().getState(randomSource, blockPos);
        if (!blockState2.isAir()) {
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int ab = 0; ab < 8; ab++) {
                        boolean bl3 = !bls[(y * 16 + z) * 8 + ab]
                            && (
                                y < 15 && bls[((y + 1) * 16 + z) * 8 + ab]
                                    || y > 0 && bls[((y - 1) * 16 + z) * 8 + ab]
                                    || z < 15 && bls[(y * 16 + z + 1) * 8 + ab]
                                    || z > 0 && bls[(y * 16 + (z - 1)) * 8 + ab]
                                    || ab < 7 && bls[(y * 16 + z) * 8 + ab + 1]
                                    || ab > 0 && bls[(y * 16 + z) * 8 + (ab - 1)]
                            );
                        if (bl3 && (ab < 4 || randomSource.nextInt(2) != 0)) {
                            BlockState blockState3 = worldGenLevel.getBlockState(blockPos.offset(y, ab, z));
                            if (blockState3.getMaterial().isSolid() && !blockState3.is(BlockTags.LAVA_POOL_STONE_CANNOT_REPLACE)) {
                                BlockPos blockPos3 = blockPos.offset(y, ab, z);
                                worldGenLevel.setBlock(blockPos3, blockState2, 2);
                                this.markAboveForPostProcessing(worldGenLevel, blockPos3);
                            }
                        }
                    }
                }
            }
        }

        if (blockState.getFluidState().is(FluidTags.WATER)) {
            for (int bb = 0; bb < 16; bb++) {
                for (int cb = 0; cb < 16; cb++) {
                    int db = 4;
                    BlockPos blockPos4 = blockPos.offset(bb, 4, cb);
                    if (worldGenLevel.getBiome(blockPos4).value().shouldFreeze(worldGenLevel, blockPos4, false)
                        && this.canReplaceBlock(worldGenLevel.getBlockState(blockPos4))) {
                        worldGenLevel.setBlock(blockPos4, Blocks.ICE.defaultBlockState(), 2);
                    }
                }
            }
        }

        return true;
    }

    private boolean canReplaceBlock(BlockState state) {
        return !state.is(BlockTags.FEATURES_CANNOT_REPLACE);
    }

    public record Configuration(BlockStateProvider fluid, BlockStateProvider barrier) implements FeatureConfiguration {
        public static final Codec<LakeFeature.Configuration> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    BlockStateProvider.CODEC.fieldOf("fluid").forGetter(LakeFeature.Configuration::fluid),
                    BlockStateProvider.CODEC.fieldOf("barrier").forGetter(LakeFeature.Configuration::barrier)
                )
                .apply(instance, LakeFeature.Configuration::new)
        );
    }
}

