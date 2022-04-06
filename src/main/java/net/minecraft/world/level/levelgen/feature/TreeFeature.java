package net.minecraft.world.level.levelgen.feature;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacer;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;

public class TreeFeature extends Feature<TreeConfiguration> {
    private static final int BLOCK_UPDATE_FLAGS = 19;

    public TreeFeature(Codec<TreeConfiguration> codec) {
        super(codec);
    }

    private static boolean isVine(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            return blockState.is(Blocks.VINE);
        });
    }

    public static boolean isBlockWater(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            return blockState.is(Blocks.WATER);
        });
    }

    public static boolean isAirOrLeaves(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            return blockState.isAir() || blockState.is(BlockTags.LEAVES);
        });
    }

    private static boolean isReplaceablePlant(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            Material material = blockState.getMaterial();
            return material == Material.REPLACEABLE_PLANT || material == Material.REPLACEABLE_WATER_PLANT;
        });
    }

    private static void setBlockKnownShape(LevelWriter levelWriter, BlockPos blockPos, BlockState blockState) {
        levelWriter.setBlock(blockPos, blockState, 19);
    }

    public static boolean validTreePos(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return isAirOrLeaves(levelSimulatedReader, blockPos) || isReplaceablePlant(levelSimulatedReader, blockPos) || isBlockWater(levelSimulatedReader, blockPos);
    }

    private boolean doPlace(WorldGenLevel worldGenLevel, RandomSource randomSource, BlockPos blockPos, BiConsumer<BlockPos, BlockState> biConsumer, BiConsumer<BlockPos, BlockState> biConsumer2, BiConsumer<BlockPos, BlockState> biConsumer3, TreeConfiguration treeConfiguration) {
        int i = treeConfiguration.trunkPlacer.getTreeHeight(randomSource);
        int j = treeConfiguration.foliagePlacer.foliageHeight(randomSource, i, treeConfiguration);
        int k = i - j;
        int l = treeConfiguration.foliagePlacer.foliageRadius(randomSource, k);
        if (blockPos.getY() >= worldGenLevel.getMinBuildHeight() + 1 && blockPos.getY() + i + 1 <= worldGenLevel.getMaxBuildHeight()) {
            OptionalInt optionalInt = treeConfiguration.minimumSize.minClippedHeight();
            int m = this.getMaxFreeTreeHeight(worldGenLevel, i, blockPos, treeConfiguration);
            if (m < i && (!optionalInt.isPresent() || m < optionalInt.getAsInt())) {
                return false;
            } else {
                BlockPos blockPos2 = blockPos;
                if (treeConfiguration.rootPlacer.isPresent()) {
                    Optional<BlockPos> optional = ((RootPlacer)treeConfiguration.rootPlacer.get()).placeRoots(worldGenLevel, biConsumer, randomSource, blockPos, treeConfiguration);
                    if (optional.isEmpty()) {
                        return false;
                    }

                    blockPos2 = (BlockPos)optional.get();
                }

                List<FoliagePlacer.FoliageAttachment> list = treeConfiguration.trunkPlacer.placeTrunk(worldGenLevel, biConsumer2, randomSource, m, blockPos2, treeConfiguration);
                list.forEach((foliageAttachment) -> {
                    treeConfiguration.foliagePlacer.createFoliage(worldGenLevel, biConsumer3, randomSource, treeConfiguration, m, foliageAttachment, j, l);
                });
                return true;
            }
        } else {
            return false;
        }
    }

    private int getMaxFreeTreeHeight(LevelSimulatedReader levelSimulatedReader, int i, BlockPos blockPos, TreeConfiguration treeConfiguration) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for(int j = 0; j <= i + 1; ++j) {
            int k = treeConfiguration.minimumSize.getSizeAtHeight(i, j);

            for(int l = -k; l <= k; ++l) {
                for(int m = -k; m <= k; ++m) {
                    mutableBlockPos.setWithOffset(blockPos, l, j, m);
                    if (!treeConfiguration.trunkPlacer.isFree(levelSimulatedReader, mutableBlockPos) || !treeConfiguration.ignoreVines && isVine(levelSimulatedReader, mutableBlockPos)) {
                        return j - 2;
                    }
                }
            }
        }

        return i;
    }

    protected void setBlock(LevelWriter levelWriter, BlockPos blockPos, BlockState blockState) {
        setBlockKnownShape(levelWriter, blockPos, blockState);
    }

    public final boolean place(FeaturePlaceContext<TreeConfiguration> featurePlaceContext) {
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        RandomSource randomSource = featurePlaceContext.random();
        BlockPos blockPos = featurePlaceContext.origin();
        TreeConfiguration treeConfiguration = (TreeConfiguration)featurePlaceContext.config();
        Set<BlockPos> set = Sets.newHashSet();
        Set<BlockPos> set2 = Sets.newHashSet();
        Set<BlockPos> set3 = Sets.newHashSet();
        Set<BlockPos> set4 = Sets.newHashSet();
        BiConsumer<BlockPos, BlockState> biConsumer = (blockPosx, blockState) -> {
            set.add(blockPosx.immutable());
            worldGenLevel.setBlock(blockPosx, blockState, 19);
        };
        BiConsumer<BlockPos, BlockState> biConsumer2 = (blockPosx, blockState) -> {
            set2.add(blockPosx.immutable());
            worldGenLevel.setBlock(blockPosx, blockState, 19);
        };
        BiConsumer<BlockPos, BlockState> biConsumer3 = (blockPosx, blockState) -> {
            set3.add(blockPosx.immutable());
            worldGenLevel.setBlock(blockPosx, blockState, 19);
        };
        BiConsumer<BlockPos, BlockState> biConsumer4 = (blockPosx, blockState) -> {
            set4.add(blockPosx.immutable());
            worldGenLevel.setBlock(blockPosx, blockState, 19);
        };
        boolean bl = this.doPlace(worldGenLevel, randomSource, blockPos, biConsumer, biConsumer2, biConsumer3, treeConfiguration);
        if (bl && (!set2.isEmpty() || !set3.isEmpty())) {
            if (!treeConfiguration.decorators.isEmpty()) {
                List<BlockPos> list = Lists.newArrayList((Iterable)set);
                List<BlockPos> list2 = Lists.newArrayList((Iterable)set2);
                List<BlockPos> list3 = Lists.newArrayList((Iterable)set3);
                list2.sort(Comparator.comparingInt(Vec3i::getY));
                list3.sort(Comparator.comparingInt(Vec3i::getY));
                list.sort(Comparator.comparingInt(Vec3i::getY));
                treeConfiguration.decorators.forEach((treeDecorator) -> {
                    treeDecorator.place(worldGenLevel, biConsumer4, randomSource, list2, list3, list);
                });
            }

            return (Boolean)BoundingBox.encapsulatingPositions(Iterables.concat(set2, set3, set4)).map((boundingBox) -> {
                DiscreteVoxelShape discreteVoxelShape = updateLeaves(worldGenLevel, boundingBox, set2, set4);
                StructureTemplate.updateShapeAtEdge(worldGenLevel, 3, discreteVoxelShape, boundingBox.minX(), boundingBox.minY(), boundingBox.minZ());
                return true;
            }).orElse(false);
        } else {
            return false;
        }
    }

    private static DiscreteVoxelShape updateLeaves(LevelAccessor levelAccessor, BoundingBox boundingBox, Set<BlockPos> set, Set<BlockPos> set2) {
        List<Set<BlockPos>> list = Lists.newArrayList();
        DiscreteVoxelShape discreteVoxelShape = new BitSetDiscreteVoxelShape(boundingBox.getXSpan(), boundingBox.getYSpan(), boundingBox.getZSpan());
        int i = true;

        for(int j = 0; j < 6; ++j) {
            list.add(Sets.newHashSet());
        }

        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        Iterator var8 = Lists.newArrayList((Iterable)set2).iterator();

        BlockPos blockPos2;
        while(var8.hasNext()) {
            blockPos2 = (BlockPos)var8.next();
            if (boundingBox.isInside(blockPos2)) {
                discreteVoxelShape.fill(blockPos2.getX() - boundingBox.minX(), blockPos2.getY() - boundingBox.minY(), blockPos2.getZ() - boundingBox.minZ());
            }
        }

        var8 = Lists.newArrayList((Iterable)set).iterator();

        while(var8.hasNext()) {
            blockPos2 = (BlockPos)var8.next();
            if (boundingBox.isInside(blockPos2)) {
                discreteVoxelShape.fill(blockPos2.getX() - boundingBox.minX(), blockPos2.getY() - boundingBox.minY(), blockPos2.getZ() - boundingBox.minZ());
            }

            Direction[] var10 = Direction.values();
            int var11 = var10.length;

            for(int var12 = 0; var12 < var11; ++var12) {
                Direction direction = var10[var12];
                mutableBlockPos.setWithOffset(blockPos2, (Direction)direction);
                if (!set.contains(mutableBlockPos)) {
                    BlockState blockState = levelAccessor.getBlockState(mutableBlockPos);
                    if (blockState.hasProperty(BlockStateProperties.DISTANCE)) {
                        ((Set)list.get(0)).add(mutableBlockPos.immutable());
                        setBlockKnownShape(levelAccessor, mutableBlockPos, (BlockState)blockState.setValue(BlockStateProperties.DISTANCE, 1));
                        if (boundingBox.isInside(mutableBlockPos)) {
                            discreteVoxelShape.fill(mutableBlockPos.getX() - boundingBox.minX(), mutableBlockPos.getY() - boundingBox.minY(), mutableBlockPos.getZ() - boundingBox.minZ());
                        }
                    }
                }
            }
        }

        for(int k = 1; k < 6; ++k) {
            Set<BlockPos> set3 = (Set)list.get(k - 1);
            Set<BlockPos> set4 = (Set)list.get(k);
            Iterator var24 = set3.iterator();

            while(var24.hasNext()) {
                BlockPos blockPos3 = (BlockPos)var24.next();
                if (boundingBox.isInside(blockPos3)) {
                    discreteVoxelShape.fill(blockPos3.getX() - boundingBox.minX(), blockPos3.getY() - boundingBox.minY(), blockPos3.getZ() - boundingBox.minZ());
                }

                Direction[] var26 = Direction.values();
                int var27 = var26.length;

                for(int var15 = 0; var15 < var27; ++var15) {
                    Direction direction2 = var26[var15];
                    mutableBlockPos.setWithOffset(blockPos3, (Direction)direction2);
                    if (!set3.contains(mutableBlockPos) && !set4.contains(mutableBlockPos)) {
                        BlockState blockState2 = levelAccessor.getBlockState(mutableBlockPos);
                        if (blockState2.hasProperty(BlockStateProperties.DISTANCE)) {
                            int l = (Integer)blockState2.getValue(BlockStateProperties.DISTANCE);
                            if (l > k + 1) {
                                BlockState blockState3 = (BlockState)blockState2.setValue(BlockStateProperties.DISTANCE, k + 1);
                                setBlockKnownShape(levelAccessor, mutableBlockPos, blockState3);
                                if (boundingBox.isInside(mutableBlockPos)) {
                                    discreteVoxelShape.fill(mutableBlockPos.getX() - boundingBox.minX(), mutableBlockPos.getY() - boundingBox.minY(), mutableBlockPos.getZ() - boundingBox.minZ());
                                }

                                set4.add(mutableBlockPos.immutable());
                            }
                        }
                    }
                }
            }
        }

        return discreteVoxelShape;
    }
}

