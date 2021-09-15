package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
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
            if (worldGenLevel.startsForFeature(SectionPos.of(blockPos), StructureFeature.VILLAGE).findAny().isPresent()) {
                return false;
            } else {
                boolean[] bls = new boolean[2048];
                int i = random.nextInt(4) + 4;

                int y;
                for(y = 0; y < i; ++y) {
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

                int ab;
                int z;
                for(y = 0; y < 16; ++y) {
                    for(z = 0; z < 16; ++z) {
                        for(ab = 0; ab < 8; ++ab) {
                            boolean bl = !bls[(y * 16 + z) * 8 + ab] && (y < 15 && bls[((y + 1) * 16 + z) * 8 + ab] || y > 0 && bls[((y - 1) * 16 + z) * 8 + ab] || z < 15 && bls[(y * 16 + z + 1) * 8 + ab] || z > 0 && bls[(y * 16 + (z - 1)) * 8 + ab] || ab < 7 && bls[(y * 16 + z) * 8 + ab + 1] || ab > 0 && bls[(y * 16 + z) * 8 + (ab - 1)]);
                            if (bl) {
                                Material material = worldGenLevel.getBlockState(blockPos.offset(y, ab, z)).getMaterial();
                                if (ab >= 4 && material.isLiquid()) {
                                    return false;
                                }

                                if (ab < 4 && !material.isSolid() && worldGenLevel.getBlockState(blockPos.offset(y, ab, z)) != blockStateConfiguration.state) {
                                    return false;
                                }
                            }
                        }
                    }
                }

                BlockPos blockPos3;
                for(y = 0; y < 16; ++y) {
                    for(z = 0; z < 16; ++z) {
                        for(ab = 0; ab < 8; ++ab) {
                            if (bls[(y * 16 + z) * 8 + ab]) {
                                blockPos3 = blockPos.offset(y, ab, z);
                                boolean bl2 = ab >= 4;
                                worldGenLevel.setBlock(blockPos3, bl2 ? AIR : blockStateConfiguration.state, 2);
                                if (bl2) {
                                    worldGenLevel.getBlockTicks().scheduleTick(blockPos3, AIR.getBlock(), 0);
                                    this.markAboveForPostProcessing(worldGenLevel, blockPos3);
                                }
                            }
                        }
                    }
                }

                for(y = 0; y < 16; ++y) {
                    for(z = 0; z < 16; ++z) {
                        for(ab = 4; ab < 8; ++ab) {
                            if (bls[(y * 16 + z) * 8 + ab]) {
                                blockPos3 = blockPos.offset(y, ab - 1, z);
                                if (isDirt(worldGenLevel.getBlockState(blockPos3)) && worldGenLevel.getBrightness(LightLayer.SKY, blockPos.offset(y, ab, z)) > 0) {
                                    Biome biome = worldGenLevel.getBiome(blockPos3);
                                    if (biome.getGenerationSettings().getSurfaceBuilderConfig().getTopMaterial().is(Blocks.MYCELIUM)) {
                                        worldGenLevel.setBlock(blockPos3, Blocks.MYCELIUM.defaultBlockState(), 2);
                                    } else {
                                        worldGenLevel.setBlock(blockPos3, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                                    }
                                }
                            }
                        }
                    }
                }

                if (blockStateConfiguration.state.getMaterial() == Material.WATER) {
                    for(y = 0; y < 16; ++y) {
                        for(z = 0; z < 16; ++z) {
                            int db = true;
                            blockPos3 = blockPos.offset(y, 4, z);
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

