package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.ModifiableTestableWorld;
import net.minecraft.world.ModifiableWorld;

public class SavannaTreeFeature extends AbstractTreeFeature<DefaultFeatureConfig> {
    private static final BlockState LOG = Blocks.ACACIA_LOG.getDefaultState();
    private static final BlockState LEAVES = Blocks.ACACIA_LEAVES.getDefaultState();

    public SavannaTreeFeature(Function<Dynamic<?>, ? extends DefaultFeatureConfig> configFactory, boolean emitNeighborBlockUpdates) {
        super(configFactory, emitNeighborBlockUpdates);
    }

    @Override
    public boolean generate(Set<BlockPos> logPositions, ModifiableTestableWorld world, Random random, BlockPos pos, BlockBox blockBox) {
        int i = random.nextInt(3) + random.nextInt(3) + 5;
        boolean bl = true;
        if (pos.getY() >= 1 && pos.getY() + i + 1 <= 256) {
            for (int j = pos.getY(); j <= pos.getY() + 1 + i; j++) {
                int k = 1;
                if (j == pos.getY()) {
                    k = 0;
                }

                if (j >= pos.getY() + 1 + i - 2) {
                    k = 2;
                }

                BlockPos.Mutable mutable = new BlockPos.Mutable();

                for (int l = pos.getX() - k; l <= pos.getX() + k && bl; l++) {
                    for (int m = pos.getZ() - k; m <= pos.getZ() + k && bl; m++) {
                        if (j < 0 || j >= 256) {
                            bl = false;
                        } else if (!canTreeReplace(world, mutable.set(l, j, m))) {
                            bl = false;
                        }
                    }
                }
            }

            if (!bl) {
                return false;
            }

            if (isNaturalDirtOrGrass(world, pos.down()) && pos.getY() < 256 - i - 1) {
                this.setToDirt(world, pos.down());
                Direction direction = Direction.Type.HORIZONTAL.random(random);
                int n = i - random.nextInt(4) - 1;
                int o = 3 - random.nextInt(3);
                int p = pos.getX();
                int q = pos.getZ();
                int r = 0;

                for (int s = 0; s < i; s++) {
                    int t = pos.getY() + s;
                    if (s >= n && o > 0) {
                        p += direction.getOffsetX();
                        q += direction.getOffsetZ();
                        o--;
                    }

                    BlockPos blockPos = new BlockPos(p, t, q);
                    if (isAirOrLeaves(world, blockPos)) {
                        this.addLog(logPositions, world, blockPos, blockBox);
                        r = t;
                    }
                }

                BlockPos blockPos2 = new BlockPos(p, r, q);

                for (int u = -3; u <= 3; u++) {
                    for (int v = -3; v <= 3; v++) {
                        if (Math.abs(u) != 3 || Math.abs(v) != 3) {
                            this.addLeaves(logPositions, world, blockPos2.add(u, 0, v), blockBox);
                        }
                    }
                }

                blockPos2 = blockPos2.up();

                for (int w = -1; w <= 1; w++) {
                    for (int x = -1; x <= 1; x++) {
                        this.addLeaves(logPositions, world, blockPos2.add(w, 0, x), blockBox);
                    }
                }

                this.addLeaves(logPositions, world, blockPos2.east(2), blockBox);
                this.addLeaves(logPositions, world, blockPos2.west(2), blockBox);
                this.addLeaves(logPositions, world, blockPos2.south(2), blockBox);
                this.addLeaves(logPositions, world, blockPos2.north(2), blockBox);
                p = pos.getX();
                q = pos.getZ();
                Direction direction2 = Direction.Type.HORIZONTAL.random(random);
                if (direction2 != direction) {
                    int y = n - random.nextInt(2) - 1;
                    int z = 1 + random.nextInt(3);
                    r = 0;

                    for (int ab = y; ab < i && z > 0; z--) {
                        if (ab >= 1) {
                            int bb = pos.getY() + ab;
                            p += direction2.getOffsetX();
                            q += direction2.getOffsetZ();
                            BlockPos blockPos3 = new BlockPos(p, bb, q);
                            if (isAirOrLeaves(world, blockPos3)) {
                                this.addLog(logPositions, world, blockPos3, blockBox);
                                r = bb;
                            }
                        }

                        ab++;
                    }

                    if (r > 0) {
                        BlockPos blockPos4 = new BlockPos(p, r, q);

                        for (int cb = -2; cb <= 2; cb++) {
                            for (int db = -2; db <= 2; db++) {
                                if (Math.abs(cb) != 2 || Math.abs(db) != 2) {
                                    this.addLeaves(logPositions, world, blockPos4.add(cb, 0, db), blockBox);
                                }
                            }
                        }

                        blockPos4 = blockPos4.up();

                        for (int eb = -1; eb <= 1; eb++) {
                            for (int fb = -1; fb <= 1; fb++) {
                                this.addLeaves(logPositions, world, blockPos4.add(eb, 0, fb), blockBox);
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

    private void addLog(Set<BlockPos> logPositions, ModifiableWorld world, BlockPos pos, BlockBox blockBox) {
        this.setBlockState(logPositions, world, pos, LOG, blockBox);
    }

    private void addLeaves(Set<BlockPos> set, ModifiableTestableWorld modifiableTestableWorld, BlockPos blockPos, BlockBox blockBox) {
        if (isAirOrLeaves(modifiableTestableWorld, blockPos)) {
            this.setBlockState(set, modifiableTestableWorld, blockPos, LEAVES, blockBox);
        }
    }
}

