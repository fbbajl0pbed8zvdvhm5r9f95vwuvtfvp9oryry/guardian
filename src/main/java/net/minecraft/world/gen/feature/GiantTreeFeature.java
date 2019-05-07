package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.block.state.BlockState;
import net.minecraft.unmapped.C_0731075;
import net.minecraft.unmapped.C_3994775;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.structure.StructureBox;

public abstract class GiantTreeFeature<T extends Configuration> extends AbstractTreeFeature<T> {
    protected final int baseHeight;
    protected final BlockState log;
    protected final BlockState leaves;
    protected final int bonusHeight;

    public GiantTreeFeature(Function<Dynamic<?>, ? extends T> function, boolean bl, int i, int j, BlockState blockState, BlockState blockState2) {
        super(function, bl);
        this.baseHeight = i;
        this.bonusHeight = j;
        this.log = blockState;
        this.leaves = blockState2;
    }

    protected int getRandomHeight(Random random) {
        int i = random.nextInt(3) + this.baseHeight;
        if (this.bonusHeight > 1) {
            i += random.nextInt(this.bonusHeight);
        }

        return i;
    }

    private boolean canGrow(C_0731075 c_0731075, BlockPos blockPos, int i) {
        boolean bl = true;
        if (blockPos.getY() >= 1 && blockPos.getY() + i + 1 <= 256) {
            for (int j = 0; j <= 1 + i; j++) {
                int k = 2;
                if (j == 0) {
                    k = 1;
                } else if (j >= 1 + i - 2) {
                    k = 2;
                }

                for (int l = -k; l <= k && bl; l++) {
                    for (int m = -k; m <= k && bl; m++) {
                        if (blockPos.getY() + j < 0 || blockPos.getY() + j >= 256 || !m_6738868(c_0731075, blockPos.add(l, j, m))) {
                            bl = false;
                        }
                    }
                }
            }

            return bl;
        } else {
            return false;
        }
    }

    private boolean checkAndPlaceDirtUnderneath(C_3994775 c_3994775, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.down();
        if (m_1939281(c_3994775, blockPos2) && blockPos.getY() >= 2) {
            this.m_9719545(c_3994775, blockPos2);
            this.m_9719545(c_3994775, blockPos2.east());
            this.m_9719545(c_3994775, blockPos2.south());
            this.m_9719545(c_3994775, blockPos2.south().east());
            return true;
        } else {
            return false;
        }
    }

    protected boolean canGrowAt(C_3994775 c_3994775, BlockPos blockPos, int i) {
        return this.canGrow(c_3994775, blockPos, i) && this.checkAndPlaceDirtUnderneath(c_3994775, blockPos);
    }

    protected void placeLeavesRingStrict(C_3994775 c_3994775, BlockPos blockPos, int i, StructureBox structureBox, Set<BlockPos> set) {
        int j = i * i;

        for (int k = -i; k <= i + 1; k++) {
            for (int l = -i; l <= i + 1; l++) {
                int m = Math.min(Math.abs(k), Math.abs(k - 1));
                int n = Math.min(Math.abs(l), Math.abs(l - 1));
                if (m + n < 7 && m * m + n * n <= j) {
                    BlockPos blockPos2 = blockPos.add(k, 0, l);
                    if (m_1598654(c_3994775, blockPos2)) {
                        this.setBlockState(set, c_3994775, blockPos2, this.leaves, structureBox);
                    }
                }
            }
        }
    }

    protected void placeLeavesRing(C_3994775 c_3994775, BlockPos blockPos, int i, StructureBox structureBox, Set<BlockPos> set) {
        int j = i * i;

        for (int k = -i; k <= i; k++) {
            for (int l = -i; l <= i; l++) {
                if (k * k + l * l <= j) {
                    BlockPos blockPos2 = blockPos.add(k, 0, l);
                    if (m_1598654(c_3994775, blockPos2)) {
                        this.setBlockState(set, c_3994775, blockPos2, this.leaves, structureBox);
                    }
                }
            }
        }
    }
}

