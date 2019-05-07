package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.unmapped.C_97772630;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.structure.StructureBox;

public class SpruceTreeFeature extends AbstractTreeFeature<FlowerConfiguration> {
    private static final BlockState LOG = Blocks.SPRUCE_LOG.defaultState();
    private static final BlockState LEAVES = Blocks.SPRUCE_LEAVES.defaultState();

    public SpruceTreeFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function, boolean bl) {
        super(function, bl);
    }

    @Override
    public boolean doPlace(Set<BlockPos> set, C_97772630 c_97772630, Random random, BlockPos blockPos, StructureBox structureBox) {
        int i = random.nextInt(4) + 6;
        int j = 1 + random.nextInt(2);
        int k = i - j;
        int l = 2 + random.nextInt(2);
        boolean bl = true;
        if (blockPos.getY() >= 1 && blockPos.getY() + i + 1 <= 256) {
            for (int m = blockPos.getY(); m <= blockPos.getY() + 1 + i && bl; m++) {
                int n;
                if (m - blockPos.getY() < j) {
                    n = 0;
                } else {
                    n = l;
                }

                BlockPos.Mutable mutable = new BlockPos.Mutable();

                for (int p = blockPos.getX() - n; p <= blockPos.getX() + n && bl; p++) {
                    for (int q = blockPos.getZ() - n; q <= blockPos.getZ() + n && bl; q++) {
                        if (m >= 0 && m < 256) {
                            mutable.set(p, m, q);
                            if (!m_97620912(c_97772630, mutable)) {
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
            }

            if (m_81421218(c_97772630, blockPos.down()) && blockPos.getY() < 256 - i - 1) {
                this.m_15780585(c_97772630, blockPos.down());
                int r = random.nextInt(2);
                int s = 1;
                int t = 0;

                for (int u = 0; u <= k; u++) {
                    int v = blockPos.getY() + i - u;

                    for (int w = blockPos.getX() - r; w <= blockPos.getX() + r; w++) {
                        int x = w - blockPos.getX();

                        for (int y = blockPos.getZ() - r; y <= blockPos.getZ() + r; y++) {
                            int z = y - blockPos.getZ();
                            if (Math.abs(x) != r || Math.abs(z) != r || r <= 0) {
                                BlockPos blockPos2 = new BlockPos(w, v, y);
                                if (m_97620912(c_97772630, blockPos2) || m_14290139(c_97772630, blockPos2)) {
                                    this.setBlockState(set, c_97772630, blockPos2, LEAVES, structureBox);
                                }
                            }
                        }
                    }

                    if (r >= s) {
                        r = t;
                        t = 1;
                        if (++s > l) {
                            s = l;
                        }
                    } else {
                        r++;
                    }
                }

                int ab = random.nextInt(3);

                for (int bb = 0; bb < i - ab; bb++) {
                    if (m_97620912(c_97772630, blockPos.up(bb))) {
                        this.setBlockState(set, c_97772630, blockPos.up(bb), LOG, structureBox);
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
}

