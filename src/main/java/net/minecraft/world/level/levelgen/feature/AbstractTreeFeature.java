package net.minecraft.world.level.levelgen.feature;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.datafixers.Dynamic;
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
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;

public abstract class AbstractTreeFeature<T extends FeatureConfiguration> extends Feature<T> {
    public AbstractTreeFeature(Function<Dynamic<?>, ? extends T> function, boolean bl) {
        super(function, bl);
    }

    protected static boolean isFree(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            Block block = blockState.getBlock();
            return blockState.isAir() || blockState.is(BlockTags.LEAVES) || block == Blocks.GRASS_BLOCK || Block.equalsDirt(block) || block.is(BlockTags.LOGS) || block.is(BlockTags.SAPLINGS) || block == Blocks.VINE;
        });
    }

    protected static boolean isAir(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, BlockState::isAir);
    }

    protected static boolean isDirt(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            return Block.equalsDirt(blockState.getBlock());
        });
    }

    protected static boolean isBlockWater(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            return blockState.getBlock() == Blocks.WATER;
        });
    }

    protected static boolean isLeaves(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            return blockState.is(BlockTags.LEAVES);
        });
    }

    protected static boolean isAirOrLeaves(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            return blockState.isAir() || blockState.is(BlockTags.LEAVES);
        });
    }

    protected static boolean isGrassOrDirt(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            Block block = blockState.getBlock();
            return Block.equalsDirt(block) || block == Blocks.GRASS_BLOCK;
        });
    }

    protected static boolean isGrassOrDirtOrFarmland(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            Block block = blockState.getBlock();
            return Block.equalsDirt(block) || block == Blocks.GRASS_BLOCK || block == Blocks.FARMLAND;
        });
    }

    protected static boolean isReplaceablePlant(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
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

    protected void setBlock(LevelWriter levelWriter, BlockPos blockPos, BlockState blockState) {
        this.setBlockKnownShape(levelWriter, blockPos, blockState);
    }

    protected final void setBlock(Set<BlockPos> set, LevelWriter levelWriter, BlockPos blockPos, BlockState blockState, BoundingBox boundingBox) {
        this.setBlockKnownShape(levelWriter, blockPos, blockState);
        boundingBox.expand(new BoundingBox(blockPos, blockPos));
        if (BlockTags.LOGS.contains(blockState.getBlock())) {
            set.add(blockPos.immutable());
        }

    }

    private void setBlockKnownShape(LevelWriter levelWriter, BlockPos blockPos, BlockState blockState) {
        if (this.doUpdate) {
            levelWriter.setBlock(blockPos, blockState, 19);
        } else {
            levelWriter.setBlock(blockPos, blockState, 18);
        }

    }

    public final boolean place(LevelAccessor levelAccessor, ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator, Random random, BlockPos blockPos, T featureConfiguration) {
        Set<BlockPos> set = Sets.newHashSet();
        BoundingBox boundingBox = BoundingBox.getUnknownBox();
        boolean bl = this.doPlace(set, levelAccessor, random, blockPos, boundingBox);
        if (boundingBox.x0 > boundingBox.x1) {
            return false;
        } else {
            List<Set<BlockPos>> list = Lists.newArrayList();
            int i = true;

            for(int j = 0; j < 6; ++j) {
                list.add(Sets.newHashSet());
            }

            DiscreteVoxelShape discreteVoxelShape = new BitSetDiscreteVoxelShape(boundingBox.getXSpan(), boundingBox.getYSpan(), boundingBox.getZSpan());
            BlockPos.PooledMutableBlockPos pooledMutableBlockPos = BlockPos.PooledMutableBlockPos.acquire();
            Throwable var13 = null;

            try {
                if (bl && !set.isEmpty()) {
                    Iterator var14 = Lists.newArrayList((Iterable)set).iterator();

                    while(var14.hasNext()) {
                        BlockPos blockPos2 = (BlockPos)var14.next();
                        if (boundingBox.isInside(blockPos2)) {
                            discreteVoxelShape.setFull(blockPos2.getX() - boundingBox.x0, blockPos2.getY() - boundingBox.y0, blockPos2.getZ() - boundingBox.z0, true, true);
                        }

                        Direction[] var16 = Direction.values();
                        int var17 = var16.length;

                        for(int var18 = 0; var18 < var17; ++var18) {
                            Direction direction = var16[var18];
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
                }

                for(int k = 1; k < 6; ++k) {
                    Set<BlockPos> set2 = (Set)list.get(k - 1);
                    Set<BlockPos> set3 = (Set)list.get(k);
                    Iterator var39 = set2.iterator();

                    while(var39.hasNext()) {
                        BlockPos blockPos3 = (BlockPos)var39.next();
                        if (boundingBox.isInside(blockPos3)) {
                            discreteVoxelShape.setFull(blockPos3.getX() - boundingBox.x0, blockPos3.getY() - boundingBox.y0, blockPos3.getZ() - boundingBox.z0, true, true);
                        }

                        Direction[] var41 = Direction.values();
                        int var42 = var41.length;

                        for(int var21 = 0; var21 < var42; ++var21) {
                            Direction direction2 = var41[var21];
                            pooledMutableBlockPos.set((Vec3i)blockPos3).move(direction2);
                            if (!set2.contains(pooledMutableBlockPos) && !set3.contains(pooledMutableBlockPos)) {
                                BlockState blockState2 = levelAccessor.getBlockState(pooledMutableBlockPos);
                                if (blockState2.hasProperty(BlockStateProperties.DISTANCE)) {
                                    int l = (Integer)blockState2.getValue(BlockStateProperties.DISTANCE);
                                    if (l > k + 1) {
                                        BlockState blockState3 = (BlockState)blockState2.setValue(BlockStateProperties.DISTANCE, k + 1);
                                        this.setBlockKnownShape(levelAccessor, pooledMutableBlockPos, blockState3);
                                        if (boundingBox.isInside(pooledMutableBlockPos)) {
                                            discreteVoxelShape.setFull(pooledMutableBlockPos.getX() - boundingBox.x0, pooledMutableBlockPos.getY() - boundingBox.y0, pooledMutableBlockPos.getZ() - boundingBox.z0, true, true);
                                        }

                                        set3.add(pooledMutableBlockPos.immutable());
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (Throwable var33) {
                var13 = var33;
                throw var33;
            } finally {
                if (pooledMutableBlockPos != null) {
                    if (var13 != null) {
                        try {
                            pooledMutableBlockPos.close();
                        } catch (Throwable var32) {
                            var13.addSuppressed(var32);
                        }
                    } else {
                        pooledMutableBlockPos.close();
                    }
                }

            }

            StructureTemplate.updateShapeAtEdge(levelAccessor, 3, discreteVoxelShape, boundingBox.x0, boundingBox.y0, boundingBox.z0);
            return bl;
        }
    }

    protected abstract boolean doPlace(Set<BlockPos> var1, LevelSimulatedRW var2, Random var3, BlockPos var4, BoundingBox var5);
}

