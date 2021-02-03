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
        if (worldGenLevel.getFluidState(blockPos.offset(0, j / 3, 0)).isSource()) {
            return false;
        } else {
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

            int q;
            int r;
            for(q = 0; q < k; ++q) {
                r = geodeConfiguration.minOuterWallDistance + random.nextInt(geodeConfiguration.maxOuterWallDistance - geodeConfiguration.minOuterWallDistance);
                int o = geodeConfiguration.minOuterWallDistance + random.nextInt(geodeConfiguration.maxOuterWallDistance - geodeConfiguration.minOuterWallDistance);
                int p = geodeConfiguration.minOuterWallDistance + random.nextInt(geodeConfiguration.maxOuterWallDistance - geodeConfiguration.minOuterWallDistance);
                list.add(Pair.of(blockPos.offset(r, o, p), geodeConfiguration.minPointOffset + random.nextInt(geodeConfiguration.maxPointOffset - geodeConfiguration.minPointOffset)));
            }

            if (bl) {
                q = random.nextInt(4);
                r = k * 2 + 1;
                if (q == 0) {
                    list2.add(blockPos.offset(r, 7, 0));
                    list2.add(blockPos.offset(r, 5, 0));
                    list2.add(blockPos.offset(r, 1, 0));
                } else if (q == 1) {
                    list2.add(blockPos.offset(0, 7, r));
                    list2.add(blockPos.offset(0, 5, r));
                    list2.add(blockPos.offset(0, 1, r));
                } else if (q == 2) {
                    list2.add(blockPos.offset(r, 7, r));
                    list2.add(blockPos.offset(r, 5, r));
                    list2.add(blockPos.offset(r, 1, r));
                } else {
                    list2.add(blockPos.offset(0, 7, 0));
                    list2.add(blockPos.offset(0, 5, 0));
                    list2.add(blockPos.offset(0, 1, 0));
                }
            }

            List<BlockPos> list3 = Lists.newArrayList();
            Iterator var41 = BlockPos.betweenClosed(blockPos.offset(i, i, i), blockPos.offset(j, j, j)).iterator();

            while(true) {
                while(true) {
                    double t;
                    double u;
                    BlockPos blockPos2;
                    do {
                        if (!var41.hasNext()) {
                            List<BlockState> list4 = geodeBlockSettings.innerPlacements;
                            Iterator var44 = list3.iterator();

                            while(true) {
                                while(var44.hasNext()) {
                                    BlockPos blockPos4 = (BlockPos)var44.next();
                                    BlockState blockState = (BlockState)list4.get(random.nextInt(list4.size()));
                                    Direction[] var47 = DIRECTIONS;
                                    int var35 = var47.length;

                                    for(int var48 = 0; var48 < var35; ++var48) {
                                        Direction direction = var47[var48];
                                        if (blockState.hasProperty(BlockStateProperties.FACING)) {
                                            blockState = (BlockState)blockState.setValue(BlockStateProperties.FACING, direction);
                                        }

                                        BlockPos blockPos5 = blockPos4.relative(direction);
                                        BlockState blockState2 = worldGenLevel.getBlockState(blockPos5);
                                        if (blockState.hasProperty(BlockStateProperties.WATERLOGGED)) {
                                            blockState = (BlockState)blockState.setValue(BlockStateProperties.WATERLOGGED, blockState2.getFluidState().isSource());
                                        }

                                        if (BuddingAmethystBlock.canClusterGrowAtState(blockState2)) {
                                            worldGenLevel.setBlock(blockPos5, blockState, 2);
                                            break;
                                        }
                                    }
                                }

                                return true;
                            }
                        }

                        blockPos2 = (BlockPos)var41.next();
                        double s = normalNoise.getValue((double)blockPos2.getX(), (double)blockPos2.getY(), (double)blockPos2.getZ()) * geodeConfiguration.noiseMultiplier;
                        t = 0.0;
                        u = 0.0;

                        Iterator var38;
                        Pair pair;
                        for(var38 = list.iterator(); var38.hasNext(); t += Mth.fastInvSqrt(blockPos2.distSqr((Vec3i)pair.getFirst()) + (double)(Integer)pair.getSecond()) + s) {
                            pair = (Pair)var38.next();
                        }

                        BlockPos blockPos3;
                        for(var38 = list2.iterator(); var38.hasNext(); u += Mth.fastInvSqrt(blockPos2.distSqr(blockPos3) + (double)geodeCrackSettings.crackPointOffset) + s) {
                            blockPos3 = (BlockPos)var38.next();
                        }
                    } while(t < h);

                    if (bl && u >= l && t < e) {
                        if (worldGenLevel.getFluidState(blockPos2).isEmpty()) {
                            worldGenLevel.setBlock(blockPos2, Blocks.AIR.defaultBlockState(), 2);
                        }
                    } else if (t >= e) {
                        worldGenLevel.setBlock(blockPos2, geodeBlockSettings.fillingProvider.getState(random, blockPos2), 2);
                    } else if (t >= f) {
                        boolean bl2 = (double)random.nextFloat() < geodeConfiguration.useAlternateLayer0Chance;
                        if (bl2) {
                            worldGenLevel.setBlock(blockPos2, geodeBlockSettings.alternateInnerLayerProvider.getState(random, blockPos2), 2);
                        } else {
                            worldGenLevel.setBlock(blockPos2, geodeBlockSettings.innerLayerProvider.getState(random, blockPos2), 2);
                        }

                        if ((!geodeConfiguration.placementsRequireLayer0Alternate || bl2) && (double)random.nextFloat() < geodeConfiguration.usePotentialPlacementsChance) {
                            list3.add(blockPos2.immutable());
                        }
                    } else if (t >= g) {
                        worldGenLevel.setBlock(blockPos2, geodeBlockSettings.middleLayerProvider.getState(random, blockPos2), 2);
                    } else if (t >= h) {
                        worldGenLevel.setBlock(blockPos2, geodeBlockSettings.outerLayerProvider.getState(random, blockPos2), 2);
                    }
                }
            }
        }
    }
}

