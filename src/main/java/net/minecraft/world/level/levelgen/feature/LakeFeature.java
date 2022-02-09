package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Random;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.material.Material;

/** @deprecated */
@Deprecated
public class LakeFeature extends Feature<Configuration> {
    private static final BlockState AIR;

    public LakeFeature(Codec<Configuration> codec) {
        super(codec);
    }

    public boolean place(FeaturePlaceContext<Configuration> featurePlaceContext) {
        BlockPos blockPos = featurePlaceContext.origin();
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        Random random = featurePlaceContext.random();
        Configuration configuration = (Configuration)featurePlaceContext.config();
        if (blockPos.getY() <= worldGenLevel.getMinBuildHeight() + 4) {
            return false;
        } else {
            blockPos = blockPos.below(4);
            if (!worldGenLevel.startsForFeature(SectionPos.of(blockPos), StructureFeature.VILLAGE).isEmpty()) {
                return false;
            } else {
                boolean[] bls = new boolean[2048];
                int i = random.nextInt(4) + 4;

                for(int j = 0; j < i; ++j) {
                    double d = random.nextDouble() * 6.0 + 3.0;
                    double e = random.nextDouble() * 4.0 + 2.0;
                    double f = random.nextDouble() * 6.0 + 3.0;
                    double g = random.nextDouble() * (16.0 - d - 2.0) + 1.0 + d / 2.0;
                    double h = random.nextDouble() * (8.0 - e - 4.0) + 2.0 + e / 2.0;
                    double k = random.nextDouble() * (16.0 - f - 2.0) + 1.0 + f / 2.0;

                    for(int l = 1; l < 15; ++l) {
                        for(int m = 1; m < 15; ++m) {
                            for(int n = 1; n < 7; ++n) {
                                double o = ((double)l - g) / (d / 2.0);
                                double p = ((double)n - h) / (e / 2.0);
                                double q = ((double)m - k) / (f / 2.0);
                                double r = o * o + p * p + q * q;
                                if (r < 1.0) {
                                    bls[(l * 16 + m) * 8 + n] = true;
                                }
                            }
                        }
                    }
                }

                BlockState blockState = configuration.fluid().getState(random, blockPos);

                int y;
                boolean db;
                int s;
                int z;
                for(s = 0; s < 16; ++s) {
                    for(y = 0; y < 16; ++y) {
                        for(z = 0; z < 8; ++z) {
                            db = !bls[(s * 16 + y) * 8 + z] && (s < 15 && bls[((s + 1) * 16 + y) * 8 + z] || s > 0 && bls[((s - 1) * 16 + y) * 8 + z] || y < 15 && bls[(s * 16 + y + 1) * 8 + z] || y > 0 && bls[(s * 16 + (y - 1)) * 8 + z] || z < 7 && bls[(s * 16 + y) * 8 + z + 1] || z > 0 && bls[(s * 16 + y) * 8 + (z - 1)]);
                            if (db) {
                                Material material = worldGenLevel.getBlockState(blockPos.offset(s, z, y)).getMaterial();
                                if (z >= 4 && material.isLiquid()) {
                                    return false;
                                }

                                if (z < 4 && !material.isSolid() && worldGenLevel.getBlockState(blockPos.offset(s, z, y)) != blockState) {
                                    return false;
                                }
                            }
                        }
                    }
                }

                boolean bl3;
                for(s = 0; s < 16; ++s) {
                    for(y = 0; y < 16; ++y) {
                        for(z = 0; z < 8; ++z) {
                            if (bls[(s * 16 + y) * 8 + z]) {
                                BlockPos blockPos2 = blockPos.offset(s, z, y);
                                if (this.canReplaceBlock(worldGenLevel.getBlockState(blockPos2))) {
                                    bl3 = z >= 4;
                                    worldGenLevel.setBlock(blockPos2, bl3 ? AIR : blockState, 2);
                                    if (bl3) {
                                        worldGenLevel.scheduleTick(blockPos2, AIR.getBlock(), 0);
                                        this.markAboveForPostProcessing(worldGenLevel, blockPos2);
                                    }
                                }
                            }
                        }
                    }
                }

                BlockState blockState2 = configuration.barrier().getState(random, blockPos);
                if (!blockState2.isAir()) {
                    for(y = 0; y < 16; ++y) {
                        for(z = 0; z < 16; ++z) {
                            for(int ab = 0; ab < 8; ++ab) {
                                bl3 = !bls[(y * 16 + z) * 8 + ab] && (y < 15 && bls[((y + 1) * 16 + z) * 8 + ab] || y > 0 && bls[((y - 1) * 16 + z) * 8 + ab] || z < 15 && bls[(y * 16 + z + 1) * 8 + ab] || z > 0 && bls[(y * 16 + (z - 1)) * 8 + ab] || ab < 7 && bls[(y * 16 + z) * 8 + ab + 1] || ab > 0 && bls[(y * 16 + z) * 8 + (ab - 1)]);
                                if (bl3 && (ab < 4 || random.nextInt(2) != 0)) {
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
                    for(y = 0; y < 16; ++y) {
                        for(z = 0; z < 16; ++z) {
                            db = true;
                            BlockPos blockPos4 = blockPos.offset(y, 4, z);
                            if (((Biome)worldGenLevel.getBiome(blockPos4).value()).shouldFreeze(worldGenLevel, blockPos4, false) && this.canReplaceBlock(worldGenLevel.getBlockState(blockPos4))) {
                                worldGenLevel.setBlock(blockPos4, Blocks.ICE.defaultBlockState(), 2);
                            }
                        }
                    }
                }

                return true;
            }
        }
    }

    private boolean canReplaceBlock(BlockState blockState) {
        return !blockState.is(BlockTags.FEATURES_CANNOT_REPLACE);
    }

    static {
        AIR = Blocks.CAVE_AIR.defaultBlockState();
    }

    public static record Configuration(BlockStateProvider fluid, BlockStateProvider barrier) implements FeatureConfiguration {
        public static final Codec<Configuration> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(BlockStateProvider.CODEC.fieldOf("fluid").forGetter(Configuration::fluid), BlockStateProvider.CODEC.fieldOf("barrier").forGetter(Configuration::barrier)).apply(instance, (BiFunction)(Configuration::new));
        });

        public Configuration(BlockStateProvider blockStateProvider, BlockStateProvider blockStateProvider2) {
            this.fluid = blockStateProvider;
            this.barrier = blockStateProvider2;
        }

        public BlockStateProvider fluid() {
            return this.fluid;
        }

        public BlockStateProvider barrier() {
            return this.barrier;
        }
    }
}

