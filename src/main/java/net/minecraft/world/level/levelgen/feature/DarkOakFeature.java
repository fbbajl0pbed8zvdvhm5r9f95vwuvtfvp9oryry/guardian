package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelSimulatedRW;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class DarkOakFeature extends AbstractTreeFeature<NoneFeatureConfiguration> {
    private static final BlockState LOG = Blocks.DARK_OAK_LOG.defaultBlockState();
    private static final BlockState LEAVES = Blocks.DARK_OAK_LEAVES.defaultBlockState();

    public DarkOakFeature(Function<Dynamic<?>, ? extends NoneFeatureConfiguration> function, boolean bl) {
        super(function, bl);
    }

    @Override
    public boolean doPlace(Set<BlockPos> set, LevelSimulatedRW levelSimulatedRW, Random random, BlockPos blockPos, BoundingBox boundingBox) {
        int i = random.nextInt(3) + random.nextInt(2) + 6;
        int j = blockPos.getX();
        int k = blockPos.getY();
        int l = blockPos.getZ();
        if (k >= 1 && k + i + 1 < 256) {
            BlockPos blockPos2 = blockPos.below();
            if (!isGrassOrDirt(levelSimulatedRW, blockPos2)) {
                return false;
            }

            if (!this.canPlaceTreeOfHeight(levelSimulatedRW, blockPos, i)) {
                return false;
            }

            this.setDirtAt(levelSimulatedRW, blockPos2);
            this.setDirtAt(levelSimulatedRW, blockPos2.east());
            this.setDirtAt(levelSimulatedRW, blockPos2.south());
            this.setDirtAt(levelSimulatedRW, blockPos2.south().east());
            Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            int m = i - random.nextInt(4);
            int n = 2 - random.nextInt(3);
            int o = j;
            int p = l;
            int q = k + i - 1;

            for (int r = 0; r < i; r++) {
                if (r >= m && n > 0) {
                    o += direction.getStepX();
                    p += direction.getStepZ();
                    n--;
                }

                int s = k + r;
                BlockPos blockPos3 = new BlockPos(o, s, p);
                if (isAirOrLeaves(levelSimulatedRW, blockPos3)) {
                    this.placeLogAt(set, levelSimulatedRW, blockPos3, boundingBox);
                    this.placeLogAt(set, levelSimulatedRW, blockPos3.east(), boundingBox);
                    this.placeLogAt(set, levelSimulatedRW, blockPos3.south(), boundingBox);
                    this.placeLogAt(set, levelSimulatedRW, blockPos3.east().south(), boundingBox);
                }
            }

            for (int t = -2; t <= 0; t++) {
                for (int u = -2; u <= 0; u++) {
                    int v = -1;
                    this.placeLeafAt(levelSimulatedRW, o + t, q + v, p + u, boundingBox, set);
                    this.placeLeafAt(levelSimulatedRW, 1 + o - t, q + v, p + u, boundingBox, set);
                    this.placeLeafAt(levelSimulatedRW, o + t, q + v, 1 + p - u, boundingBox, set);
                    this.placeLeafAt(levelSimulatedRW, 1 + o - t, q + v, 1 + p - u, boundingBox, set);
                    if ((t > -2 || u > -1) && (t != -1 || u != -2)) {
                        int var29 = 1;
                        this.placeLeafAt(levelSimulatedRW, o + t, q + var29, p + u, boundingBox, set);
                        this.placeLeafAt(levelSimulatedRW, 1 + o - t, q + var29, p + u, boundingBox, set);
                        this.placeLeafAt(levelSimulatedRW, o + t, q + var29, 1 + p - u, boundingBox, set);
                        this.placeLeafAt(levelSimulatedRW, 1 + o - t, q + var29, 1 + p - u, boundingBox, set);
                    }
                }
            }

            if (random.nextBoolean()) {
                this.placeLeafAt(levelSimulatedRW, o, q + 2, p, boundingBox, set);
                this.placeLeafAt(levelSimulatedRW, o + 1, q + 2, p, boundingBox, set);
                this.placeLeafAt(levelSimulatedRW, o + 1, q + 2, p + 1, boundingBox, set);
                this.placeLeafAt(levelSimulatedRW, o, q + 2, p + 1, boundingBox, set);
            }

            for (int w = -3; w <= 4; w++) {
                for (int x = -3; x <= 4; x++) {
                    if ((w != -3 || x != -3) && (w != -3 || x != 4) && (w != 4 || x != -3) && (w != 4 || x != 4) && (Math.abs(w) < 3 || Math.abs(x) < 3)) {
                        this.placeLeafAt(levelSimulatedRW, o + w, q, p + x, boundingBox, set);
                    }
                }
            }

            for (int y = -1; y <= 2; y++) {
                for (int z = -1; z <= 2; z++) {
                    if ((y < 0 || y > 1 || z < 0 || z > 1) && random.nextInt(3) <= 0) {
                        int ab = random.nextInt(3) + 2;

                        for (int bb = 0; bb < ab; bb++) {
                            this.placeLogAt(set, levelSimulatedRW, new BlockPos(j + y, q - bb - 1, l + z), boundingBox);
                        }

                        for (int cb = -1; cb <= 1; cb++) {
                            for (int db = -1; db <= 1; db++) {
                                this.placeLeafAt(levelSimulatedRW, o + y + cb, q, p + z + db, boundingBox, set);
                            }
                        }

                        for (int eb = -2; eb <= 2; eb++) {
                            for (int fb = -2; fb <= 2; fb++) {
                                if (Math.abs(eb) != 2 || Math.abs(fb) != 2) {
                                    this.placeLeafAt(levelSimulatedRW, o + y + eb, q - 1, p + z + fb, boundingBox, set);
                                }
                            }
                        }
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    private boolean canPlaceTreeOfHeight(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos, int i) {
        int j = blockPos.getX();
        int k = blockPos.getY();
        int l = blockPos.getZ();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int m = 0; m <= i + 1; m++) {
            int n = 1;
            if (m == 0) {
                n = 0;
            }

            if (m >= i - 1) {
                n = 2;
            }

            for (int o = -n; o <= n; o++) {
                for (int p = -n; p <= n; p++) {
                    if (!isFree(levelSimulatedReader, mutableBlockPos.set(j + o, k + m, l + p))) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    private void placeLogAt(Set<BlockPos> set, LevelSimulatedRW levelSimulatedRW, BlockPos blockPos, BoundingBox boundingBox) {
        if (isFree(levelSimulatedRW, blockPos)) {
            this.setBlock(set, levelSimulatedRW, blockPos, LOG, boundingBox);
        }
    }

    private void placeLeafAt(LevelSimulatedRW levelSimulatedRW, int i, int j, int k, BoundingBox boundingBox, Set<BlockPos> set) {
        BlockPos blockPos = new BlockPos(i, j, k);
        if (isAir(levelSimulatedRW, blockPos)) {
            this.setBlock(set, levelSimulatedRW, blockPos, LEAVES, boundingBox);
        }
    }
}

