package net.minecraft.world.level.levelgen.feature;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BuddingAmethystBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.GeodeBlockSettings;
import net.minecraft.world.level.levelgen.GeodeCrackSettings;
import net.minecraft.world.level.levelgen.GeodeLayerSettings;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.configurations.GeodeConfiguration;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class GeodeFeature extends Feature<GeodeConfiguration> {
    private static final Direction[] DIRECTIONS = Direction.values();

    public GeodeFeature(Codec<GeodeConfiguration> codec) {
        super(codec);
    }

    public boolean place(FeaturePlaceContext<GeodeConfiguration> featurePlaceContext) {
        GeodeConfiguration geodeConfiguration = (GeodeConfiguration)featurePlaceContext.config();
        Random random = featurePlaceContext.random();
        BlockPos blockPos = featurePlaceContext.origin();
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        int i = geodeConfiguration.minGenOffset;
        int j = geodeConfiguration.maxGenOffset;
        List<Pair<BlockPos, Integer>> list = Lists.newLinkedList();
        int k = geodeConfiguration.minDistributionPoints + random.nextInt(geodeConfiguration.maxDistributionPoints - geodeConfiguration.minDistributionPoints);
        WorldgenRandom worldgenRandom = new WorldgenRandom(worldGenLevel.getSeed());
        NormalNoise normalNoise = NormalNoise.create(worldgenRandom, -4, (double[])(1.0));
        List<BlockPos> list2 = Lists.newLinkedList();
        double d = (double)k / (double)geodeConfiguration.maxOuterWallDistance;
        GeodeLayerSettings geodeLayerSettings = geodeConfiguration.geodeLayerSettings;
        GeodeBlockSettings geodeBlockSettings = geodeConfiguration.geodeBlockSettings;
        GeodeCrackSettings geodeCrackSettings = geodeConfiguration.geodeCrackSettings;
        double e = 1.0 / Math.sqrt(geodeLayerSettings.filling);
        double f = 1.0 / Math.sqrt(geodeLayerSettings.innerLayer + d);
        double g = 1.0 / Math.sqrt(geodeLayerSettings.middleLayer + d);
        double h = 1.0 / Math.sqrt(geodeLayerSettings.outerLayer + d);
        double l = 1.0 / Math.sqrt(geodeCrackSettings.baseCrackSize + random.nextDouble() / 2.0 + (k > 3 ? d : 0.0));
        boolean bl = (double)random.nextFloat() < geodeCrackSettings.generateCrackChance;
        int m = 0;

        int r;
        int s;
        for(r = 0; r < k; ++r) {
            s = geodeConfiguration.minOuterWallDistance + random.nextInt(geodeConfiguration.maxOuterWallDistance - geodeConfiguration.minOuterWallDistance);
            int p = geodeConfiguration.minOuterWallDistance + random.nextInt(geodeConfiguration.maxOuterWallDistance - geodeConfiguration.minOuterWallDistance);
            int q = geodeConfiguration.minOuterWallDistance + random.nextInt(geodeConfiguration.maxOuterWallDistance - geodeConfiguration.minOuterWallDistance);
            BlockPos blockPos2 = blockPos.offset(s, p, q);
            BlockState blockState = worldGenLevel.getBlockState(blockPos2);
            if (blockState.isAir() || blockState.is(Blocks.WATER) || blockState.is(Blocks.LAVA)) {
                ++m;
                if (m > geodeConfiguration.invalidBlocksThreshold) {
                    return false;
                }
            }

            list.add(Pair.of(blockPos2, geodeConfiguration.minPointOffset + random.nextInt(geodeConfiguration.maxPointOffset - geodeConfiguration.minPointOffset)));
        }

        if (bl) {
            r = random.nextInt(4);
            s = k * 2 + 1;
            if (r == 0) {
                list2.add(blockPos.offset(s, 7, 0));
                list2.add(blockPos.offset(s, 5, 0));
                list2.add(blockPos.offset(s, 1, 0));
            } else if (r == 1) {
                list2.add(blockPos.offset(0, 7, s));
                list2.add(blockPos.offset(0, 5, s));
                list2.add(blockPos.offset(0, 1, s));
            } else if (r == 2) {
                list2.add(blockPos.offset(s, 7, s));
                list2.add(blockPos.offset(s, 5, s));
                list2.add(blockPos.offset(s, 1, s));
            } else {
                list2.add(blockPos.offset(0, 7, 0));
                list2.add(blockPos.offset(0, 5, 0));
                list2.add(blockPos.offset(0, 1, 0));
            }
        }

        List<BlockPos> list3 = Lists.newArrayList();
        Iterator var42 = BlockPos.betweenClosed(blockPos.offset(i, i, i), blockPos.offset(j, j, j)).iterator();

        while(true) {
            while(true) {
                double v;
                BlockPos blockPos3;
                double u;
                do {
                    if (!var42.hasNext()) {
                        List<BlockState> list4 = geodeBlockSettings.innerPlacements;
                        Iterator var45 = list3.iterator();

                        while(true) {
                            while(var45.hasNext()) {
                                BlockPos blockPos5 = (BlockPos)var45.next();
                                BlockState blockState2 = (BlockState)list4.get(random.nextInt(list4.size()));
                                Direction[] var50 = DIRECTIONS;
                                int var36 = var50.length;

                                for(int var51 = 0; var51 < var36; ++var51) {
                                    Direction direction = var50[var51];
                                    if (blockState2.hasProperty(BlockStateProperties.FACING)) {
                                        blockState2 = (BlockState)blockState2.setValue(BlockStateProperties.FACING, direction);
                                    }

                                    BlockPos blockPos6 = blockPos5.relative(direction);
                                    BlockState blockState3 = worldGenLevel.getBlockState(blockPos6);
                                    if (blockState2.hasProperty(BlockStateProperties.WATERLOGGED)) {
                                        blockState2 = (BlockState)blockState2.setValue(BlockStateProperties.WATERLOGGED, blockState3.getFluidState().isSource());
                                    }

                                    if (BuddingAmethystBlock.canClusterGrowAtState(blockState3)) {
                                        worldGenLevel.setBlock(blockPos6, blockState2, 2);
                                        break;
                                    }
                                }
                            }

                            return true;
                        }
                    }

                    blockPos3 = (BlockPos)var42.next();
                    double t = normalNoise.getValue((double)blockPos3.getX(), (double)blockPos3.getY(), (double)blockPos3.getZ()) * geodeConfiguration.noiseMultiplier;
                    u = 0.0;
                    v = 0.0;

                    Iterator var39;
                    Pair pair;
                    for(var39 = list.iterator(); var39.hasNext(); u += Mth.fastInvSqrt(blockPos3.distSqr((Vec3i)pair.getFirst()) + (double)(Integer)pair.getSecond()) + t) {
                        pair = (Pair)var39.next();
                    }

                    BlockPos blockPos4;
                    for(var39 = list2.iterator(); var39.hasNext(); v += Mth.fastInvSqrt(blockPos3.distSqr(blockPos4) + (double)geodeCrackSettings.crackPointOffset) + t) {
                        blockPos4 = (BlockPos)var39.next();
                    }
                } while(u < h);

                if (bl && v >= l && u < e) {
                    if (worldGenLevel.getFluidState(blockPos3).isEmpty()) {
                        worldGenLevel.setBlock(blockPos3, Blocks.AIR.defaultBlockState(), 2);
                    }
                } else if (u >= e) {
                    worldGenLevel.setBlock(blockPos3, geodeBlockSettings.fillingProvider.getState(random, blockPos3), 2);
                } else if (u >= f) {
                    boolean bl2 = (double)random.nextFloat() < geodeConfiguration.useAlternateLayer0Chance;
                    if (bl2) {
                        worldGenLevel.setBlock(blockPos3, geodeBlockSettings.alternateInnerLayerProvider.getState(random, blockPos3), 2);
                    } else {
                        worldGenLevel.setBlock(blockPos3, geodeBlockSettings.innerLayerProvider.getState(random, blockPos3), 2);
                    }

                    if ((!geodeConfiguration.placementsRequireLayer0Alternate || bl2) && (double)random.nextFloat() < geodeConfiguration.usePotentialPlacementsChance) {
                        list3.add(blockPos3.immutable());
                    }
                } else if (u >= g) {
                    worldGenLevel.setBlock(blockPos3, geodeBlockSettings.middleLayerProvider.getState(random, blockPos3), 2);
                } else if (u >= h) {
                    worldGenLevel.setBlock(blockPos3, geodeBlockSettings.outerLayerProvider.getState(random, blockPos3), 2);
                }
            }
        }
    }
}

