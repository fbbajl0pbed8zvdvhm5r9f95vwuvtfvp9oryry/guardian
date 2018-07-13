package net.minecraft.block.piston;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.PistonBaseBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class PistonMoveStructureResolver {
    private final World world;
    private final BlockPos pistonPos;
    private final boolean extend;
    private final BlockPos startPos;
    private final Direction moveDir;
    private final List<BlockPos> toMove = Lists.newArrayList();
    private final List<BlockPos> toBreak = Lists.newArrayList();
    private final Direction pistonDir;

    public PistonMoveStructureResolver(World world, BlockPos blockPos, Direction direction, boolean bl) {
        this.world = world;
        this.pistonPos = blockPos;
        this.pistonDir = direction;
        this.extend = bl;
        if (bl) {
            this.moveDir = direction;
            this.startPos = blockPos.offset(direction);
        } else {
            this.moveDir = direction.getOpposite();
            this.startPos = blockPos.offset(direction, 2);
        }
    }

    public boolean resolve() {
        this.toMove.clear();
        this.toBreak.clear();
        BlockState blockState = this.world.getBlockState(this.startPos);
        if (!PistonBaseBlock.canMoveBlock(blockState, this.world, this.startPos, this.moveDir, false, this.pistonDir)) {
            if (this.extend && blockState.getPistonMoveBehavior() == PistonMoveBehavior.DESTROY) {
                this.toBreak.add(this.startPos);
                return true;
            } else {
                return false;
            }
        } else {
            if (!this.addColumn(this.startPos, this.moveDir)) {
                return false;
            }

            for (int i = 0; i < this.toMove.size(); i++) {
                BlockPos blockPos = this.toMove.get(i);
                if (this.world.getBlockState(blockPos).getBlock() == Blocks.SLIME && !this.addNeighborColumns(blockPos)) {
                    return false;
                }
            }

            return true;
        }
    }

    private boolean addColumn(BlockPos blockPos, Direction direction) {
        BlockState blockState = this.world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (blockState.isAir()) {
            return true;
        }

        if (!PistonBaseBlock.canMoveBlock(blockState, this.world, blockPos, this.moveDir, false, direction)) {
            return true;
        }

        if (blockPos.equals(this.pistonPos)) {
            return true;
        }

        if (this.toMove.contains(blockPos)) {
            return true;
        }

        int i = 1;
        if (i + this.toMove.size() > 12) {
            return false;
        }

        while (block == Blocks.SLIME) {
            BlockPos blockPos2 = blockPos.offset(this.moveDir.getOpposite(), i);
            blockState = this.world.getBlockState(blockPos2);
            block = blockState.getBlock();
            if (blockState.isAir()
                || !PistonBaseBlock.canMoveBlock(blockState, this.world, blockPos2, this.moveDir, false, this.moveDir.getOpposite())
                || blockPos2.equals(this.pistonPos)) {
                break;
            }

            if (++i + this.toMove.size() > 12) {
                return false;
            }
        }

        int j = 0;

        for (int k = i - 1; k >= 0; k--) {
            this.toMove.add(blockPos.offset(this.moveDir.getOpposite(), k));
            j++;
        }

        int l = 1;

        while (true) {
            BlockPos blockPos3 = blockPos.offset(this.moveDir, l);
            int m = this.toMove.indexOf(blockPos3);
            if (m > -1) {
                this.insertColumn(j, m);

                for (int n = 0; n <= m + j; n++) {
                    BlockPos blockPos4 = this.toMove.get(n);
                    if (this.world.getBlockState(blockPos4).getBlock() == Blocks.SLIME && !this.addNeighborColumns(blockPos4)) {
                        return false;
                    }
                }

                return true;
            }

            blockState = this.world.getBlockState(blockPos3);
            if (blockState.isAir()) {
                return true;
            }

            if (!PistonBaseBlock.canMoveBlock(blockState, this.world, blockPos3, this.moveDir, true, this.moveDir) || blockPos3.equals(this.pistonPos)) {
                return false;
            }

            if (blockState.getPistonMoveBehavior() == PistonMoveBehavior.DESTROY) {
                this.toBreak.add(blockPos3);
                return true;
            }

            if (this.toMove.size() >= 12) {
                return false;
            }

            this.toMove.add(blockPos3);
            j++;
            l++;
        }
    }

    private void insertColumn(int i, int j) {
        List<BlockPos> list = Lists.newArrayList();
        List<BlockPos> list2 = Lists.newArrayList();
        List<BlockPos> list3 = Lists.newArrayList();
        list.addAll(this.toMove.subList(0, j));
        list2.addAll(this.toMove.subList(this.toMove.size() - i, this.toMove.size()));
        list3.addAll(this.toMove.subList(j, this.toMove.size() - i));
        this.toMove.clear();
        this.toMove.addAll(list);
        this.toMove.addAll(list2);
        this.toMove.addAll(list3);
    }

    private boolean addNeighborColumns(BlockPos blockPos) {
        for (Direction direction : Direction.values()) {
            if (direction.getAxis() != this.moveDir.getAxis() && !this.addColumn(blockPos.offset(direction), direction)) {
                return false;
            }
        }

        return true;
    }

    public List<BlockPos> getToMove() {
        return this.toMove;
    }

    public List<BlockPos> getToBreak() {
        return this.toBreak;
    }
}

