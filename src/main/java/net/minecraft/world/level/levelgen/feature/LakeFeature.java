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
import net.minecraft.world.level.levelgen.BaseStoneSource;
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

                int eb;
                for(eb = 0; eb < i; ++eb) {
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

                int cb;
                int bb;
                for(eb = 0; eb < 16; ++eb) {
                    for(bb = 0; bb < 16; ++bb) {
                        for(cb = 0; cb < 8; ++cb) {
                            boolean bl = !bls[(eb * 16 + bb) * 8 + cb] && (eb < 15 && bls[((eb + 1) * 16 + bb) * 8 + cb] || eb > 0 && bls[((eb - 1) * 16 + bb) * 8 + cb] || bb < 15 && bls[(eb * 16 + bb + 1) * 8 + cb] || bb > 0 && bls[(eb * 16 + (bb - 1)) * 8 + cb] || cb < 7 && bls[(eb * 16 + bb) * 8 + cb + 1] || cb > 0 && bls[(eb * 16 + bb) * 8 + (cb - 1)]);
                            if (bl) {
                                Material material = worldGenLevel.getBlockState(blockPos.offset(eb, cb, bb)).getMaterial();
                                if (cb >= 4 && material.isLiquid()) {
                                    return false;
                                }

                                if (cb < 4 && !material.isSolid() && worldGenLevel.getBlockState(blockPos.offset(eb, cb, bb)) != blockStateConfiguration.state) {
                                    return false;
                                }
                            }
                        }
                    }
                }

                BlockPos blockPos7;
                boolean bl3;
                BlockPos blockPos5;
                for(eb = 0; eb < 16; ++eb) {
                    for(bb = 0; bb < 16; ++bb) {
                        for(cb = 0; cb < 8; ++cb) {
                            if (bls[(eb * 16 + bb) * 8 + cb]) {
                                blockPos7 = blockPos.offset(eb, cb, bb);
                                bl3 = cb >= 4;
                                worldGenLevel.setBlock(blockPos7, bl3 ? AIR : blockStateConfiguration.state, 2);
                                if (bl3) {
                                    worldGenLevel.getBlockTicks().scheduleTick(blockPos7, AIR.getBlock(), 0);
                                    blockPos5 = blockPos7.above();
                                    this.tryScheduleBlockTick(worldGenLevel, blockPos5, worldGenLevel.getBlockState(blockPos5));
                                }
                            }
                        }
                    }
                }

                for(eb = 0; eb < 16; ++eb) {
                    for(bb = 0; bb < 16; ++bb) {
                        for(cb = 4; cb < 8; ++cb) {
                            if (bls[(eb * 16 + bb) * 8 + cb]) {
                                blockPos7 = blockPos.offset(eb, cb - 1, bb);
                                if (isDirt(worldGenLevel.getBlockState(blockPos7)) && worldGenLevel.getBrightness(LightLayer.SKY, blockPos.offset(eb, cb, bb)) > 0) {
                                    Biome biome = worldGenLevel.getBiome(blockPos7);
                                    if (biome.getGenerationSettings().getSurfaceBuilderConfig().getTopMaterial().is(Blocks.MYCELIUM)) {
                                        worldGenLevel.setBlock(blockPos7, Blocks.MYCELIUM.defaultBlockState(), 2);
                                    } else {
                                        worldGenLevel.setBlock(blockPos7, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                                    }
                                }
                            }
                        }
                    }
                }

                if (blockStateConfiguration.state.getMaterial() == Material.LAVA) {
                    BaseStoneSource baseStoneSource = featurePlaceContext.chunkGenerator().getBaseStoneSource();

                    for(bb = 0; bb < 16; ++bb) {
                        for(cb = 0; cb < 16; ++cb) {
                            for(int db = 0; db < 8; ++db) {
                                bl3 = !bls[(bb * 16 + cb) * 8 + db] && (bb < 15 && bls[((bb + 1) * 16 + cb) * 8 + db] || bb > 0 && bls[((bb - 1) * 16 + cb) * 8 + db] || cb < 15 && bls[(bb * 16 + cb + 1) * 8 + db] || cb > 0 && bls[(bb * 16 + (cb - 1)) * 8 + db] || db < 7 && bls[(bb * 16 + cb) * 8 + db + 1] || db > 0 && bls[(bb * 16 + cb) * 8 + (db - 1)]);
                                if (bl3 && (db < 4 || random.nextInt(2) != 0) && worldGenLevel.getBlockState(blockPos.offset(bb, db, cb)).getMaterial().isSolid()) {
                                    blockPos5 = blockPos.offset(bb, db, cb);
                                    worldGenLevel.setBlock(blockPos5, baseStoneSource.getBaseBlock(blockPos5), 2);
                                    BlockPos blockPos6 = blockPos5.above();
                                    this.tryScheduleBlockTick(worldGenLevel, blockPos6, worldGenLevel.getBlockState(blockPos6));
                                }
                            }
                        }
                    }
                }

                if (blockStateConfiguration.state.getMaterial() == Material.WATER) {
                    for(eb = 0; eb < 16; ++eb) {
                        for(bb = 0; bb < 16; ++bb) {
                            int gb = true;
                            blockPos7 = blockPos.offset(eb, 4, bb);
                            if (worldGenLevel.getBiome(blockPos7).shouldFreeze(worldGenLevel, blockPos7, false)) {
                                worldGenLevel.setBlock(blockPos7, Blocks.ICE.defaultBlockState(), 2);
                            }
                        }
                    }
                }

                return true;
            }
        }
    }

    private void tryScheduleBlockTick(WorldGenLevel worldGenLevel, BlockPos blockPos, BlockState blockState) {
        if (!blockState.isAir()) {
            worldGenLevel.getBlockTicks().scheduleTick(blockPos, blockState.getBlock(), 0);
        }

    }

    static {
        AIR = Blocks.CAVE_AIR.defaultBlockState();
    }
}

