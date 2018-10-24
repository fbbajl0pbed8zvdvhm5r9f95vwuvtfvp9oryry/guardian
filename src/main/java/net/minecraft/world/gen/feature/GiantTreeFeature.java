package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.Configuration;

public abstract class GiantTreeFeature<T extends Configuration> extends AbstractTreeFeature<T> {
    protected final int baseHeight;
    protected final BlockState log;
    protected final BlockState leaves;
    protected int bonusHeight;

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

    private boolean canGrow(BlockView blockView, BlockPos blockPos, int i) {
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
                        if (blockPos.getY() + j < 0
                            || blockPos.getY() + j >= 256
                            || !this.canReplace(blockView.getBlockState(blockPos.add(l, j, m)).getBlock())) {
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

    private boolean checkAndPlaceDirtUnderneath(WorldAccess worldAccess, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.down();
        Block block = worldAccess.getBlockState(blockPos2).getBlock();
        if ((block == Blocks.GRASS_BLOCK || Block.isDirt(block)) && blockPos.getY() >= 2) {
            this.placeDirt(worldAccess, blockPos2);
            this.placeDirt(worldAccess, blockPos2.east());
            this.placeDirt(worldAccess, blockPos2.south());
            this.placeDirt(worldAccess, blockPos2.south().east());
            return true;
        } else {
            return false;
        }
    }

    protected boolean canGrowAt(WorldAccess worldAccess, BlockPos blockPos, int i) {
        return this.canGrow(worldAccess, blockPos, i) && this.checkAndPlaceDirtUnderneath(worldAccess, blockPos);
    }

    protected void placeLeavesRingStrict(WorldAccess worldAccess, BlockPos blockPos, int i) {
        int j = i * i;

        for (int k = -i; k <= i + 1; k++) {
            for (int l = -i; l <= i + 1; l++) {
                int m = Math.min(Math.abs(k), Math.abs(k - 1));
                int n = Math.min(Math.abs(l), Math.abs(l - 1));
                if (m + n < 7 && m * m + n * n <= j) {
                    BlockPos blockPos2 = blockPos.add(k, 0, l);
                    BlockState blockState = worldAccess.getBlockState(blockPos2);
                    if (blockState.isAir() || blockState.is(BlockTags.LEAVES)) {
                        this.setBlockState(worldAccess, blockPos2, this.leaves);
                    }
                }
            }
        }
    }

    protected void placeLeavesRing(WorldAccess worldAccess, BlockPos blockPos, int i) {
        int j = i * i;

        for (int k = -i; k <= i; k++) {
            for (int l = -i; l <= i; l++) {
                if (k * k + l * l <= j) {
                    BlockPos blockPos2 = blockPos.add(k, 0, l);
                    BlockState blockState = worldAccess.getBlockState(blockPos2);
                    if (blockState.isAir() || blockState.is(BlockTags.LEAVES)) {
                        this.setBlockState(worldAccess, blockPos2, this.leaves);
                    }
                }
            }
        }
    }
}

