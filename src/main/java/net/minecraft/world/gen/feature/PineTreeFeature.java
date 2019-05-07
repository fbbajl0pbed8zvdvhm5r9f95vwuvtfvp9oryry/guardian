package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.unmapped.C_3994775;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.structure.StructureBox;

public class PineTreeFeature extends AbstractTreeFeature<FlowerConfiguration> {
    private static final BlockState LOG = Blocks.SPRUCE_LOG.defaultState();
    private static final BlockState LEAVES = Blocks.SPRUCE_LEAVES.defaultState();

    public PineTreeFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function, false);
    }

    @Override
    public boolean doPlace(Set<BlockPos> set, C_3994775 c_3994775, Random random, BlockPos blockPos, StructureBox structureBox) {
        int i = random.nextInt(5) + 7;
        int j = i - random.nextInt(2) - 3;
        int k = i - j;
        int l = 1 + random.nextInt(k + 1);
        if (blockPos.getY() >= 1 && blockPos.getY() + i + 1 <= 256) {
            boolean bl = true;

            for (int m = blockPos.getY(); m <= blockPos.getY() + 1 + i && bl; m++) {
                int n = 1;
                if (m - blockPos.getY() < j) {
                    n = 0;
                } else {
                    n = l;
                }

                BlockPos.Mutable mutable = new BlockPos.Mutable();

                for (int o = blockPos.getX() - n; o <= blockPos.getX() + n && bl; o++) {
                    for (int p = blockPos.getZ() - n; p <= blockPos.getZ() + n && bl; p++) {
                        if (m < 0 || m >= 256) {
                            bl = false;
                        } else if (!m_6738868(c_3994775, mutable.set(o, m, p))) {
                            bl = false;
                        }
                    }
                }
            }

            if (!bl) {
                return false;
            }

            if (m_1939281(c_3994775, blockPos.down()) && blockPos.getY() < 256 - i - 1) {
                this.m_9719545(c_3994775, blockPos.down());
                int q = 0;

                for (int r = blockPos.getY() + i; r >= blockPos.getY() + j; r--) {
                    for (int s = blockPos.getX() - q; s <= blockPos.getX() + q; s++) {
                        int t = s - blockPos.getX();

                        for (int u = blockPos.getZ() - q; u <= blockPos.getZ() + q; u++) {
                            int v = u - blockPos.getZ();
                            if (Math.abs(t) != q || Math.abs(v) != q || q <= 0) {
                                BlockPos blockPos2 = new BlockPos(s, r, u);
                                if (m_1598654(c_3994775, blockPos2)) {
                                    this.setBlockState(set, c_3994775, blockPos2, LEAVES, structureBox);
                                }
                            }
                        }
                    }

                    if (q >= 1 && r == blockPos.getY() + j + 1) {
                        q--;
                    } else if (q < l) {
                        q++;
                    }
                }

                for (int w = 0; w < i - 1; w++) {
                    if (m_1598654(c_3994775, blockPos.up(w))) {
                        this.setBlockState(set, c_3994775, blockPos.up(w), LOG, structureBox);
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

