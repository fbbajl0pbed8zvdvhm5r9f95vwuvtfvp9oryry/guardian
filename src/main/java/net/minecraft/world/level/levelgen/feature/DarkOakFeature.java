package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelSimulatedRW;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.MegaTreeConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class DarkOakFeature extends AbstractTreeFeature<MegaTreeConfiguration> {
    public DarkOakFeature(Function<Dynamic<?>, ? extends MegaTreeConfiguration> function) {
        super(function);
    }

    public boolean doPlace(
        LevelSimulatedRW levelSimulatedRW,
        Random random,
        BlockPos blockPos,
        Set<BlockPos> set,
        Set<BlockPos> set2,
        BoundingBox boundingBox,
        MegaTreeConfiguration megaTreeConfiguration
    ) {
        int i = random.nextInt(3) + random.nextInt(2) + megaTreeConfiguration.baseHeight;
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
                    this.placeLog(levelSimulatedRW, random, blockPos3, set, boundingBox, megaTreeConfiguration);
                    this.placeLog(levelSimulatedRW, random, blockPos3.east(), set, boundingBox, megaTreeConfiguration);
                    this.placeLog(levelSimulatedRW, random, blockPos3.south(), set, boundingBox, megaTreeConfiguration);
                    this.placeLog(levelSimulatedRW, random, blockPos3.east().south(), set, boundingBox, megaTreeConfiguration);
                }
            }

            for (int t = -2; t <= 0; t++) {
                for (int u = -2; u <= 0; u++) {
                    int v = -1;
                    this.placeLeaf(levelSimulatedRW, random, new BlockPos(o + t, q + v, p + u), set2, boundingBox, megaTreeConfiguration);
                    this.placeLeaf(levelSimulatedRW, random, new BlockPos(1 + o - t, q + v, p + u), set2, boundingBox, megaTreeConfiguration);
                    this.placeLeaf(levelSimulatedRW, random, new BlockPos(o + t, q + v, 1 + p - u), set2, boundingBox, megaTreeConfiguration);
                    this.placeLeaf(levelSimulatedRW, random, new BlockPos(1 + o - t, q + v, 1 + p - u), set2, boundingBox, megaTreeConfiguration);
                    if ((t > -2 || u > -1) && (t != -1 || u != -2)) {
                        int var31 = 1;
                        this.placeLeaf(levelSimulatedRW, random, new BlockPos(o + t, q + var31, p + u), set2, boundingBox, megaTreeConfiguration);
                        this.placeLeaf(levelSimulatedRW, random, new BlockPos(1 + o - t, q + var31, p + u), set2, boundingBox, megaTreeConfiguration);
                        this.placeLeaf(levelSimulatedRW, random, new BlockPos(o + t, q + var31, 1 + p - u), set2, boundingBox, megaTreeConfiguration);
                        this.placeLeaf(levelSimulatedRW, random, new BlockPos(1 + o - t, q + var31, 1 + p - u), set2, boundingBox, megaTreeConfiguration);
                    }
                }
            }

            if (random.nextBoolean()) {
                this.placeLeaf(levelSimulatedRW, random, new BlockPos(o, q + 2, p), set2, boundingBox, megaTreeConfiguration);
                this.placeLeaf(levelSimulatedRW, random, new BlockPos(o + 1, q + 2, p), set2, boundingBox, megaTreeConfiguration);
                this.placeLeaf(levelSimulatedRW, random, new BlockPos(o + 1, q + 2, p + 1), set2, boundingBox, megaTreeConfiguration);
                this.placeLeaf(levelSimulatedRW, random, new BlockPos(o, q + 2, p + 1), set2, boundingBox, megaTreeConfiguration);
            }

            for (int w = -3; w <= 4; w++) {
                for (int x = -3; x <= 4; x++) {
                    if ((w != -3 || x != -3) && (w != -3 || x != 4) && (w != 4 || x != -3) && (w != 4 || x != 4) && (Math.abs(w) < 3 || Math.abs(x) < 3)) {
                        this.placeLeaf(levelSimulatedRW, random, new BlockPos(o + w, q, p + x), set2, boundingBox, megaTreeConfiguration);
                    }
                }
            }

            for (int y = -1; y <= 2; y++) {
                for (int z = -1; z <= 2; z++) {
                    if ((y < 0 || y > 1 || z < 0 || z > 1) && random.nextInt(3) <= 0) {
                        int ab = random.nextInt(3) + 2;

                        for (int bb = 0; bb < ab; bb++) {
                            this.placeLog(levelSimulatedRW, random, new BlockPos(j + y, q - bb - 1, l + z), set, boundingBox, megaTreeConfiguration);
                        }

                        for (int cb = -1; cb <= 1; cb++) {
                            for (int db = -1; db <= 1; db++) {
                                this.placeLeaf(levelSimulatedRW, random, new BlockPos(o + y + cb, q, p + z + db), set2, boundingBox, megaTreeConfiguration);
                            }
                        }

                        for (int eb = -2; eb <= 2; eb++) {
                            for (int fb = -2; fb <= 2; fb++) {
                                if (Math.abs(eb) != 2 || Math.abs(fb) != 2) {
                                    this.placeLeaf(
                                        levelSimulatedRW, random, new BlockPos(o + y + eb, q - 1, p + z + fb), set2, boundingBox, megaTreeConfiguration
                                    );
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
}

