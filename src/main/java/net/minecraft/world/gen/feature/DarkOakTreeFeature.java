package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.unmapped.C_0731075;
import net.minecraft.unmapped.C_3994775;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.gen.structure.StructureBox;

public class DarkOakTreeFeature extends AbstractTreeFeature<FlowerConfiguration> {
    private static final BlockState LOG = Blocks.DARK_OAK_LOG.defaultState();
    private static final BlockState LEAVES = Blocks.DARK_OAK_LEAVES.defaultState();

    public DarkOakTreeFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function, boolean bl) {
        super(function, bl);
    }

    @Override
    public boolean doPlace(Set<BlockPos> set, C_3994775 c_3994775, Random random, BlockPos blockPos, StructureBox structureBox) {
        int i = random.nextInt(3) + random.nextInt(2) + 6;
        int j = blockPos.getX();
        int k = blockPos.getY();
        int l = blockPos.getZ();
        if (k >= 1 && k + i + 1 < 256) {
            BlockPos blockPos2 = blockPos.down();
            if (!m_1939281(c_3994775, blockPos2)) {
                return false;
            }

            if (!this.isValidHeight(c_3994775, blockPos, i)) {
                return false;
            }

            this.m_9719545(c_3994775, blockPos2);
            this.m_9719545(c_3994775, blockPos2.east());
            this.m_9719545(c_3994775, blockPos2.south());
            this.m_9719545(c_3994775, blockPos2.south().east());
            Direction direction = Direction.Plane.HORIZONTAL.pick(random);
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
                if (m_1598654(c_3994775, blockPos3)) {
                    this.placeLog(set, c_3994775, blockPos3, structureBox);
                    this.placeLog(set, c_3994775, blockPos3.east(), structureBox);
                    this.placeLog(set, c_3994775, blockPos3.south(), structureBox);
                    this.placeLog(set, c_3994775, blockPos3.east().south(), structureBox);
                }
            }

            for (int t = -2; t <= 0; t++) {
                for (int u = -2; u <= 0; u++) {
                    int v = -1;
                    this.placeLeaves(c_3994775, o + t, q + v, p + u, structureBox, set);
                    this.placeLeaves(c_3994775, 1 + o - t, q + v, p + u, structureBox, set);
                    this.placeLeaves(c_3994775, o + t, q + v, 1 + p - u, structureBox, set);
                    this.placeLeaves(c_3994775, 1 + o - t, q + v, 1 + p - u, structureBox, set);
                    if ((t > -2 || u > -1) && (t != -1 || u != -2)) {
                        int var29 = 1;
                        this.placeLeaves(c_3994775, o + t, q + var29, p + u, structureBox, set);
                        this.placeLeaves(c_3994775, 1 + o - t, q + var29, p + u, structureBox, set);
                        this.placeLeaves(c_3994775, o + t, q + var29, 1 + p - u, structureBox, set);
                        this.placeLeaves(c_3994775, 1 + o - t, q + var29, 1 + p - u, structureBox, set);
                    }
                }
            }

            if (random.nextBoolean()) {
                this.placeLeaves(c_3994775, o, q + 2, p, structureBox, set);
                this.placeLeaves(c_3994775, o + 1, q + 2, p, structureBox, set);
                this.placeLeaves(c_3994775, o + 1, q + 2, p + 1, structureBox, set);
                this.placeLeaves(c_3994775, o, q + 2, p + 1, structureBox, set);
            }

            for (int w = -3; w <= 4; w++) {
                for (int x = -3; x <= 4; x++) {
                    if ((w != -3 || x != -3) && (w != -3 || x != 4) && (w != 4 || x != -3) && (w != 4 || x != 4) && (Math.abs(w) < 3 || Math.abs(x) < 3)) {
                        this.placeLeaves(c_3994775, o + w, q, p + x, structureBox, set);
                    }
                }
            }

            for (int y = -1; y <= 2; y++) {
                for (int z = -1; z <= 2; z++) {
                    if ((y < 0 || y > 1 || z < 0 || z > 1) && random.nextInt(3) <= 0) {
                        int ab = random.nextInt(3) + 2;

                        for (int bb = 0; bb < ab; bb++) {
                            this.placeLog(set, c_3994775, new BlockPos(j + y, q - bb - 1, l + z), structureBox);
                        }

                        for (int cb = -1; cb <= 1; cb++) {
                            for (int db = -1; db <= 1; db++) {
                                this.placeLeaves(c_3994775, o + y + cb, q, p + z + db, structureBox, set);
                            }
                        }

                        for (int eb = -2; eb <= 2; eb++) {
                            for (int fb = -2; fb <= 2; fb++) {
                                if (Math.abs(eb) != 2 || Math.abs(fb) != 2) {
                                    this.placeLeaves(c_3994775, o + y + eb, q - 1, p + z + fb, structureBox, set);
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

    private boolean isValidHeight(C_0731075 c_0731075, BlockPos blockPos, int i) {
        int j = blockPos.getX();
        int k = blockPos.getY();
        int l = blockPos.getZ();
        BlockPos.Mutable mutable = new BlockPos.Mutable();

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
                    if (!m_6738868(c_0731075, mutable.set(j + o, k + m, l + p))) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    private void placeLog(Set<BlockPos> set, C_3994775 c_3994775, BlockPos blockPos, StructureBox structureBox) {
        if (m_6738868(c_3994775, blockPos)) {
            this.setBlockState(set, c_3994775, blockPos, LOG, structureBox);
        }
    }

    private void placeLeaves(C_3994775 c_3994775, int i, int j, int k, StructureBox structureBox, Set<BlockPos> set) {
        BlockPos blockPos = new BlockPos(i, j, k);
        if (m_6934384(c_3994775, blockPos)) {
            this.setBlockState(set, c_3994775, blockPos, LEAVES, structureBox);
        }
    }
}

