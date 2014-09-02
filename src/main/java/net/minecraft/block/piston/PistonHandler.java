package net.minecraft.block.piston;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.PistonBlock;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class PistonHandler {
    private final World world;
    private final BlockPos posFrom;
    private final BlockPos posTo;
    private final Direction direction;
    private final List movedBlocks = Lists.newArrayList();
    private final List brokenBlocks = Lists.newArrayList();

    public PistonHandler(World var1, BlockPos var2, Direction var3, boolean var4) {
        this.world = var1;
        this.posFrom = var2;
        if (var4) {
            this.direction = var3;
            this.posTo = var2.offset(var3);
        } else {
            this.direction = var3.getOpposite();
            this.posTo = var2.offset(var3, 2);
        }
    }

    public boolean calculatePush() {
        this.movedBlocks.clear();
        this.brokenBlocks.clear();
        Block var1 = this.world.getBlockState(this.posTo).getBlock();
        if (!PistonBlock.isMovable(var1, this.world, this.posTo, this.direction, false)) {
            if (var1.getPistonInteractionType() != 1) {
                return false;
            }

            this.brokenBlocks.add(this.posTo);
            return true;
        } else {
            if (!this.tryMove(this.posTo)) {
                return false;
            }

            for (int var2 = 0; var2 < this.movedBlocks.size(); var2++) {
                BlockPos var3 = (BlockPos)this.movedBlocks.get(var2);
                if (this.world.getBlockState(var3).getBlock() == Blocks.SLIME_BLOCK && !this.canMoveAdjacentBlock(var3)) {
                    return false;
                }
            }

            return true;
        }
    }

    private boolean tryMove(BlockPos var1) {
        Block var2 = this.world.getBlockState(var1).getBlock();
        if (var2.getMaterial() == Material.AIR) {
            return true;
        }

        if (!PistonBlock.isMovable(var2, this.world, var1, this.direction, false)) {
            return true;
        }

        if (var1.equals(this.posFrom)) {
            return true;
        }

        if (this.movedBlocks.contains(var1)) {
            return true;
        }

        int var3 = 1;
        if (var3 + this.movedBlocks.size() > 12) {
            return false;
        }

        while (var2 == Blocks.SLIME_BLOCK) {
            BlockPos var4 = var1.offset(this.direction.getOpposite(), var3);
            var2 = this.world.getBlockState(var4).getBlock();
            if (var2.getMaterial() == Material.AIR || !PistonBlock.isMovable(var2, this.world, var4, this.direction, false) || var4.equals(this.posFrom)) {
                break;
            }

            if (++var3 + this.movedBlocks.size() > 12) {
                return false;
            }
        }

        int var11 = 0;

        for (int var5 = var3 - 1; var5 >= 0; var5--) {
            this.movedBlocks.add(var1.offset(this.direction.getOpposite(), var5));
            var11++;
        }

        int var12 = 1;

        while (true) {
            BlockPos var6 = var1.offset(this.direction, var12);
            int var7 = this.movedBlocks.indexOf(var6);
            if (var7 > -1) {
                this.setMovedBlocks(var11, var7);

                for (int var8 = 0; var8 <= var7 + var11; var8++) {
                    BlockPos var9 = (BlockPos)this.movedBlocks.get(var8);
                    if (this.world.getBlockState(var9).getBlock() == Blocks.SLIME_BLOCK && !this.canMoveAdjacentBlock(var9)) {
                        return false;
                    }
                }

                return true;
            }

            var2 = this.world.getBlockState(var6).getBlock();
            if (var2.getMaterial() == Material.AIR) {
                return true;
            }

            if (!PistonBlock.isMovable(var2, this.world, var6, this.direction, true) || var6.equals(this.posFrom)) {
                return false;
            }

            if (var2.getPistonInteractionType() == 1) {
                this.brokenBlocks.add(var6);
                return true;
            }

            if (this.movedBlocks.size() >= 12) {
                return false;
            }

            this.movedBlocks.add(var6);
            var11++;
            var12++;
        }
    }

    private void setMovedBlocks(int var1, int var2) {
        ArrayList var3 = Lists.newArrayList();
        ArrayList var4 = Lists.newArrayList();
        ArrayList var5 = Lists.newArrayList();
        var3.addAll(this.movedBlocks.subList(0, var2));
        var4.addAll(this.movedBlocks.subList(this.movedBlocks.size() - var1, this.movedBlocks.size()));
        var5.addAll(this.movedBlocks.subList(var2, this.movedBlocks.size() - var1));
        this.movedBlocks.clear();
        this.movedBlocks.addAll(var3);
        this.movedBlocks.addAll(var4);
        this.movedBlocks.addAll(var5);
    }

    private boolean canMoveAdjacentBlock(BlockPos var1) {
        for (Direction var5 : Direction.values()) {
            if (var5.method_10538() != this.direction.method_10538() && !this.tryMove(var1.offset(var5))) {
                return false;
            }
        }

        return true;
    }

    public List getMovedBlocks() {
        return this.movedBlocks;
    }

    public List getBrokenBlocks() {
        return this.brokenBlocks;
    }
}

