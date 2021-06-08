package net.minecraft.world.level.levelgen.feature;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalInt;
import java.util.Random;
import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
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

    public static boolean isFree(LevelSimulatedReader reader, BlockPos pos) {
        return validTreePos(reader, pos) || reader.isStateAtPosition(pos, blockState -> blockState.is(BlockTags.LOGS));
    }

    private static boolean isVine(LevelSimulatedReader reader, BlockPos pos) {
        return reader.isStateAtPosition(pos, blockState -> blockState.is(Blocks.VINE));
    }

    private static boolean isBlockWater(LevelSimulatedReader reader, BlockPos pos) {
        return reader.isStateAtPosition(pos, blockState -> blockState.is(Blocks.WATER));
    }

    public static boolean isAirOrLeaves(LevelSimulatedReader reader, BlockPos pos) {
        return reader.isStateAtPosition(pos, blockState -> blockState.isAir() || blockState.is(BlockTags.LEAVES));
    }

    private static boolean isReplaceablePlant(LevelSimulatedReader reader, BlockPos pos) {
        return reader.isStateAtPosition(pos, blockState -> {
            Material material = blockState.getMaterial();
            return material == Material.REPLACEABLE_PLANT;
        });
    }

    private static void setBlockKnownShape(LevelWriter writer, BlockPos pos, BlockState state) {
        writer.setBlock(pos, state, 19);
    }

    public static boolean validTreePos(LevelSimulatedReader reader, BlockPos pos) {
        return isAirOrLeaves(reader, pos) || isReplaceablePlant(reader, pos) || isBlockWater(reader, pos);
    }

    private boolean doPlace(
        WorldGenLevel level,
        Random random,
        BlockPos pos,
        BiConsumer<BlockPos, BlockState> biConsumer,
        BiConsumer<BlockPos, BlockState> biConsumer2,
        TreeConfiguration config
    ) {
        int i = config.trunkPlacer.getTreeHeight(random);
        int j = config.foliagePlacer.foliageHeight(random, i, config);
        int k = i - j;
        int l = config.foliagePlacer.foliageRadius(random, k);
        if (pos.getY() < level.getMinBuildHeight() + 1 || pos.getY() + i + 1 > level.getMaxBuildHeight()) {
            return false;
        } else if (!config.saplingProvider.getState(random, pos).canSurvive(level, pos)) {
            return false;
        } else {
            OptionalInt optionalInt = config.minimumSize.minClippedHeight();
            int m = this.getMaxFreeTreeHeight(level, i, pos, config);
            if (m >= i || optionalInt.isPresent() && m >= optionalInt.getAsInt()) {
                List<FoliagePlacer.FoliageAttachment> list = config.trunkPlacer.placeTrunk(level, biConsumer, random, m, pos, config);
                list.forEach(foliageAttachment -> config.foliagePlacer.createFoliage(level, biConsumer2, random, config, m, foliageAttachment, j, l));
                return true;
            } else {
                return false;
            }
        }
    }

    private int getMaxFreeTreeHeight(LevelSimulatedReader reader, int trunkHeight, BlockPos topPosition, TreeConfiguration config) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int i = 0; i <= trunkHeight + 1; i++) {
            int j = config.minimumSize.getSizeAtHeight(trunkHeight, i);

            for (int k = -j; k <= j; k++) {
                for (int l = -j; l <= j; l++) {
                    mutableBlockPos.setWithOffset(topPosition, k, i, l);
                    if (!isFree(reader, mutableBlockPos) || !config.ignoreVines && isVine(reader, mutableBlockPos)) {
                        return i - 2;
                    }
                }
            }
        }

        return trunkHeight;
    }

    @Override
    protected void setBlock(LevelWriter level, BlockPos pos, BlockState state) {
        setBlockKnownShape(level, pos, state);
    }

    @Override
    public final boolean place(FeaturePlaceContext<TreeConfiguration> featurePlaceContext) {
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        Random random = featurePlaceContext.random();
        BlockPos blockPos = featurePlaceContext.origin();
        TreeConfiguration treeConfiguration = featurePlaceContext.config();
        Set<BlockPos> set = Sets.newHashSet();
        Set<BlockPos> set2 = Sets.newHashSet();
        Set<BlockPos> set3 = Sets.newHashSet();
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
        boolean bl = this.doPlace(worldGenLevel, random, blockPos, biConsumer, biConsumer2, treeConfiguration);
        if (bl && (!set.isEmpty() || !set2.isEmpty())) {
            if (!treeConfiguration.decorators.isEmpty()) {
                List<BlockPos> list = Lists.newArrayList(set);
                List<BlockPos> list2 = Lists.newArrayList(set2);
                list.sort(Comparator.comparingInt(Vec3i::getY));
                list2.sort(Comparator.comparingInt(Vec3i::getY));
                treeConfiguration.decorators.forEach(treeDecorator -> treeDecorator.place(worldGenLevel, biConsumer3, random, list, list2));
            }

            return BoundingBox.encapsulatingPositions(Iterables.concat(set, set2, set3)).map(boundingBox -> {
                DiscreteVoxelShape discreteVoxelShape = updateLeaves(worldGenLevel, boundingBox, set, set3);
                StructureTemplate.updateShapeAtEdge(worldGenLevel, 3, discreteVoxelShape, boundingBox.minX(), boundingBox.minY(), boundingBox.minZ());
                return true;
            }).orElse(false);
        } else {
            return false;
        }
    }

    private static DiscreteVoxelShape updateLeaves(LevelAccessor level, BoundingBox boundingBox, Set<BlockPos> logPositions, Set<BlockPos> foliagePositions) {
        List<Set<BlockPos>> list = Lists.newArrayList();
        DiscreteVoxelShape discreteVoxelShape = new BitSetDiscreteVoxelShape(boundingBox.getXSpan(), boundingBox.getYSpan(), boundingBox.getZSpan());
        int i = 6;

        for (int j = 0; j < 6; j++) {
            list.add(Sets.newHashSet());
        }

        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (BlockPos blockPos : Lists.newArrayList(foliagePositions)) {
            if (boundingBox.isInside(blockPos)) {
                discreteVoxelShape.fill(blockPos.getX() - boundingBox.minX(), blockPos.getY() - boundingBox.minY(), blockPos.getZ() - boundingBox.minZ());
            }
        }

        for (BlockPos blockPos2 : Lists.newArrayList(logPositions)) {
            if (boundingBox.isInside(blockPos2)) {
                discreteVoxelShape.fill(blockPos2.getX() - boundingBox.minX(), blockPos2.getY() - boundingBox.minY(), blockPos2.getZ() - boundingBox.minZ());
            }

            for (Direction direction : Direction.values()) {
                mutableBlockPos.setWithOffset(blockPos2, direction);
                if (!logPositions.contains(mutableBlockPos)) {
                    BlockState blockState = level.getBlockState(mutableBlockPos);
                    if (blockState.hasProperty(BlockStateProperties.DISTANCE)) {
                        list.get(0).add(mutableBlockPos.immutable());
                        setBlockKnownShape(level, mutableBlockPos, blockState.setValue(BlockStateProperties.DISTANCE, 1));
                        if (boundingBox.isInside(mutableBlockPos)) {
                            discreteVoxelShape.fill(
                                mutableBlockPos.getX() - boundingBox.minX(),
                                mutableBlockPos.getY() - boundingBox.minY(),
                                mutableBlockPos.getZ() - boundingBox.minZ()
                            );
                        }
                    }
                }
            }
        }

        for (int k = 1; k < 6; k++) {
            Set<BlockPos> set = list.get(k - 1);
            Set<BlockPos> set2 = list.get(k);

            for (BlockPos blockPos3 : set) {
                if (boundingBox.isInside(blockPos3)) {
                    discreteVoxelShape.fill(blockPos3.getX() - boundingBox.minX(), blockPos3.getY() - boundingBox.minY(), blockPos3.getZ() - boundingBox.minZ());
                }

                for (Direction direction2 : Direction.values()) {
                    mutableBlockPos.setWithOffset(blockPos3, direction2);
                    if (!set.contains(mutableBlockPos) && !set2.contains(mutableBlockPos)) {
                        BlockState blockState2 = level.getBlockState(mutableBlockPos);
                        if (blockState2.hasProperty(BlockStateProperties.DISTANCE)) {
                            int l = blockState2.getValue(BlockStateProperties.DISTANCE);
                            if (l > k + 1) {
                                BlockState blockState3 = blockState2.setValue(BlockStateProperties.DISTANCE, k + 1);
                                setBlockKnownShape(level, mutableBlockPos, blockState3);
                                if (boundingBox.isInside(mutableBlockPos)) {
                                    discreteVoxelShape.fill(
                                        mutableBlockPos.getX() - boundingBox.minX(),
                                        mutableBlockPos.getY() - boundingBox.minY(),
                                        mutableBlockPos.getZ() - boundingBox.minZ()
                                    );
                                }

                                set2.add(mutableBlockPos.immutable());
                            }
                        }
                    }
                }
            }
        }

        return discreteVoxelShape;
    }
}

