package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.TorchBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class EndExitPortalFeature extends Feature {
    public static final BlockPos PORTAL_POS = new BlockPos(0, 0, 0);
    public static final BlockPos CORNER_POS = new BlockPos(PORTAL_POS.getX() - 4 & -16, 0, PORTAL_POS.getZ() - 4 & -16);
    private final boolean active;

    public EndExitPortalFeature(boolean bl) {
        this.active = bl;
    }

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(
            new BlockPos(blockPos.getX() - 4, blockPos.getY() - 1, blockPos.getZ() - 4),
            new BlockPos(blockPos.getX() + 4, blockPos.getY() + 32, blockPos.getZ() + 4)
        )) {
            double d = mutable.distanceTo(blockPos.getX(), mutable.getY(), blockPos.getZ());
            if (d <= 3.5) {
                if (mutable.getY() < blockPos.getY()) {
                    if (d <= 2.5) {
                        this.setBlockState(world, mutable, Blocks.BEDROCK.defaultState());
                    } else if (mutable.getY() < blockPos.getY()) {
                        this.setBlockState(world, mutable, Blocks.END_STONE.defaultState());
                    }
                } else if (mutable.getY() > blockPos.getY()) {
                    this.setBlockState(world, mutable, Blocks.AIR.defaultState());
                } else if (d > 2.5) {
                    this.setBlockState(world, mutable, Blocks.BEDROCK.defaultState());
                } else if (this.active) {
                    this.setBlockState(world, new BlockPos(mutable), Blocks.END_PORTAL.defaultState());
                } else {
                    this.setBlockState(world, new BlockPos(mutable), Blocks.AIR.defaultState());
                }
            }
        }

        for (int i = 0; i < 4; i++) {
            this.setBlockState(world, blockPos.up(i), Blocks.BEDROCK.defaultState());
        }

        BlockPos blockPos2 = blockPos.up(2);

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            this.setBlockState(world, blockPos2.offset(direction), Blocks.TORCH.defaultState().set(TorchBlock.FACING, direction));
        }

        if (this.active) {
            this.setBlockState(world, blockPos.up(4), Blocks.DRAGON_EGG.defaultState());
        }

        return true;
    }
}

