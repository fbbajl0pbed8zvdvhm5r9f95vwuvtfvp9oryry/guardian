package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelSimulatedRW;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class SwampTreeFeature extends AbstractTreeFeature<NoneFeatureConfiguration> {
    private static final BlockState TRUNK;
    private static final BlockState LEAF;

    public SwampTreeFeature(Function<Dynamic<?>, ? extends NoneFeatureConfiguration> function) {
        super(function, false);
    }

    public boolean doPlace(Set<BlockPos> set, LevelSimulatedRW levelSimulatedRW, Random random, BlockPos blockPos, BoundingBox boundingBox) {
        int i = random.nextInt(4) + 5;
        blockPos = levelSimulatedRW.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, blockPos);
        boolean bl = true;
        if (blockPos.getY() >= 1 && blockPos.getY() + i + 1 <= 256) {
            int v;
            int o;
            int q;
            int y;
            for(v = blockPos.getY(); v <= blockPos.getY() + 1 + i; ++v) {
                o = 1;
                if (v == blockPos.getY()) {
                    o = 0;
                }

                if (v >= blockPos.getY() + 1 + i - 2) {
                    o = 3;
                }

                BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

                for(q = blockPos.getX() - o; q <= blockPos.getX() + o && bl; ++q) {
                    for(y = blockPos.getZ() - o; y <= blockPos.getZ() + o && bl; ++y) {
                        if (v >= 0 && v < 256) {
                            mutableBlockPos.set(q, v, y);
                            if (!isAirOrLeaves(levelSimulatedRW, mutableBlockPos)) {
                                if (isBlockWater(levelSimulatedRW, mutableBlockPos)) {
                                    if (v > blockPos.getY()) {
                                        bl = false;
                                    }
                                } else {
                                    bl = false;
                                }
                            }
                        } else {
                            bl = false;
                        }
                    }
                }
            }

            if (!bl) {
                return false;
            } else if (isGrassOrDirt(levelSimulatedRW, blockPos.below()) && blockPos.getY() < 256 - i - 1) {
                this.setDirtAt(levelSimulatedRW, blockPos.below());

                int z;
                BlockPos blockPos5;
                int x;
                for(v = blockPos.getY() - 3 + i; v <= blockPos.getY() + i; ++v) {
                    o = v - (blockPos.getY() + i);
                    x = 2 - o / 2;

                    for(q = blockPos.getX() - x; q <= blockPos.getX() + x; ++q) {
                        y = q - blockPos.getX();

                        for(z = blockPos.getZ() - x; z <= blockPos.getZ() + x; ++z) {
                            int t = z - blockPos.getZ();
                            if (Math.abs(y) != x || Math.abs(t) != x || random.nextInt(2) != 0 && o != 0) {
                                blockPos5 = new BlockPos(q, v, z);
                                if (isAirOrLeaves(levelSimulatedRW, blockPos5) || isReplaceablePlant(levelSimulatedRW, blockPos5)) {
                                    this.setBlock(set, levelSimulatedRW, blockPos5, LEAF, boundingBox);
                                }
                            }
                        }
                    }
                }

                for(v = 0; v < i; ++v) {
                    BlockPos blockPos3 = blockPos.above(v);
                    if (isAirOrLeaves(levelSimulatedRW, blockPos3) || isBlockWater(levelSimulatedRW, blockPos3)) {
                        this.setBlock(set, levelSimulatedRW, blockPos3, TRUNK, boundingBox);
                    }
                }

                for(v = blockPos.getY() - 3 + i; v <= blockPos.getY() + i; ++v) {
                    o = v - (blockPos.getY() + i);
                    x = 2 - o / 2;
                    BlockPos.MutableBlockPos mutableBlockPos2 = new BlockPos.MutableBlockPos();

                    for(y = blockPos.getX() - x; y <= blockPos.getX() + x; ++y) {
                        for(z = blockPos.getZ() - x; z <= blockPos.getZ() + x; ++z) {
                            mutableBlockPos2.set(y, v, z);
                            if (isLeaves(levelSimulatedRW, mutableBlockPos2)) {
                                BlockPos blockPos4 = mutableBlockPos2.west();
                                blockPos5 = mutableBlockPos2.east();
                                BlockPos blockPos6 = mutableBlockPos2.north();
                                BlockPos blockPos7 = mutableBlockPos2.south();
                                if (random.nextInt(4) == 0 && isAir(levelSimulatedRW, blockPos4)) {
                                    this.addVine(levelSimulatedRW, blockPos4, VineBlock.EAST);
                                }

                                if (random.nextInt(4) == 0 && isAir(levelSimulatedRW, blockPos5)) {
                                    this.addVine(levelSimulatedRW, blockPos5, VineBlock.WEST);
                                }

                                if (random.nextInt(4) == 0 && isAir(levelSimulatedRW, blockPos6)) {
                                    this.addVine(levelSimulatedRW, blockPos6, VineBlock.SOUTH);
                                }

                                if (random.nextInt(4) == 0 && isAir(levelSimulatedRW, blockPos7)) {
                                    this.addVine(levelSimulatedRW, blockPos7, VineBlock.NORTH);
                                }
                            }
                        }
                    }
                }

                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private void addVine(LevelSimulatedRW levelSimulatedRW, BlockPos blockPos, BooleanProperty booleanProperty) {
        BlockState blockState = (BlockState)Blocks.VINE.defaultBlockState().setValue(booleanProperty, true);
        this.setBlock(levelSimulatedRW, blockPos, blockState);
        int i = 4;

        for(blockPos = blockPos.below(); isAir(levelSimulatedRW, blockPos) && i > 0; --i) {
            this.setBlock(levelSimulatedRW, blockPos, blockState);
            blockPos = blockPos.below();
        }

    }

    static {
        TRUNK = Blocks.OAK_LOG.defaultBlockState();
        LEAF = Blocks.OAK_LEAVES.defaultBlockState();
    }
}

