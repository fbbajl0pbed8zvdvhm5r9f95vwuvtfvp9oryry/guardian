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
import net.minecraft.world.TestableWorld;

public class DarkOakTreeFeature extends AbstractTreeFeature<DefaultFeatureConfig> {
    private static final BlockState LOG = Blocks.DARK_OAK_LOG.getDefaultState();
    private static final BlockState LEAVES = Blocks.DARK_OAK_LEAVES.getDefaultState();

    public DarkOakTreeFeature(Function<Dynamic<?>, ? extends DefaultFeatureConfig> configFactory, boolean emitNeighborBlockUpdates) {
        super(configFactory, emitNeighborBlockUpdates);
    }

    @Override
    public boolean generate(Set<BlockPos> logPositions, ModifiableTestableWorld world, Random random, BlockPos pos, BlockBox blockBox) {
        int i = random.nextInt(3) + random.nextInt(2) + 6;
        int j = pos.getX();
        int k = pos.getY();
        int l = pos.getZ();
        if (k >= 1 && k + i + 1 < 256) {
            BlockPos blockPos = pos.down();
            if (!isNaturalDirtOrGrass(world, blockPos)) {
                return false;
            }

            if (!this.doesTreeFit(world, pos, i)) {
                return false;
            }

            this.setToDirt(world, blockPos);
            this.setToDirt(world, blockPos.east());
            this.setToDirt(world, blockPos.south());
            this.setToDirt(world, blockPos.south().east());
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
                BlockPos blockPos2 = new BlockPos(o, s, p);
                if (isAirOrLeaves(world, blockPos2)) {
                    this.addLog(logPositions, world, blockPos2, blockBox);
                    this.addLog(logPositions, world, blockPos2.east(), blockBox);
                    this.addLog(logPositions, world, blockPos2.south(), blockBox);
                    this.addLog(logPositions, world, blockPos2.east().south(), blockBox);
                }
            }

            for (int t = -2; t <= 0; t++) {
                for (int u = -2; u <= 0; u++) {
                    int v = -1;
                    this.addLeaves(world, o + t, q + v, p + u, blockBox, logPositions);
                    this.addLeaves(world, 1 + o - t, q + v, p + u, blockBox, logPositions);
                    this.addLeaves(world, o + t, q + v, 1 + p - u, blockBox, logPositions);
                    this.addLeaves(world, 1 + o - t, q + v, 1 + p - u, blockBox, logPositions);
                    if ((t > -2 || u > -1) && (t != -1 || u != -2)) {
                        int var29 = 1;
                        this.addLeaves(world, o + t, q + var29, p + u, blockBox, logPositions);
                        this.addLeaves(world, 1 + o - t, q + var29, p + u, blockBox, logPositions);
                        this.addLeaves(world, o + t, q + var29, 1 + p - u, blockBox, logPositions);
                        this.addLeaves(world, 1 + o - t, q + var29, 1 + p - u, blockBox, logPositions);
                    }
                }
            }

            if (random.nextBoolean()) {
                this.addLeaves(world, o, q + 2, p, blockBox, logPositions);
                this.addLeaves(world, o + 1, q + 2, p, blockBox, logPositions);
                this.addLeaves(world, o + 1, q + 2, p + 1, blockBox, logPositions);
                this.addLeaves(world, o, q + 2, p + 1, blockBox, logPositions);
            }

            for (int w = -3; w <= 4; w++) {
                for (int x = -3; x <= 4; x++) {
                    if ((w != -3 || x != -3) && (w != -3 || x != 4) && (w != 4 || x != -3) && (w != 4 || x != 4) && (Math.abs(w) < 3 || Math.abs(x) < 3)) {
                        this.addLeaves(world, o + w, q, p + x, blockBox, logPositions);
                    }
                }
            }

            for (int y = -1; y <= 2; y++) {
                for (int z = -1; z <= 2; z++) {
                    if ((y < 0 || y > 1 || z < 0 || z > 1) && random.nextInt(3) <= 0) {
                        int ab = random.nextInt(3) + 2;

                        for (int bb = 0; bb < ab; bb++) {
                            this.addLog(logPositions, world, new BlockPos(j + y, q - bb - 1, l + z), blockBox);
                        }

                        for (int cb = -1; cb <= 1; cb++) {
                            for (int db = -1; db <= 1; db++) {
                                this.addLeaves(world, o + y + cb, q, p + z + db, blockBox, logPositions);
                            }
                        }

                        for (int eb = -2; eb <= 2; eb++) {
                            for (int fb = -2; fb <= 2; fb++) {
                                if (Math.abs(eb) != 2 || Math.abs(fb) != 2) {
                                    this.addLeaves(world, o + y + eb, q - 1, p + z + fb, blockBox, logPositions);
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

    private void addLog(Set<BlockPos> logPositions, ModifiableTestableWorld world, BlockPos pos, BlockBox blockBox) {
        if (canTreeReplace(world, pos)) {
            this.setBlockState(logPositions, world, pos, LOG, blockBox);
        }
    }

    private void addLeaves(ModifiableTestableWorld modifiableTestableWorld, int x, int y, int z, BlockBox blockBox, Set<BlockPos> set) {
        BlockPos blockPos = new BlockPos(x, y, z);
        if (isAir(modifiableTestableWorld, blockPos)) {
            this.setBlockState(set, modifiableTestableWorld, blockPos, LEAVES, blockBox);
        }
    }
}

