package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Iterator;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelSimulatedRW;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class TreeFeature extends AbstractTreeFeature<NoneFeatureConfiguration> {
    private static final BlockState DEFAULT_TRUNK;
    private static final BlockState DEFAULT_LEAF;
    protected final int baseHeight;
    private final boolean addJungleFeatures;
    private final BlockState trunk;
    private final BlockState leaf;

    public TreeFeature(Function<Dynamic<?>, ? extends NoneFeatureConfiguration> function, boolean bl) {
        this(function, bl, 4, DEFAULT_TRUNK, DEFAULT_LEAF, false);
    }

    public TreeFeature(Function<Dynamic<?>, ? extends NoneFeatureConfiguration> function, boolean bl, int i, BlockState blockState, BlockState blockState2, boolean bl2) {
        super(function, bl);
        this.baseHeight = i;
        this.trunk = blockState;
        this.leaf = blockState2;
        this.addJungleFeatures = bl2;
    }

    public boolean doPlace(Set<BlockPos> set, LevelSimulatedRW levelSimulatedRW, Random random, BlockPos blockPos, BoundingBox boundingBox) {
        int i = this.getTreeHeight(random);
        boolean bl = true;
        if (blockPos.getY() >= 1 && blockPos.getY() + i + 1 <= 256) {
            int q;
            int z;
            for(int j = blockPos.getY(); j <= blockPos.getY() + 1 + i; ++j) {
                int k = 1;
                if (j == blockPos.getY()) {
                    k = 0;
                }

                if (j >= blockPos.getY() + 1 + i - 2) {
                    k = 2;
                }

                BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

                for(q = blockPos.getX() - k; q <= blockPos.getX() + k && bl; ++q) {
                    for(z = blockPos.getZ() - k; z <= blockPos.getZ() + k && bl; ++z) {
                        if (j >= 0 && j < 256) {
                            if (!isFree(levelSimulatedRW, mutableBlockPos.set(q, j, z))) {
                                bl = false;
                            }
                        } else {
                            bl = false;
                        }
                    }
                }
            }

            if (!bl) {
                return false;
            } else if (isGrassOrDirtOrFarmland(levelSimulatedRW, blockPos.below()) && blockPos.getY() < 256 - i - 1) {
                this.setDirtAt(levelSimulatedRW, blockPos.below());
                int n = true;
                int o = false;

                int ab;
                int bb;
                BlockPos blockPos4;
                int cb;
                for(cb = blockPos.getY() - 3 + i; cb <= blockPos.getY() + i; ++cb) {
                    q = cb - (blockPos.getY() + i);
                    z = 1 - q / 2;

                    for(int s = blockPos.getX() - z; s <= blockPos.getX() + z; ++s) {
                        ab = s - blockPos.getX();

                        for(bb = blockPos.getZ() - z; bb <= blockPos.getZ() + z; ++bb) {
                            int v = bb - blockPos.getZ();
                            if (Math.abs(ab) != z || Math.abs(v) != z || random.nextInt(2) != 0 && q != 0) {
                                blockPos4 = new BlockPos(s, cb, bb);
                                if (isAirOrLeaves(levelSimulatedRW, blockPos4) || isReplaceablePlant(levelSimulatedRW, blockPos4)) {
                                    this.setBlock(set, levelSimulatedRW, blockPos4, this.leaf, boundingBox);
                                }
                            }
                        }
                    }
                }

                for(cb = 0; cb < i; ++cb) {
                    if (isAirOrLeaves(levelSimulatedRW, blockPos.above(cb)) || isReplaceablePlant(levelSimulatedRW, blockPos.above(cb))) {
                        this.setBlock(set, levelSimulatedRW, blockPos.above(cb), this.trunk, boundingBox);
                        if (this.addJungleFeatures && cb > 0) {
                            if (random.nextInt(3) > 0 && isAir(levelSimulatedRW, blockPos.offset(-1, cb, 0))) {
                                this.addVine(levelSimulatedRW, blockPos.offset(-1, cb, 0), VineBlock.EAST);
                            }

                            if (random.nextInt(3) > 0 && isAir(levelSimulatedRW, blockPos.offset(1, cb, 0))) {
                                this.addVine(levelSimulatedRW, blockPos.offset(1, cb, 0), VineBlock.WEST);
                            }

                            if (random.nextInt(3) > 0 && isAir(levelSimulatedRW, blockPos.offset(0, cb, -1))) {
                                this.addVine(levelSimulatedRW, blockPos.offset(0, cb, -1), VineBlock.SOUTH);
                            }

                            if (random.nextInt(3) > 0 && isAir(levelSimulatedRW, blockPos.offset(0, cb, 1))) {
                                this.addVine(levelSimulatedRW, blockPos.offset(0, cb, 1), VineBlock.NORTH);
                            }
                        }
                    }
                }

                if (this.addJungleFeatures) {
                    for(cb = blockPos.getY() - 3 + i; cb <= blockPos.getY() + i; ++cb) {
                        q = cb - (blockPos.getY() + i);
                        z = 2 - q / 2;
                        BlockPos.MutableBlockPos mutableBlockPos2 = new BlockPos.MutableBlockPos();

                        for(ab = blockPos.getX() - z; ab <= blockPos.getX() + z; ++ab) {
                            for(bb = blockPos.getZ() - z; bb <= blockPos.getZ() + z; ++bb) {
                                mutableBlockPos2.set(ab, cb, bb);
                                if (isLeaves(levelSimulatedRW, mutableBlockPos2)) {
                                    BlockPos blockPos3 = mutableBlockPos2.west();
                                    blockPos4 = mutableBlockPos2.east();
                                    BlockPos blockPos5 = mutableBlockPos2.north();
                                    BlockPos blockPos6 = mutableBlockPos2.south();
                                    if (random.nextInt(4) == 0 && isAir(levelSimulatedRW, blockPos3)) {
                                        this.addHangingVine(levelSimulatedRW, blockPos3, VineBlock.EAST);
                                    }

                                    if (random.nextInt(4) == 0 && isAir(levelSimulatedRW, blockPos4)) {
                                        this.addHangingVine(levelSimulatedRW, blockPos4, VineBlock.WEST);
                                    }

                                    if (random.nextInt(4) == 0 && isAir(levelSimulatedRW, blockPos5)) {
                                        this.addHangingVine(levelSimulatedRW, blockPos5, VineBlock.SOUTH);
                                    }

                                    if (random.nextInt(4) == 0 && isAir(levelSimulatedRW, blockPos6)) {
                                        this.addHangingVine(levelSimulatedRW, blockPos6, VineBlock.NORTH);
                                    }
                                }
                            }
                        }
                    }

                    if (random.nextInt(5) == 0 && i > 5) {
                        for(cb = 0; cb < 2; ++cb) {
                            Iterator var23 = Direction.Plane.HORIZONTAL.iterator();

                            while(var23.hasNext()) {
                                Direction direction = (Direction)var23.next();
                                if (random.nextInt(4 - cb) == 0) {
                                    Direction direction2 = direction.getOpposite();
                                    this.placeCocoa(levelSimulatedRW, random.nextInt(3), blockPos.offset(direction2.getStepX(), i - 5 + cb, direction2.getStepZ()), direction);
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

    protected int getTreeHeight(Random random) {
        return this.baseHeight + random.nextInt(3);
    }

    private void placeCocoa(LevelWriter levelWriter, int i, BlockPos blockPos, Direction direction) {
        this.setBlock(levelWriter, blockPos, (BlockState)((BlockState)Blocks.COCOA.defaultBlockState().setValue(CocoaBlock.AGE, i)).setValue(CocoaBlock.FACING, direction));
    }

    private void addVine(LevelWriter levelWriter, BlockPos blockPos, BooleanProperty booleanProperty) {
        this.setBlock(levelWriter, blockPos, (BlockState)Blocks.VINE.defaultBlockState().setValue(booleanProperty, true));
    }

    private void addHangingVine(LevelSimulatedRW levelSimulatedRW, BlockPos blockPos, BooleanProperty booleanProperty) {
        this.addVine(levelSimulatedRW, blockPos, booleanProperty);
        int i = 4;

        for(blockPos = blockPos.below(); isAir(levelSimulatedRW, blockPos) && i > 0; --i) {
            this.addVine(levelSimulatedRW, blockPos, booleanProperty);
            blockPos = blockPos.below();
        }

    }

    static {
        DEFAULT_TRUNK = Blocks.OAK_LOG.defaultBlockState();
        DEFAULT_LEAF = Blocks.OAK_LEAVES.defaultBlockState();
    }
}

