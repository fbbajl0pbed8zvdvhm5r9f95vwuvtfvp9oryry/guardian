package net.minecraft.world.level.levelgen.feature;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalInt;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelSimulatedRW;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;

public class TreeFeature extends Feature<TreeConfiguration> {
    public TreeFeature(Codec<TreeConfiguration> codec) {
        super(codec);
    }

    public static boolean isFree(LevelSimulatedReader level, BlockPos pos) {
        return validTreePos(level, pos) || level.isStateAtPosition(pos, state -> state.is(BlockTags.LOGS));
    }

    private static boolean isVine(LevelSimulatedReader level, BlockPos pos) {
        return level.isStateAtPosition(pos, state -> state.is(Blocks.VINE));
    }

    private static boolean isBlockWater(LevelSimulatedReader level, BlockPos pos) {
        return level.isStateAtPosition(pos, state -> state.is(Blocks.WATER));
    }

    public static boolean isAirOrLeaves(LevelSimulatedReader level, BlockPos pos) {
        return level.isStateAtPosition(pos, state -> state.isAir() || state.is(BlockTags.LEAVES));
    }

    private static boolean isGrassOrDirtOrFarmland(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, blockState -> {
            Block block = blockState.getBlock();
            return isDirt(block) || block == Blocks.FARMLAND;
        });
    }

    private static boolean isReplaceablePlant(LevelSimulatedReader level, BlockPos pos) {
        return level.isStateAtPosition(pos, blockState -> {
            Material material = blockState.getMaterial();
            return material == Material.REPLACEABLE_PLANT;
        });
    }

    public static void setBlockKnownShape(LevelWriter level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 19);
    }

    public static boolean validTreePos(LevelSimulatedReader level, BlockPos pos) {
        return isAirOrLeaves(level, pos) || isReplaceablePlant(level, pos) || isBlockWater(level, pos);
    }

    private boolean doPlace(
        LevelSimulatedRW levelSimulatedRW,
        Random random,
        BlockPos blockPos,
        Set<BlockPos> set,
        Set<BlockPos> set2,
        BoundingBox boundingBox,
        TreeConfiguration treeConfiguration
    ) {
        int i = treeConfiguration.trunkPlacer.getTreeHeight(random);
        int j = treeConfiguration.foliagePlacer.foliageHeight(random, i, treeConfiguration);
        int k = i - j;
        int l = treeConfiguration.foliagePlacer.foliageRadius(random, k);
        BlockPos blockPos2;
        if (!treeConfiguration.fromSapling) {
            int m = levelSimulatedRW.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, blockPos).getY();
            int n = levelSimulatedRW.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, blockPos).getY();
            if (n - m > treeConfiguration.maxWaterDepth) {
                return false;
            }

            int o;
            if (treeConfiguration.heightmap == Heightmap.Types.OCEAN_FLOOR) {
                o = m;
            } else if (treeConfiguration.heightmap == Heightmap.Types.WORLD_SURFACE) {
                o = n;
            } else {
                o = levelSimulatedRW.getHeightmapPos(treeConfiguration.heightmap, blockPos).getY();
            }

            blockPos2 = new BlockPos(blockPos.getX(), o, blockPos.getZ());
        } else {
            blockPos2 = blockPos;
        }

        if (blockPos2.getY() < 1 || blockPos2.getY() + i + 1 > 256) {
            return false;
        } else if (!isGrassOrDirtOrFarmland(levelSimulatedRW, blockPos2.below())) {
            return false;
        } else {
            OptionalInt optionalInt = treeConfiguration.minimumSize.minClippedHeight();
            int r = this.getMaxFreeTreeHeight(levelSimulatedRW, i, blockPos2, treeConfiguration);
            if (r >= i || optionalInt.isPresent() && r >= optionalInt.getAsInt()) {
                List<FoliagePlacer.FoliageAttachment> list = treeConfiguration.trunkPlacer
                    .placeTrunk(levelSimulatedRW, random, r, blockPos2, set, boundingBox, treeConfiguration);
                list.forEach(
                    foliageAttachment -> treeConfiguration.foliagePlacer
                        .createFoliage(levelSimulatedRW, random, treeConfiguration, r, foliageAttachment, j, l, set2, boundingBox)
                );
                return true;
            } else {
                return false;
            }
        }
    }

    private int getMaxFreeTreeHeight(LevelSimulatedReader level, int trunkHeight, BlockPos topPosition, TreeConfiguration config) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int i = 0; i <= trunkHeight + 1; i++) {
            int j = config.minimumSize.getSizeAtHeight(trunkHeight, i);

            for (int k = -j; k <= j; k++) {
                for (int l = -j; l <= j; l++) {
                    mutableBlockPos.setWithOffset(topPosition, k, i, l);
                    if (!isFree(level, mutableBlockPos) || !config.ignoreVines && isVine(level, mutableBlockPos)) {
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

    public final boolean place(
        WorldGenLevel worldGenLevel, ChunkGenerator chunkGenerator, Random random, BlockPos blockPos, TreeConfiguration treeConfiguration
    ) {
        Set<BlockPos> set = Sets.newHashSet();
        Set<BlockPos> set2 = Sets.newHashSet();
        Set<BlockPos> set3 = Sets.newHashSet();
        BoundingBox boundingBox = BoundingBox.getUnknownBox();
        boolean bl = this.doPlace(worldGenLevel, random, blockPos, set, set2, boundingBox, treeConfiguration);
        if (boundingBox.x0 <= boundingBox.x1 && bl && !set.isEmpty()) {
            if (!treeConfiguration.decorators.isEmpty()) {
                List<BlockPos> list = Lists.newArrayList(set);
                List<BlockPos> list2 = Lists.newArrayList(set2);
                list.sort(Comparator.comparingInt(Vec3i::getY));
                list2.sort(Comparator.comparingInt(Vec3i::getY));
                treeConfiguration.decorators.forEach(treeDecorator -> treeDecorator.place(worldGenLevel, random, list, list2, set3, boundingBox));
            }

            DiscreteVoxelShape discreteVoxelShape = this.updateLeaves(worldGenLevel, boundingBox, set, set3);
            StructureTemplate.updateShapeAtEdge(worldGenLevel, 3, discreteVoxelShape, boundingBox.x0, boundingBox.y0, boundingBox.z0);
            return true;
        } else {
            return false;
        }
    }

    private DiscreteVoxelShape updateLeaves(LevelAccessor level, BoundingBox boundingBox, Set<BlockPos> logPositions, Set<BlockPos> foliagePositions) {
        List<Set<BlockPos>> list = Lists.newArrayList();
        DiscreteVoxelShape discreteVoxelShape = new BitSetDiscreteVoxelShape(boundingBox.getXSpan(), boundingBox.getYSpan(), boundingBox.getZSpan());
        int i = 6;

        for (int j = 0; j < 6; j++) {
            list.add(Sets.newHashSet());
        }

        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (BlockPos blockPos : Lists.newArrayList(foliagePositions)) {
            if (boundingBox.isInside(blockPos)) {
                discreteVoxelShape.setFull(blockPos.getX() - boundingBox.x0, blockPos.getY() - boundingBox.y0, blockPos.getZ() - boundingBox.z0, true, true);
            }
        }

        for (BlockPos blockPos2 : Lists.newArrayList(logPositions)) {
            if (boundingBox.isInside(blockPos2)) {
                discreteVoxelShape.setFull(blockPos2.getX() - boundingBox.x0, blockPos2.getY() - boundingBox.y0, blockPos2.getZ() - boundingBox.z0, true, true);
            }

            for (Direction direction : Direction.values()) {
                mutableBlockPos.setWithOffset(blockPos2, direction);
                if (!logPositions.contains(mutableBlockPos)) {
                    BlockState blockState = level.getBlockState(mutableBlockPos);
                    if (blockState.hasProperty(BlockStateProperties.DISTANCE)) {
                        list.get(0).add(mutableBlockPos.immutable());
                        setBlockKnownShape(level, mutableBlockPos, blockState.setValue(BlockStateProperties.DISTANCE, 1));
                        if (boundingBox.isInside(mutableBlockPos)) {
                            discreteVoxelShape.setFull(
                                mutableBlockPos.getX() - boundingBox.x0,
                                mutableBlockPos.getY() - boundingBox.y0,
                                mutableBlockPos.getZ() - boundingBox.z0,
                                true,
                                true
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
                    discreteVoxelShape.setFull(
                        blockPos3.getX() - boundingBox.x0, blockPos3.getY() - boundingBox.y0, blockPos3.getZ() - boundingBox.z0, true, true
                    );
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
                                    discreteVoxelShape.setFull(
                                        mutableBlockPos.getX() - boundingBox.x0,
                                        mutableBlockPos.getY() - boundingBox.y0,
                                        mutableBlockPos.getZ() - boundingBox.z0,
                                        true,
                                        true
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

