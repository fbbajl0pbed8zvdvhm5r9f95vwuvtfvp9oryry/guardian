package net.minecraft.world.level.levelgen.feature;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BuddingAmethystBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.GeodeBlockSettings;
import net.minecraft.world.level.levelgen.GeodeCrackSettings;
import net.minecraft.world.level.levelgen.GeodeLayerSettings;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.configurations.GeodeConfiguration;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.material.FluidState;

public class GeodeFeature extends Feature<GeodeConfiguration> {
    private static final Direction[] DIRECTIONS = Direction.values();

    public GeodeFeature(Codec<GeodeConfiguration> codec) {
        super(codec);
    }

    public boolean place(FeaturePlaceContext<GeodeConfiguration> featurePlaceContext) {
        GeodeConfiguration geodeConfiguration = (GeodeConfiguration)featurePlaceContext.config();
        RandomSource randomSource = featurePlaceContext.random();
        BlockPos blockPos = featurePlaceContext.origin();
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        int i = geodeConfiguration.minGenOffset;
        int j = geodeConfiguration.maxGenOffset;
        List<Pair<BlockPos, Integer>> list = Lists.newLinkedList();
        int k = geodeConfiguration.distributionPoints.sample(randomSource);
        WorldgenRandom worldgenRandom = new WorldgenRandom(new LegacyRandomSource(worldGenLevel.getSeed()));
        NormalNoise normalNoise = NormalNoise.create(worldgenRandom, -4, 1.0);
        List<BlockPos> list2 = Lists.newLinkedList();
        double d = (double)k / (double)geodeConfiguration.outerWallDistance.getMaxValue();
        GeodeLayerSettings geodeLayerSettings = geodeConfiguration.geodeLayerSettings;
        GeodeBlockSettings geodeBlockSettings = geodeConfiguration.geodeBlockSettings;
        GeodeCrackSettings geodeCrackSettings = geodeConfiguration.geodeCrackSettings;
        double e = 1.0 / Math.sqrt(geodeLayerSettings.filling);
        double f = 1.0 / Math.sqrt(geodeLayerSettings.innerLayer + d);
        double g = 1.0 / Math.sqrt(geodeLayerSettings.middleLayer + d);
        double h = 1.0 / Math.sqrt(geodeLayerSettings.outerLayer + d);
        double l = 1.0 / Math.sqrt(geodeCrackSettings.baseCrackSize + randomSource.nextDouble() / 2.0 + (k > 3 ? d : 0.0));
        boolean bl = (double)randomSource.nextFloat() < geodeCrackSettings.generateCrackChance;
        int m = 0;

        int r;
        int s;
        BlockPos blockPos6;
        BlockState blockState2;
        for(r = 0; r < k; ++r) {
            s = geodeConfiguration.outerWallDistance.sample(randomSource);
            int p = geodeConfiguration.outerWallDistance.sample(randomSource);
            int q = geodeConfiguration.outerWallDistance.sample(randomSource);
            blockPos6 = blockPos.offset(s, p, q);
            blockState2 = worldGenLevel.getBlockState(blockPos6);
            if (blockState2.isAir() || blockState2.is(BlockTags.GEODE_INVALID_BLOCKS)) {
                ++m;
                if (m > geodeConfiguration.invalidBlocksThreshold) {
                    return false;
                }
            }

            list.add(Pair.of(blockPos6, geodeConfiguration.pointOffset.sample(randomSource)));
        }

        if (bl) {
            r = randomSource.nextInt(4);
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
        Predicate<BlockState> predicate = isReplaceable(geodeConfiguration.geodeBlockSettings.cannotReplace);
        Iterator var48 = BlockPos.betweenClosed(blockPos.offset(i, i, i), blockPos.offset(j, j, j)).iterator();

        while(true) {
            while(true) {
                double u;
                double v;
                BlockPos blockPos3;
                do {
                    if (!var48.hasNext()) {
                        List<BlockState> list4 = geodeBlockSettings.innerPlacements;
                        Iterator var51 = list3.iterator();

                        while(true) {
                            while(var51.hasNext()) {
                                blockPos6 = (BlockPos)var51.next();
                                blockState2 = (BlockState)Util.getRandom(list4, randomSource);
                                Direction[] var53 = DIRECTIONS;
                                int var37 = var53.length;

                                for(int var54 = 0; var54 < var37; ++var54) {
                                    Direction direction2 = var53[var54];
                                    if (blockState2.hasProperty(BlockStateProperties.FACING)) {
                                        blockState2 = (BlockState)blockState2.setValue(BlockStateProperties.FACING, direction2);
                                    }

                                    BlockPos blockPos7 = blockPos6.relative(direction2);
                                    BlockState blockState3 = worldGenLevel.getBlockState(blockPos7);
                                    if (blockState2.hasProperty(BlockStateProperties.WATERLOGGED)) {
                                        blockState2 = (BlockState)blockState2.setValue(BlockStateProperties.WATERLOGGED, blockState3.getFluidState().isSource());
                                    }

                                    if (BuddingAmethystBlock.canClusterGrowAtState(blockState3)) {
                                        this.safeSetBlock(worldGenLevel, blockPos7, blockState2, predicate);
                                        break;
                                    }
                                }
                            }

                            return true;
                        }
                    }

                    blockPos3 = (BlockPos)var48.next();
                    double t = normalNoise.getValue((double)blockPos3.getX(), (double)blockPos3.getY(), (double)blockPos3.getZ()) * geodeConfiguration.noiseMultiplier;
                    u = 0.0;
                    v = 0.0;

                    Iterator var40;
                    Pair pair;
                    for(var40 = list.iterator(); var40.hasNext(); u += Mth.fastInvSqrt(blockPos3.distSqr((Vec3i)pair.getFirst()) + (double)(Integer)pair.getSecond()) + t) {
                        pair = (Pair)var40.next();
                    }

                    BlockPos blockPos4;
                    for(var40 = list2.iterator(); var40.hasNext(); v += Mth.fastInvSqrt(blockPos3.distSqr(blockPos4) + (double)geodeCrackSettings.crackPointOffset) + t) {
                        blockPos4 = (BlockPos)var40.next();
                    }
                } while(u < h);

                if (bl && v >= l && u < e) {
                    this.safeSetBlock(worldGenLevel, blockPos3, Blocks.AIR.defaultBlockState(), predicate);
                    Direction[] var56 = DIRECTIONS;
                    int var59 = var56.length;

                    for(int var42 = 0; var42 < var59; ++var42) {
                        Direction direction = var56[var42];
                        BlockPos blockPos5 = blockPos3.relative(direction);
                        FluidState fluidState = worldGenLevel.getFluidState(blockPos5);
                        if (!fluidState.isEmpty()) {
                            worldGenLevel.scheduleTick(blockPos5, fluidState.getType(), 0);
                        }
                    }
                } else if (u >= e) {
                    this.safeSetBlock(worldGenLevel, blockPos3, geodeBlockSettings.fillingProvider.getState(randomSource, blockPos3), predicate);
                } else if (u >= f) {
                    boolean bl2 = (double)randomSource.nextFloat() < geodeConfiguration.useAlternateLayer0Chance;
                    if (bl2) {
                        this.safeSetBlock(worldGenLevel, blockPos3, geodeBlockSettings.alternateInnerLayerProvider.getState(randomSource, blockPos3), predicate);
                    } else {
                        this.safeSetBlock(worldGenLevel, blockPos3, geodeBlockSettings.innerLayerProvider.getState(randomSource, blockPos3), predicate);
                    }

                    if ((!geodeConfiguration.placementsRequireLayer0Alternate || bl2) && (double)randomSource.nextFloat() < geodeConfiguration.usePotentialPlacementsChance) {
                        list3.add(blockPos3.immutable());
                    }
                } else if (u >= g) {
                    this.safeSetBlock(worldGenLevel, blockPos3, geodeBlockSettings.middleLayerProvider.getState(randomSource, blockPos3), predicate);
                } else if (u >= h) {
                    this.safeSetBlock(worldGenLevel, blockPos3, geodeBlockSettings.outerLayerProvider.getState(randomSource, blockPos3), predicate);
                }
            }
        }
    }
}

