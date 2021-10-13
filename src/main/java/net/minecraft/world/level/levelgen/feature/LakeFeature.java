package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraft.world.level.material.Material;

public class LakeFeature extends Feature<BlockStateConfiguration> {
    private static final BlockState AIR;

    public LakeFeature(Codec<BlockStateConfiguration> codec) {
        super(codec);
    }

    public boolean place(FeaturePlaceContext<BlockStateConfiguration> featurePlaceContext) {
        BlockPos blockPos = featurePlaceContext.origin();
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        Random random = featurePlaceContext.random();

        BlockStateConfiguration blockStateConfiguration;
        for(blockStateConfiguration = (BlockStateConfiguration)featurePlaceContext.config(); blockPos.getY() > worldGenLevel.getMinBuildHeight() + 5 && worldGenLevel.isEmptyBlock(blockPos); blockPos = blockPos.below()) {
        }

        if (blockPos.getY() <= worldGenLevel.getMinBuildHeight() + 4) {
            return false;
        } else {
            blockPos = blockPos.below(4);
            if (!worldGenLevel.startsForFeature(SectionPos.of(blockPos), StructureFeature.VILLAGE).isEmpty()) {
                return false;
            } else {
                boolean[] bls = new boolean[2048];
                int i = random.nextInt(4) + 4;

                int s;
                for(s = 0; s < i; ++s) {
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

                int u;
                int t;
                for(s = 0; s < 16; ++s) {
                    for(t = 0; t < 16; ++t) {
                        for(u = 0; u < 8; ++u) {
                            boolean bl = !bls[(s * 16 + t) * 8 + u] && (s < 15 && bls[((s + 1) * 16 + t) * 8 + u] || s > 0 && bls[((s - 1) * 16 + t) * 8 + u] || t < 15 && bls[(s * 16 + t + 1) * 8 + u] || t > 0 && bls[(s * 16 + (t - 1)) * 8 + u] || u < 7 && bls[(s * 16 + t) * 8 + u + 1] || u > 0 && bls[(s * 16 + t) * 8 + (u - 1)]);
                            if (bl) {
                                Material material = worldGenLevel.getBlockState(blockPos.offset(s, u, t)).getMaterial();
                                if (u >= 4 && material.isLiquid()) {
                                    return false;
                                }

                                if (u < 4 && !material.isSolid() && worldGenLevel.getBlockState(blockPos.offset(s, u, t)) != blockStateConfiguration.state) {
                                    return false;
                                }
                            }
                        }
                    }
                }

                BlockPos blockPos3;
                for(s = 0; s < 16; ++s) {
                    for(t = 0; t < 16; ++t) {
                        for(u = 0; u < 8; ++u) {
                            if (bls[(s * 16 + t) * 8 + u]) {
                                blockPos3 = blockPos.offset(s, u, t);
                                boolean bl2 = u >= 4;
                                worldGenLevel.setBlock(blockPos3, bl2 ? AIR : blockStateConfiguration.state, 2);
                                if (bl2) {
                                    worldGenLevel.getBlockTicks().scheduleTick(blockPos3, AIR.getBlock(), 0);
                                    this.markAboveForPostProcessing(worldGenLevel, blockPos3);
                                }
                            }
                        }
                    }
                }

                if (blockStateConfiguration.state.getMaterial() == Material.WATER) {
                    for(s = 0; s < 16; ++s) {
                        for(t = 0; t < 16; ++t) {
                            int ab = true;
                            blockPos3 = blockPos.offset(s, 4, t);
                            if (worldGenLevel.getBiome(blockPos3).shouldFreeze(worldGenLevel, blockPos3, false)) {
                                worldGenLevel.setBlock(blockPos3, Blocks.ICE.defaultBlockState(), 2);
                            }
                        }
                    }
                }

                return true;
            }
        }
    }

    static {
        AIR = Blocks.CAVE_AIR.defaultBlockState();
    }
}

