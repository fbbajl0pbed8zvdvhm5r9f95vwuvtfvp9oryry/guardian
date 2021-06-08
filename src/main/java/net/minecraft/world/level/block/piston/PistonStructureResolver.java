package net.minecraft.world.level.block.piston;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;

public class PistonStructureResolver {
    public static final int MAX_PUSH_DEPTH = 12;
    private final Level level;
    private final BlockPos pistonPos;
    private final boolean extending;
    private final BlockPos startPos;
    private final Direction pushDirection;
    /**
     * This is a List<BlockPos> of all blocks that will be moved by the piston.
     */
    private final List<BlockPos> toPush = Lists.newArrayList();
    /**
     * This is a List<BlockPos> of blocks that will be destroyed when a piston attempts to move them.
     */
    private final List<BlockPos> toDestroy = Lists.newArrayList();
    private final Direction pistonDirection;

    public PistonStructureResolver(Level level, BlockPos blockPos, Direction direction, boolean bl) {
        this.level = level;
        this.pistonPos = blockPos;
        this.pistonDirection = direction;
        this.extending = bl;
        if (bl) {
            this.pushDirection = direction;
            this.startPos = blockPos.relative(direction);
        } else {
            this.pushDirection = direction.getOpposite();
            this.startPos = blockPos.relative(direction, 2);
        }
    }

    public boolean resolve() {
        this.toPush.clear();
        this.toDestroy.clear();
        BlockState blockState = this.level.getBlockState(this.startPos);
        if (!PistonBaseBlock.isPushable(blockState, this.level, this.startPos, this.pushDirection, false, this.pistonDirection)) {
            if (this.extending && blockState.getPistonPushReaction() == PushReaction.DESTROY) {
                this.toDestroy.add(this.startPos);
                return true;
            } else {
                return false;
            }
        } else {
            if (!this.addBlockLine(this.startPos, this.pushDirection)) {
                return false;
            }

            for (int i = 0; i < this.toPush.size(); i++) {
                BlockPos blockPos = this.toPush.get(i);
                if (isSticky(this.level.getBlockState(blockPos)) && !this.addBranchingBlocks(blockPos)) {
                    return false;
                }
            }

            return true;
        }
    }

    private static boolean isSticky(BlockState blockState) {
        return blockState.is(Blocks.SLIME_BLOCK) || blockState.is(Blocks.HONEY_BLOCK);
    }

    private static boolean canStickToEachOther(BlockState blockState, BlockState blockState2) {
        if (blockState.is(Blocks.HONEY_BLOCK) && blockState2.is(Blocks.SLIME_BLOCK)) {
            return false;
        } else {
            return blockState.is(Blocks.SLIME_BLOCK) && blockState2.is(Blocks.HONEY_BLOCK) ? false : isSticky(blockState) || isSticky(blockState2);
        }
    }

    private boolean addBlockLine(BlockPos origin, Direction facing) {
        BlockState blockState = this.level.getBlockState(origin);
        if (blockState.isAir()) {
            return true;
        }

        if (!PistonBaseBlock.isPushable(blockState, this.level, origin, this.pushDirection, false, facing)) {
            return true;
        }

        if (origin.equals(this.pistonPos)) {
            return true;
        }

        if (this.toPush.contains(origin)) {
            return true;
        }

        int i = 1;
        if (i + this.toPush.size() > 12) {
            return false;
        }

        while (isSticky(blockState)) {
            BlockPos blockPos = origin.relative(this.pushDirection.getOpposite(), i);
            BlockState blockState2 = blockState;
            blockState = this.level.getBlockState(blockPos);
            if (blockState.isAir()
                || !canStickToEachOther(blockState2, blockState)
                || !PistonBaseBlock.isPushable(blockState, this.level, blockPos, this.pushDirection, false, this.pushDirection.getOpposite())
                || blockPos.equals(this.pistonPos)) {
                break;
            }

            if (++i + this.toPush.size() > 12) {
                return false;
            }
        }

        int j = 0;

        for (int k = i - 1; k >= 0; k--) {
            this.toPush.add(origin.relative(this.pushDirection.getOpposite(), k));
            j++;
        }

        int l = 1;

        while (true) {
            BlockPos blockPos2 = origin.relative(this.pushDirection, l);
            int m = this.toPush.indexOf(blockPos2);
            if (m > -1) {
                this.reorderListAtCollision(j, m);

                for (int n = 0; n <= m + j; n++) {
                    BlockPos blockPos3 = this.toPush.get(n);
                    if (isSticky(this.level.getBlockState(blockPos3)) && !this.addBranchingBlocks(blockPos3)) {
                        return false;
                    }
                }

                return true;
            }

            blockState = this.level.getBlockState(blockPos2);
            if (blockState.isAir()) {
                return true;
            }

            if (!PistonBaseBlock.isPushable(blockState, this.level, blockPos2, this.pushDirection, true, this.pushDirection)
                || blockPos2.equals(this.pistonPos)) {
                return false;
            }

            if (blockState.getPistonPushReaction() == PushReaction.DESTROY) {
                this.toDestroy.add(blockPos2);
                return true;
            }

            if (this.toPush.size() >= 12) {
                return false;
            }

            this.toPush.add(blockPos2);
            j++;
            l++;
        }
    }

    private void reorderListAtCollision(int offsets, int index) {
        List<BlockPos> list = Lists.newArrayList();
        List<BlockPos> list2 = Lists.newArrayList();
        List<BlockPos> list3 = Lists.newArrayList();
        list.addAll(this.toPush.subList(0, index));
        list2.addAll(this.toPush.subList(this.toPush.size() - offsets, this.toPush.size()));
        list3.addAll(this.toPush.subList(index, this.toPush.size() - offsets));
        this.toPush.clear();
        this.toPush.addAll(list);
        this.toPush.addAll(list2);
        this.toPush.addAll(list3);
    }

    private boolean addBranchingBlocks(BlockPos fromPos) {
        BlockState blockState = this.level.getBlockState(fromPos);

        for (Direction direction : Direction.values()) {
            if (direction.getAxis() != this.pushDirection.getAxis()) {
                BlockPos blockPos = fromPos.relative(direction);
                BlockState blockState2 = this.level.getBlockState(blockPos);
                if (canStickToEachOther(blockState2, blockState) && !this.addBlockLine(blockPos, direction)) {
                    return false;
                }
            }
        }

        return true;
    }

    public Direction getPushDirection() {
        return this.pushDirection;
    }

    /**
     * Returns a List<BlockPos> of all the blocks that are being moved by the piston.
     */
    public List<BlockPos> getToPush() {
        return this.toPush;
    }

    /**
     * Returns an List<BlockPos> of all the blocks that are being destroyed by the piston.
     */
    public List<BlockPos> getToDestroy() {
        return this.toDestroy;
    }
}

