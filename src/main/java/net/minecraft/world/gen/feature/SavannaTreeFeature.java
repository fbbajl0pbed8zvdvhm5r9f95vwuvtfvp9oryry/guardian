package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MutableIntBoundingBox;
import net.minecraft.world.ModifiableTestableWorld;
import net.minecraft.world.ModifiableWorld;

public class SavannaTreeFeature extends AbstractTreeFeature<DefaultFeatureConfig> {
    private static final BlockState LOG = Blocks.field_10533.method_9564();
    private static final BlockState LEAVES = Blocks.field_10098.method_9564();

    public SavannaTreeFeature(Function<Dynamic<?>, ? extends DefaultFeatureConfig> function, boolean bl) {
        super(function, bl);
    }

    @Override
    public boolean method_12775(
        Set<BlockPos> set, ModifiableTestableWorld modifiableTestableWorld, Random random, BlockPos blockPos, MutableIntBoundingBox mutableIntBoundingBox
    ) {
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

                BlockPos.Mutable mutable = new BlockPos.Mutable();

                for (int l = blockPos.getX() - k; l <= blockPos.getX() + k && bl; l++) {
                    for (int m = blockPos.getZ() - k; m <= blockPos.getZ() + k && bl; m++) {
                        if (j < 0 || j >= 256) {
                            bl = false;
                        } else if (!canTreeReplace(modifiableTestableWorld, mutable.set(l, j, m))) {
                            bl = false;
                        }
                    }
                }
            }

            if (!bl) {
                return false;
            }

            if (isNaturalDirtOrGrass(modifiableTestableWorld, blockPos.down()) && blockPos.getY() < 256 - i - 1) {
                this.setToDirt(modifiableTestableWorld, blockPos.down());
                Direction direction = Direction.Type.field_11062.random(random);
                int n = i - random.nextInt(4) - 1;
                int o = 3 - random.nextInt(3);
                int p = blockPos.getX();
                int q = blockPos.getZ();
                int r = 0;

                for (int s = 0; s < i; s++) {
                    int t = blockPos.getY() + s;
                    if (s >= n && o > 0) {
                        p += direction.getOffsetX();
                        q += direction.getOffsetZ();
                        o--;
                    }

                    BlockPos blockPos2 = new BlockPos(p, t, q);
                    if (isAirOrLeaves(modifiableTestableWorld, blockPos2)) {
                        this.method_13852(set, modifiableTestableWorld, blockPos2, mutableIntBoundingBox);
                        r = t;
                    }
                }

                BlockPos blockPos3 = new BlockPos(p, r, q);

                for (int u = -3; u <= 3; u++) {
                    for (int v = -3; v <= 3; v++) {
                        if (Math.abs(u) != 3 || Math.abs(v) != 3) {
                            this.method_13853(set, modifiableTestableWorld, blockPos3.add(u, 0, v), mutableIntBoundingBox);
                        }
                    }
                }

                blockPos3 = blockPos3.up();

                for (int w = -1; w <= 1; w++) {
                    for (int x = -1; x <= 1; x++) {
                        this.method_13853(set, modifiableTestableWorld, blockPos3.add(w, 0, x), mutableIntBoundingBox);
                    }
                }

                this.method_13853(set, modifiableTestableWorld, blockPos3.east(2), mutableIntBoundingBox);
                this.method_13853(set, modifiableTestableWorld, blockPos3.west(2), mutableIntBoundingBox);
                this.method_13853(set, modifiableTestableWorld, blockPos3.south(2), mutableIntBoundingBox);
                this.method_13853(set, modifiableTestableWorld, blockPos3.north(2), mutableIntBoundingBox);
                p = blockPos.getX();
                q = blockPos.getZ();
                Direction direction2 = Direction.Type.field_11062.random(random);
                if (direction2 != direction) {
                    int y = n - random.nextInt(2) - 1;
                    int z = 1 + random.nextInt(3);
                    r = 0;

                    for (int ab = y; ab < i && z > 0; z--) {
                        if (ab >= 1) {
                            int bb = blockPos.getY() + ab;
                            p += direction2.getOffsetX();
                            q += direction2.getOffsetZ();
                            BlockPos blockPos4 = new BlockPos(p, bb, q);
                            if (isAirOrLeaves(modifiableTestableWorld, blockPos4)) {
                                this.method_13852(set, modifiableTestableWorld, blockPos4, mutableIntBoundingBox);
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
                                    this.method_13853(set, modifiableTestableWorld, blockPos5.add(cb, 0, db), mutableIntBoundingBox);
                                }
                            }
                        }

                        blockPos5 = blockPos5.up();

                        for (int eb = -1; eb <= 1; eb++) {
                            for (int fb = -1; fb <= 1; fb++) {
                                this.method_13853(set, modifiableTestableWorld, blockPos5.add(eb, 0, fb), mutableIntBoundingBox);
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

    private void method_13852(Set<BlockPos> set, ModifiableWorld modifiableWorld, BlockPos blockPos, MutableIntBoundingBox mutableIntBoundingBox) {
        this.method_12773(set, modifiableWorld, blockPos, LOG, mutableIntBoundingBox);
    }

    private void method_13853(
        Set<BlockPos> set, ModifiableTestableWorld modifiableTestableWorld, BlockPos blockPos, MutableIntBoundingBox mutableIntBoundingBox
    ) {
        if (isAirOrLeaves(modifiableTestableWorld, blockPos)) {
            this.method_12773(set, modifiableTestableWorld, blockPos, LEAVES, mutableIntBoundingBox);
        }
    }
}

