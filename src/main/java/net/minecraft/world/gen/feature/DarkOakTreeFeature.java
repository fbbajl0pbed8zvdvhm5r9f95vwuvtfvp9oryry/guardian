package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.ModifiableTestableWorld;
import net.minecraft.world.TestableWorld;

public class DarkOakTreeFeature extends AbstractTreeFeature<MegaTreeFeatureConfig> {
    public DarkOakTreeFeature(Function<Dynamic<?>, ? extends MegaTreeFeatureConfig> configFactory) {
        super(configFactory);
    }

    public boolean generate(
        ModifiableTestableWorld modifiableTestableWorld,
        Random random,
        BlockPos blockPos,
        Set<BlockPos> set,
        Set<BlockPos> set2,
        BlockBox blockBox,
        MegaTreeFeatureConfig megaTreeFeatureConfig
    ) {
        int i = random.nextInt(3) + random.nextInt(2) + megaTreeFeatureConfig.baseHeight;
        int j = blockPos.getX();
        int k = blockPos.getY();
        int l = blockPos.getZ();
        if (k >= 1 && k + i + 1 < 256) {
            BlockPos blockPos2 = blockPos.down();
            if (!isNaturalDirtOrGrass(modifiableTestableWorld, blockPos2)) {
                return false;
            }

            if (!this.doesTreeFit(modifiableTestableWorld, blockPos, i)) {
                return false;
            }

            this.setToDirt(modifiableTestableWorld, blockPos2);
            this.setToDirt(modifiableTestableWorld, blockPos2.east());
            this.setToDirt(modifiableTestableWorld, blockPos2.south());
            this.setToDirt(modifiableTestableWorld, blockPos2.south().east());
            Direction direction = Direction.Type.HORIZONTAL.random(random);
            int m = i - random.nextInt(4);
            int n = 2 - random.nextInt(3);
            int o = j;
            int p = l;
            int q = k + i - 1;

            for (int r = 0; r < i; r++) {
                if (r >= m && n > 0) {
                    o += direction.getOffsetX();
                    p += direction.getOffsetZ();
                    n--;
                }

                int s = k + r;
                BlockPos blockPos3 = new BlockPos(o, s, p);
                if (isAirOrLeaves(modifiableTestableWorld, blockPos3)) {
                    this.setLogBlockState(modifiableTestableWorld, random, blockPos3, set, blockBox, megaTreeFeatureConfig);
                    this.setLogBlockState(modifiableTestableWorld, random, blockPos3.east(), set, blockBox, megaTreeFeatureConfig);
                    this.setLogBlockState(modifiableTestableWorld, random, blockPos3.south(), set, blockBox, megaTreeFeatureConfig);
                    this.setLogBlockState(modifiableTestableWorld, random, blockPos3.east().south(), set, blockBox, megaTreeFeatureConfig);
                }
            }

            for (int t = -2; t <= 0; t++) {
                for (int u = -2; u <= 0; u++) {
                    int v = -1;
                    this.setLeavesBlockState(modifiableTestableWorld, random, new BlockPos(o + t, q + v, p + u), set2, blockBox, megaTreeFeatureConfig);
                    this.setLeavesBlockState(modifiableTestableWorld, random, new BlockPos(1 + o - t, q + v, p + u), set2, blockBox, megaTreeFeatureConfig);
                    this.setLeavesBlockState(modifiableTestableWorld, random, new BlockPos(o + t, q + v, 1 + p - u), set2, blockBox, megaTreeFeatureConfig);
                    this.setLeavesBlockState(modifiableTestableWorld, random, new BlockPos(1 + o - t, q + v, 1 + p - u), set2, blockBox, megaTreeFeatureConfig);
                    if ((t > -2 || u > -1) && (t != -1 || u != -2)) {
                        int var31 = 1;
                        this.setLeavesBlockState(modifiableTestableWorld, random, new BlockPos(o + t, q + var31, p + u), set2, blockBox, megaTreeFeatureConfig);
                        this.setLeavesBlockState(
                            modifiableTestableWorld, random, new BlockPos(1 + o - t, q + var31, p + u), set2, blockBox, megaTreeFeatureConfig
                        );
                        this.setLeavesBlockState(
                            modifiableTestableWorld, random, new BlockPos(o + t, q + var31, 1 + p - u), set2, blockBox, megaTreeFeatureConfig
                        );
                        this.setLeavesBlockState(
                            modifiableTestableWorld, random, new BlockPos(1 + o - t, q + var31, 1 + p - u), set2, blockBox, megaTreeFeatureConfig
                        );
                    }
                }
            }

            if (random.nextBoolean()) {
                this.setLeavesBlockState(modifiableTestableWorld, random, new BlockPos(o, q + 2, p), set2, blockBox, megaTreeFeatureConfig);
                this.setLeavesBlockState(modifiableTestableWorld, random, new BlockPos(o + 1, q + 2, p), set2, blockBox, megaTreeFeatureConfig);
                this.setLeavesBlockState(modifiableTestableWorld, random, new BlockPos(o + 1, q + 2, p + 1), set2, blockBox, megaTreeFeatureConfig);
                this.setLeavesBlockState(modifiableTestableWorld, random, new BlockPos(o, q + 2, p + 1), set2, blockBox, megaTreeFeatureConfig);
            }

            for (int w = -3; w <= 4; w++) {
                for (int x = -3; x <= 4; x++) {
                    if ((w != -3 || x != -3) && (w != -3 || x != 4) && (w != 4 || x != -3) && (w != 4 || x != 4) && (Math.abs(w) < 3 || Math.abs(x) < 3)) {
                        this.setLeavesBlockState(modifiableTestableWorld, random, new BlockPos(o + w, q, p + x), set2, blockBox, megaTreeFeatureConfig);
                    }
                }
            }

            for (int y = -1; y <= 2; y++) {
                for (int z = -1; z <= 2; z++) {
                    if ((y < 0 || y > 1 || z < 0 || z > 1) && random.nextInt(3) <= 0) {
                        int ab = random.nextInt(3) + 2;

                        for (int bb = 0; bb < ab; bb++) {
                            this.setLogBlockState(modifiableTestableWorld, random, new BlockPos(j + y, q - bb - 1, l + z), set, blockBox, megaTreeFeatureConfig);
                        }

                        for (int cb = -1; cb <= 1; cb++) {
                            for (int db = -1; db <= 1; db++) {
                                this.setLeavesBlockState(
                                    modifiableTestableWorld, random, new BlockPos(o + y + cb, q, p + z + db), set2, blockBox, megaTreeFeatureConfig
                                );
                            }
                        }

                        for (int eb = -2; eb <= 2; eb++) {
                            for (int fb = -2; fb <= 2; fb++) {
                                if (Math.abs(eb) != 2 || Math.abs(fb) != 2) {
                                    this.setLeavesBlockState(
                                        modifiableTestableWorld, random, new BlockPos(o + y + eb, q - 1, p + z + fb), set2, blockBox, megaTreeFeatureConfig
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

    private boolean doesTreeFit(TestableWorld world, BlockPos pos, int treeHeight) {
        int i = pos.getX();
        int j = pos.getY();
        int k = pos.getZ();
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int l = 0; l <= treeHeight + 1; l++) {
            int m = 1;
            if (l == 0) {
                m = 0;
            }

            if (l >= treeHeight - 1) {
                m = 2;
            }

            for (int n = -m; n <= m; n++) {
                for (int o = -m; o <= m; o++) {
                    if (!canTreeReplace(world, mutable.set(i + n, j + l, k + o))) {
                        return false;
                    }
                }
            }
        }

        return true;
    }
}

