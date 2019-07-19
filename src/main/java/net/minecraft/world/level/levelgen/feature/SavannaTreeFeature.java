package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelSimulatedRW;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class SavannaTreeFeature extends AbstractTreeFeature<NoneFeatureConfiguration> {
    private static final BlockState TRUNK;
    private static final BlockState LEAF;

    public SavannaTreeFeature(Function<Dynamic<?>, ? extends NoneFeatureConfiguration> function, boolean bl) {
        super(function, bl);
    }

    public boolean doPlace(Set<BlockPos> set, LevelSimulatedRW levelSimulatedRW, Random random, BlockPos blockPos, BoundingBox boundingBox) {
        int i = random.nextInt(3) + random.nextInt(3) + 5;
        boolean bl = true;
        if (blockPos.getY() >= 1 && blockPos.getY() + i + 1 <= 256) {
            int n;
            int p;
            int q;
            for(int j = blockPos.getY(); j <= blockPos.getY() + 1 + i; ++j) {
                n = 1;
                if (j == blockPos.getY()) {
                    n = 0;
                }

                if (j >= blockPos.getY() + 1 + i - 2) {
                    n = 2;
                }

                BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

                for(p = blockPos.getX() - n; p <= blockPos.getX() + n && bl; ++p) {
                    for(q = blockPos.getZ() - n; q <= blockPos.getZ() + n && bl; ++q) {
                        if (j >= 0 && j < 256) {
                            if (!isFree(levelSimulatedRW, mutableBlockPos.set(p, j, q))) {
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
            } else if (isGrassOrDirt(levelSimulatedRW, blockPos.below()) && blockPos.getY() < 256 - i - 1) {
                this.setDirtAt(levelSimulatedRW, blockPos.below());
                Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                n = i - random.nextInt(4) - 1;
                int o = 3 - random.nextInt(3);
                p = blockPos.getX();
                q = blockPos.getZ();
                int r = 0;

                int y;
                for(int s = 0; s < i; ++s) {
                    y = blockPos.getY() + s;
                    if (s >= n && o > 0) {
                        p += direction.getStepX();
                        q += direction.getStepZ();
                        --o;
                    }

                    BlockPos blockPos2 = new BlockPos(p, y, q);
                    if (isAirOrLeaves(levelSimulatedRW, blockPos2)) {
                        this.placeLogAt(set, levelSimulatedRW, blockPos2, boundingBox);
                        r = y;
                    }
                }

                BlockPos blockPos3 = new BlockPos(p, r, q);

                int z;
                for(y = -3; y <= 3; ++y) {
                    for(z = -3; z <= 3; ++z) {
                        if (Math.abs(y) != 3 || Math.abs(z) != 3) {
                            this.placeLeafAt(set, levelSimulatedRW, blockPos3.offset(y, 0, z), boundingBox);
                        }
                    }
                }

                blockPos3 = blockPos3.above();

                for(y = -1; y <= 1; ++y) {
                    for(z = -1; z <= 1; ++z) {
                        this.placeLeafAt(set, levelSimulatedRW, blockPos3.offset(y, 0, z), boundingBox);
                    }
                }

                this.placeLeafAt(set, levelSimulatedRW, blockPos3.east(2), boundingBox);
                this.placeLeafAt(set, levelSimulatedRW, blockPos3.west(2), boundingBox);
                this.placeLeafAt(set, levelSimulatedRW, blockPos3.south(2), boundingBox);
                this.placeLeafAt(set, levelSimulatedRW, blockPos3.north(2), boundingBox);
                p = blockPos.getX();
                q = blockPos.getZ();
                Direction direction2 = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                if (direction2 != direction) {
                    y = n - random.nextInt(2) - 1;
                    z = 1 + random.nextInt(3);
                    r = 0;

                    int eb;
                    for(int ab = y; ab < i && z > 0; --z) {
                        if (ab >= 1) {
                            eb = blockPos.getY() + ab;
                            p += direction2.getStepX();
                            q += direction2.getStepZ();
                            BlockPos blockPos4 = new BlockPos(p, eb, q);
                            if (isAirOrLeaves(levelSimulatedRW, blockPos4)) {
                                this.placeLogAt(set, levelSimulatedRW, blockPos4, boundingBox);
                                r = eb;
                            }
                        }

                        ++ab;
                    }

                    if (r > 0) {
                        BlockPos blockPos5 = new BlockPos(p, r, q);

                        int fb;
                        for(eb = -2; eb <= 2; ++eb) {
                            for(fb = -2; fb <= 2; ++fb) {
                                if (Math.abs(eb) != 2 || Math.abs(fb) != 2) {
                                    this.placeLeafAt(set, levelSimulatedRW, blockPos5.offset(eb, 0, fb), boundingBox);
                                }
                            }
                        }

                        blockPos5 = blockPos5.above();

                        for(eb = -1; eb <= 1; ++eb) {
                            for(fb = -1; fb <= 1; ++fb) {
                                this.placeLeafAt(set, levelSimulatedRW, blockPos5.offset(eb, 0, fb), boundingBox);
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

    private void placeLogAt(Set<BlockPos> set, LevelWriter levelWriter, BlockPos blockPos, BoundingBox boundingBox) {
        this.setBlock(set, levelWriter, blockPos, TRUNK, boundingBox);
    }

    private void placeLeafAt(Set<BlockPos> set, LevelSimulatedRW levelSimulatedRW, BlockPos blockPos, BoundingBox boundingBox) {
        if (isAirOrLeaves(levelSimulatedRW, blockPos)) {
            this.setBlock(set, levelSimulatedRW, blockPos, LEAF, boundingBox);
        }

    }

    static {
        TRUNK = Blocks.ACACIA_LOG.defaultBlockState();
        LEAF = Blocks.ACACIA_LEAVES.defaultBlockState();
    }
}

