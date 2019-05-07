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

public class BirchTreeFeature extends AbstractTreeFeature<FlowerConfiguration> {
    private static final BlockState LOG = Blocks.BIRCH_LOG.defaultState();
    private static final BlockState LEAVES = Blocks.BIRCH_LEAVES.defaultState();
    private final boolean tall;

    public BirchTreeFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function, boolean bl, boolean bl2) {
        super(function, bl);
        this.tall = bl2;
    }

    @Override
    public boolean doPlace(Set<BlockPos> set, C_97772630 c_97772630, Random random, BlockPos blockPos, StructureBox structureBox) {
        int i = random.nextInt(3) + 5;
        if (this.tall) {
            i += random.nextInt(7);
        }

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
                        } else if (!m_11495834(c_97772630, mutable.set(l, j, m))) {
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

                for (int n = blockPos.getY() - 3 + i; n <= blockPos.getY() + i; n++) {
                    int o = n - (blockPos.getY() + i);
                    int p = 1 - o / 2;

                    for (int q = blockPos.getX() - p; q <= blockPos.getX() + p; q++) {
                        int r = q - blockPos.getX();

                        for (int s = blockPos.getZ() - p; s <= blockPos.getZ() + p; s++) {
                            int t = s - blockPos.getZ();
                            if (Math.abs(r) != p || Math.abs(t) != p || random.nextInt(2) != 0 && o != 0) {
                                BlockPos blockPos2 = new BlockPos(q, n, s);
                                if (m_97620912(c_97772630, blockPos2)) {
                                    this.setBlockState(set, c_97772630, blockPos2, LEAVES, structureBox);
                                }
                            }
                        }
                    }
                }

                for (int u = 0; u < i; u++) {
                    if (m_97620912(c_97772630, blockPos.up(u))) {
                        this.setBlockState(set, c_97772630, blockPos.up(u), LOG, structureBox);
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

