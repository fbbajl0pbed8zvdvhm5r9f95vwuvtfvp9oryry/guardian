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
    private static final BlockState TRUNK = Blocks.ACACIA_LOG.defaultBlockState();
    private static final BlockState LEAF = Blocks.ACACIA_LEAVES.defaultBlockState();

    public SavannaTreeFeature(Function<Dynamic<?>, ? extends NoneFeatureConfiguration> function, boolean bl) {
        super(function, bl);
    }

    @Override
    public boolean doPlace(Set<BlockPos> set, LevelSimulatedRW levelSimulatedRW, Random random, BlockPos blockPos, BoundingBox boundingBox) {
        int i = random.nextInt(3) + random.nextInt(3) + 5;
        boolean bl = true;
        if (blockPos.getY() >= 1 && blockPos.getY() + i + 1 <= 256) {
            for (int j = blockPos.getY(); j <= blockPos.getY() + 1 + i; j++) {
                int k = 1;
                if (j == blockPos.getY()) {
                    k = 0;
                }

                if (j >= blockPos.getY() + 1 + i - 2) {
                    k = 2;
                }

                BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

                for (int l = blockPos.getX() - k; l <= blockPos.getX() + k && bl; l++) {
                    for (int m = blockPos.getZ() - k; m <= blockPos.getZ() + k && bl; m++) {
                        if (j < 0 || j >= 256) {
                            bl = false;
                        } else if (!isFree(levelSimulatedRW, mutableBlockPos.set(l, j, m))) {
                            bl = false;
                        }
                    }
                }
            }

            if (!bl) {
                return false;
            }

            if (isGrassOrDirt(levelSimulatedRW, blockPos.below()) && blockPos.getY() < 256 - i - 1) {
                this.setDirtAt(levelSimulatedRW, blockPos.below());
                Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                int n = i - random.nextInt(4) - 1;
                int o = 3 - random.nextInt(3);
                int p = blockPos.getX();
                int q = blockPos.getZ();
                int r = 0;

                for (int s = 0; s < i; s++) {
                    int t = blockPos.getY() + s;
                    if (s >= n && o > 0) {
                        p += direction.getStepX();
                        q += direction.getStepZ();
                        o--;
                    }

                    BlockPos blockPos2 = new BlockPos(p, t, q);
                    if (isAirOrLeaves(levelSimulatedRW, blockPos2)) {
                        this.placeLogAt(set, levelSimulatedRW, blockPos2, boundingBox);
                        r = t;
                    }
                }

                BlockPos blockPos3 = new BlockPos(p, r, q);

                for (int u = -3; u <= 3; u++) {
                    for (int v = -3; v <= 3; v++) {
                        if (Math.abs(u) != 3 || Math.abs(v) != 3) {
                            this.placeLeafAt(set, levelSimulatedRW, blockPos3.offset(u, 0, v), boundingBox);
                        }
                    }
                }

                blockPos3 = blockPos3.above();

                for (int w = -1; w <= 1; w++) {
                    for (int x = -1; x <= 1; x++) {
                        this.placeLeafAt(set, levelSimulatedRW, blockPos3.offset(w, 0, x), boundingBox);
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
                    int y = n - random.nextInt(2) - 1;
                    int z = 1 + random.nextInt(3);
                    r = 0;

                    for (int ab = y; ab < i && z > 0; z--) {
                        if (ab >= 1) {
                            int bb = blockPos.getY() + ab;
                            p += direction2.getStepX();
                            q += direction2.getStepZ();
                            BlockPos blockPos4 = new BlockPos(p, bb, q);
                            if (isAirOrLeaves(levelSimulatedRW, blockPos4)) {
                                this.placeLogAt(set, levelSimulatedRW, blockPos4, boundingBox);
                                r = bb;
                            }
                        }

                        ab++;
                    }

                    if (r > 0) {
                        BlockPos blockPos5 = new BlockPos(p, r, q);

                        for (int cb = -2; cb <= 2; cb++) {
                            for (int db = -2; db <= 2; db++) {
                                if (Math.abs(cb) != 2 || Math.abs(db) != 2) {
                                    this.placeLeafAt(set, levelSimulatedRW, blockPos5.offset(cb, 0, db), boundingBox);
                                }
                            }
                        }

                        blockPos5 = blockPos5.above();

                        for (int eb = -1; eb <= 1; eb++) {
                            for (int fb = -1; fb <= 1; fb++) {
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
}

