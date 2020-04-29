package net.minecraft.world.level.levelgen.feature;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.datafixers.Dynamic;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.OptionalInt;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelSimulatedRW;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.ChunkGeneratorSettings;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;

public class TreeFeature extends Feature<TreeConfiguration> {
    public TreeFeature(Function<Dynamic<?>, ? extends TreeConfiguration> function) {
        super(function);
    }

    public static boolean isFree(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            Block block = blockState.getBlock();
            return blockState.isAir() || blockState.is(BlockTags.LEAVES) || isDirt(block) || blockState.is(BlockTags.LOGS) || blockState.is(BlockTags.SAPLINGS) || blockState.is(Blocks.VINE) || blockState.is(Blocks.WATER);
        });
    }

    private static boolean isVine(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            return blockState.is(Blocks.VINE);
        });
    }

    private static boolean isBlockWater(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            return blockState.is(Blocks.WATER);
        });
    }

    public static boolean isAirOrLeaves(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            return blockState.isAir() || blockState.is(BlockTags.LEAVES);
        });
    }

    private static boolean isGrassOrDirtOrFarmland(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            Block block = blockState.getBlock();
            return isDirt(block) || block == Blocks.FARMLAND;
        });
    }

    private static boolean isReplaceablePlant(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            Material material = blockState.getMaterial();
            return material == Material.REPLACEABLE_PLANT;
        });
    }

    public static void setBlockKnownShape(LevelWriter levelWriter, BlockPos blockPos, BlockState blockState) {
        levelWriter.setBlock(blockPos, blockState, 19);
    }

    public static boolean validTreePos(LevelSimulatedRW levelSimulatedRW, BlockPos blockPos) {
        return isAirOrLeaves(levelSimulatedRW, blockPos) || isReplaceablePlant(levelSimulatedRW, blockPos) || isBlockWater(levelSimulatedRW, blockPos);
    }

    private boolean doPlace(LevelSimulatedRW levelSimulatedRW, Random random, BlockPos blockPos, Set<BlockPos> set, Set<BlockPos> set2, BoundingBox boundingBox, TreeConfiguration treeConfiguration) {
        int i = treeConfiguration.trunkPlacer.getTreeHeight(random);
        int j = treeConfiguration.foliagePlacer.foliageHeight(random, i, treeConfiguration);
        int k = i - j;
        int l = treeConfiguration.foliagePlacer.foliageRadius(random, k);
        BlockPos blockPos3;
        int r;
        if (!treeConfiguration.fromSapling) {
            int m = levelSimulatedRW.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, blockPos).getY();
            int n = levelSimulatedRW.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, blockPos).getY();
            if (n - m > treeConfiguration.maxWaterDepth) {
                return false;
            }

            if (treeConfiguration.heightmap == Heightmap.Types.OCEAN_FLOOR) {
                r = m;
            } else if (treeConfiguration.heightmap == Heightmap.Types.WORLD_SURFACE) {
                r = n;
            } else {
                r = levelSimulatedRW.getHeightmapPos(treeConfiguration.heightmap, blockPos).getY();
            }

            blockPos3 = new BlockPos(blockPos.getX(), r, blockPos.getZ());
        } else {
            blockPos3 = blockPos;
        }

        if (blockPos3.getY() >= 1 && blockPos3.getY() + i + 1 <= 256) {
            if (!isGrassOrDirtOrFarmland(levelSimulatedRW, blockPos3.below())) {
                return false;
            } else {
                BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
                OptionalInt optionalInt = treeConfiguration.minimumSize.minClippedHeight();
                r = i;

                for(int s = 0; s <= i + 1; ++s) {
                    int t = treeConfiguration.minimumSize.getSizeAtHeight(i, s);

                    for(int u = -t; u <= t; ++u) {
                        for(int v = -t; v <= t; ++v) {
                            mutableBlockPos.setWithOffset(blockPos3, u, s, v);
                            if (!isFree(levelSimulatedRW, mutableBlockPos) || !treeConfiguration.ignoreVines && isVine(levelSimulatedRW, mutableBlockPos)) {
                                if (!optionalInt.isPresent() || s - 1 < optionalInt.getAsInt() + 1) {
                                    return false;
                                }

                                r = s - 2;
                                break;
                            }
                        }
                    }
                }

                List<FoliagePlacer.FoliageAttachment> list = treeConfiguration.trunkPlacer.placeTrunk(levelSimulatedRW, random, r, blockPos3, set, boundingBox, treeConfiguration);
                list.forEach((foliageAttachment) -> {
                    treeConfiguration.foliagePlacer.createFoliage(levelSimulatedRW, random, treeConfiguration, r, foliageAttachment, j, l, set2);
                });
                return true;
            }
        } else {
            return false;
        }
    }

    protected void setBlock(LevelWriter levelWriter, BlockPos blockPos, BlockState blockState) {
        setBlockKnownShape(levelWriter, blockPos, blockState);
    }

    public final boolean place(LevelAccessor levelAccessor, StructureFeatureManager structureFeatureManager, ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator, Random random, BlockPos blockPos, TreeConfiguration treeConfiguration) {
        Set<BlockPos> set = Sets.newHashSet();
        Set<BlockPos> set2 = Sets.newHashSet();
        Set<BlockPos> set3 = Sets.newHashSet();
        BoundingBox boundingBox = BoundingBox.getUnknownBox();
        boolean bl = this.doPlace(levelAccessor, random, blockPos, set, set2, boundingBox, treeConfiguration);
        if (boundingBox.x0 <= boundingBox.x1 && bl && !set.isEmpty()) {
            if (!treeConfiguration.decorators.isEmpty()) {
                List<BlockPos> list = Lists.newArrayList((Iterable)set);
                List<BlockPos> list2 = Lists.newArrayList((Iterable)set2);
                list.sort(Comparator.comparingInt(Vec3i::getY));
                list2.sort(Comparator.comparingInt(Vec3i::getY));
                treeConfiguration.decorators.forEach((treeDecorator) -> {
                    treeDecorator.place(levelAccessor, random, list, list2, set3, boundingBox);
                });
            }

            DiscreteVoxelShape discreteVoxelShape = this.updateLeaves(levelAccessor, boundingBox, set, set3);
            StructureTemplate.updateShapeAtEdge(levelAccessor, 3, discreteVoxelShape, boundingBox.x0, boundingBox.y0, boundingBox.z0);
            return true;
        } else {
            return false;
        }
    }

    private DiscreteVoxelShape updateLeaves(LevelAccessor levelAccessor, BoundingBox boundingBox, Set<BlockPos> set, Set<BlockPos> set2) {
        List<Set<BlockPos>> list = Lists.newArrayList();
        DiscreteVoxelShape discreteVoxelShape = new BitSetDiscreteVoxelShape(boundingBox.getXSpan(), boundingBox.getYSpan(), boundingBox.getZSpan());
        int i = true;

        for(int j = 0; j < 6; ++j) {
            list.add(Sets.newHashSet());
        }

        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        Iterator var9 = Lists.newArrayList((Iterable)set2).iterator();

        BlockPos blockPos2;
        while(var9.hasNext()) {
            blockPos2 = (BlockPos)var9.next();
            if (boundingBox.isInside(blockPos2)) {
                discreteVoxelShape.setFull(blockPos2.getX() - boundingBox.x0, blockPos2.getY() - boundingBox.y0, blockPos2.getZ() - boundingBox.z0, true, true);
            }
        }

        var9 = Lists.newArrayList((Iterable)set).iterator();

        while(var9.hasNext()) {
            blockPos2 = (BlockPos)var9.next();
            if (boundingBox.isInside(blockPos2)) {
                discreteVoxelShape.setFull(blockPos2.getX() - boundingBox.x0, blockPos2.getY() - boundingBox.y0, blockPos2.getZ() - boundingBox.z0, true, true);
            }

            Direction[] var11 = Direction.values();
            int var12 = var11.length;

            for(int var13 = 0; var13 < var12; ++var13) {
                Direction direction = var11[var13];
                mutableBlockPos.setWithOffset(blockPos2, direction);
                if (!set.contains(mutableBlockPos)) {
                    BlockState blockState = levelAccessor.getBlockState(mutableBlockPos);
                    if (blockState.hasProperty(BlockStateProperties.DISTANCE)) {
                        ((Set)list.get(0)).add(mutableBlockPos.immutable());
                        setBlockKnownShape(levelAccessor, mutableBlockPos, (BlockState)blockState.setValue(BlockStateProperties.DISTANCE, 1));
                        if (boundingBox.isInside(mutableBlockPos)) {
                            discreteVoxelShape.setFull(mutableBlockPos.getX() - boundingBox.x0, mutableBlockPos.getY() - boundingBox.y0, mutableBlockPos.getZ() - boundingBox.z0, true, true);
                        }
                    }
                }
            }
        }

        for(int k = 1; k < 6; ++k) {
            Set<BlockPos> set3 = (Set)list.get(k - 1);
            Set<BlockPos> set4 = (Set)list.get(k);
            Iterator var25 = set3.iterator();

            while(var25.hasNext()) {
                BlockPos blockPos3 = (BlockPos)var25.next();
                if (boundingBox.isInside(blockPos3)) {
                    discreteVoxelShape.setFull(blockPos3.getX() - boundingBox.x0, blockPos3.getY() - boundingBox.y0, blockPos3.getZ() - boundingBox.z0, true, true);
                }

                Direction[] var27 = Direction.values();
                int var28 = var27.length;

                for(int var16 = 0; var16 < var28; ++var16) {
                    Direction direction2 = var27[var16];
                    mutableBlockPos.setWithOffset(blockPos3, direction2);
                    if (!set3.contains(mutableBlockPos) && !set4.contains(mutableBlockPos)) {
                        BlockState blockState2 = levelAccessor.getBlockState(mutableBlockPos);
                        if (blockState2.hasProperty(BlockStateProperties.DISTANCE)) {
                            int l = (Integer)blockState2.getValue(BlockStateProperties.DISTANCE);
                            if (l > k + 1) {
                                BlockState blockState3 = (BlockState)blockState2.setValue(BlockStateProperties.DISTANCE, k + 1);
                                setBlockKnownShape(levelAccessor, mutableBlockPos, blockState3);
                                if (boundingBox.isInside(mutableBlockPos)) {
                                    discreteVoxelShape.setFull(mutableBlockPos.getX() - boundingBox.x0, mutableBlockPos.getY() - boundingBox.y0, mutableBlockPos.getZ() - boundingBox.z0, true, true);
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

