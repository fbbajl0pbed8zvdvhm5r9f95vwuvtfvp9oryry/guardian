package net.minecraft.world.level.levelgen.feature;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.datafixers.Dynamic;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.ChunkGeneratorSettings;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;

public abstract class AbstractTreeFeature<T extends TreeConfiguration> extends Feature<T> {
    public AbstractTreeFeature(Function<Dynamic<?>, ? extends T> function) {
        super(function);
    }

    protected static boolean isFree(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            Block block = blockState.getBlock();
            return blockState.isAir() || blockState.is(BlockTags.LEAVES) || isDirt(block) || block.is(BlockTags.LOGS) || block.is(BlockTags.SAPLINGS) || block == Blocks.VINE;
        });
    }

    public static boolean isAir(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, BlockState::isAir);
    }

    protected static boolean isDirt(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            Block block = blockState.getBlock();
            return isDirt(block) && block != Blocks.GRASS_BLOCK && block != Blocks.MYCELIUM;
        });
    }

    protected static boolean isVine(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            return blockState.getBlock() == Blocks.VINE;
        });
    }

    public static boolean isBlockWater(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            return blockState.getBlock() == Blocks.WATER;
        });
    }

    public static boolean isAirOrLeaves(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            return blockState.isAir() || blockState.is(BlockTags.LEAVES);
        });
    }

    public static boolean isGrassOrDirt(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            return isDirt(blockState.getBlock());
        });
    }

    protected static boolean isGrassOrDirtOrFarmland(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            Block block = blockState.getBlock();
            return isDirt(block) || block == Blocks.FARMLAND;
        });
    }

    public static boolean isReplaceablePlant(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            Material material = blockState.getMaterial();
            return material == Material.REPLACEABLE_PLANT;
        });
    }

    protected void setDirtAt(LevelSimulatedRW levelSimulatedRW, BlockPos blockPos) {
        if (!isDirt(levelSimulatedRW, blockPos)) {
            this.setBlock(levelSimulatedRW, blockPos, Blocks.DIRT.defaultBlockState());
        }

    }

    protected boolean placeLog(LevelSimulatedRW levelSimulatedRW, Random random, BlockPos blockPos, Set<BlockPos> set, BoundingBox boundingBox, TreeConfiguration treeConfiguration) {
        if (!isAirOrLeaves(levelSimulatedRW, blockPos) && !isReplaceablePlant(levelSimulatedRW, blockPos) && !isBlockWater(levelSimulatedRW, blockPos)) {
            return false;
        } else {
            this.setBlock(levelSimulatedRW, blockPos, treeConfiguration.trunkProvider.getState(random, blockPos), boundingBox);
            set.add(blockPos.immutable());
            return true;
        }
    }

    protected boolean placeLeaf(LevelSimulatedRW levelSimulatedRW, Random random, BlockPos blockPos, Set<BlockPos> set, BoundingBox boundingBox, TreeConfiguration treeConfiguration) {
        if (!isAirOrLeaves(levelSimulatedRW, blockPos) && !isReplaceablePlant(levelSimulatedRW, blockPos) && !isBlockWater(levelSimulatedRW, blockPos)) {
            return false;
        } else {
            this.setBlock(levelSimulatedRW, blockPos, treeConfiguration.leavesProvider.getState(random, blockPos), boundingBox);
            set.add(blockPos.immutable());
            return true;
        }
    }

    protected void setBlock(LevelWriter levelWriter, BlockPos blockPos, BlockState blockState) {
        this.setBlockKnownShape(levelWriter, blockPos, blockState);
    }

    protected final void setBlock(LevelWriter levelWriter, BlockPos blockPos, BlockState blockState, BoundingBox boundingBox) {
        this.setBlockKnownShape(levelWriter, blockPos, blockState);
        boundingBox.expand(new BoundingBox(blockPos, blockPos));
    }

    private void setBlockKnownShape(LevelWriter levelWriter, BlockPos blockPos, BlockState blockState) {
        levelWriter.setBlock(blockPos, blockState, 19);
    }

    public final boolean place(LevelAccessor levelAccessor, ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator, Random random, BlockPos blockPos, T treeConfiguration) {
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

        BlockPos.PooledMutableBlockPos pooledMutableBlockPos = BlockPos.PooledMutableBlockPos.acquire();
        Throwable var9 = null;

        try {
            Iterator var10 = Lists.newArrayList((Iterable)set2).iterator();

            BlockPos blockPos2;
            while(var10.hasNext()) {
                blockPos2 = (BlockPos)var10.next();
                if (boundingBox.isInside(blockPos2)) {
                    discreteVoxelShape.setFull(blockPos2.getX() - boundingBox.x0, blockPos2.getY() - boundingBox.y0, blockPos2.getZ() - boundingBox.z0, true, true);
                }
            }

            var10 = Lists.newArrayList((Iterable)set).iterator();

            while(var10.hasNext()) {
                blockPos2 = (BlockPos)var10.next();
                if (boundingBox.isInside(blockPos2)) {
                    discreteVoxelShape.setFull(blockPos2.getX() - boundingBox.x0, blockPos2.getY() - boundingBox.y0, blockPos2.getZ() - boundingBox.z0, true, true);
                }

                Direction[] var12 = Direction.values();
                int var13 = var12.length;

                for(int var14 = 0; var14 < var13; ++var14) {
                    Direction direction = var12[var14];
                    pooledMutableBlockPos.set((Vec3i)blockPos2).move(direction);
                    if (!set.contains(pooledMutableBlockPos)) {
                        BlockState blockState = levelAccessor.getBlockState(pooledMutableBlockPos);
                        if (blockState.hasProperty(BlockStateProperties.DISTANCE)) {
                            ((Set)list.get(0)).add(pooledMutableBlockPos.immutable());
                            this.setBlockKnownShape(levelAccessor, pooledMutableBlockPos, (BlockState)blockState.setValue(BlockStateProperties.DISTANCE, 1));
                            if (boundingBox.isInside(pooledMutableBlockPos)) {
                                discreteVoxelShape.setFull(pooledMutableBlockPos.getX() - boundingBox.x0, pooledMutableBlockPos.getY() - boundingBox.y0, pooledMutableBlockPos.getZ() - boundingBox.z0, true, true);
                            }
                        }
                    }
                }
            }

            for(int k = 1; k < 6; ++k) {
                Set<BlockPos> set3 = (Set)list.get(k - 1);
                Set<BlockPos> set4 = (Set)list.get(k);
                Iterator var35 = set3.iterator();

                while(var35.hasNext()) {
                    BlockPos blockPos3 = (BlockPos)var35.next();
                    if (boundingBox.isInside(blockPos3)) {
                        discreteVoxelShape.setFull(blockPos3.getX() - boundingBox.x0, blockPos3.getY() - boundingBox.y0, blockPos3.getZ() - boundingBox.z0, true, true);
                    }

                    Direction[] var37 = Direction.values();
                    int var38 = var37.length;

                    for(int var17 = 0; var17 < var38; ++var17) {
                        Direction direction2 = var37[var17];
                        pooledMutableBlockPos.set((Vec3i)blockPos3).move(direction2);
                        if (!set3.contains(pooledMutableBlockPos) && !set4.contains(pooledMutableBlockPos)) {
                            BlockState blockState2 = levelAccessor.getBlockState(pooledMutableBlockPos);
                            if (blockState2.hasProperty(BlockStateProperties.DISTANCE)) {
                                int l = (Integer)blockState2.getValue(BlockStateProperties.DISTANCE);
                                if (l > k + 1) {
                                    BlockState blockState3 = (BlockState)blockState2.setValue(BlockStateProperties.DISTANCE, k + 1);
                                    this.setBlockKnownShape(levelAccessor, pooledMutableBlockPos, blockState3);
                                    if (boundingBox.isInside(pooledMutableBlockPos)) {
                                        discreteVoxelShape.setFull(pooledMutableBlockPos.getX() - boundingBox.x0, pooledMutableBlockPos.getY() - boundingBox.y0, pooledMutableBlockPos.getZ() - boundingBox.z0, true, true);
                                    }

                                    set4.add(pooledMutableBlockPos.immutable());
                                }
                            }
                        }
                    }
                }
            }
        } catch (Throwable var29) {
            var9 = var29;
            throw var29;
        } finally {
            if (pooledMutableBlockPos != null) {
                if (var9 != null) {
                    try {
                        pooledMutableBlockPos.close();
                    } catch (Throwable var28) {
                        var9.addSuppressed(var28);
                    }
                } else {
                    pooledMutableBlockPos.close();
                }
            }

        }

        return discreteVoxelShape;
    }

    protected abstract boolean doPlace(LevelSimulatedRW var1, Random var2, BlockPos var3, Set<BlockPos> var4, Set<BlockPos> var5, BoundingBox var6, T var7);
}

