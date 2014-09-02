package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class WoodenDoorItem extends Item {
    private Block doorBlock;

    public WoodenDoorItem(Block var1) {
        this.doorBlock = var1;
        this.setItemGroup(ItemGroup.REDSTONE);
    }

    @Override
    public boolean use(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (var5 != Direction.UP) {
            return false;
        }

        BlockState var9 = var3.getBlockState(var4);
        Block var10 = var9.getBlock();
        if (!var10.isReplaceable(var3, var4)) {
            var4 = var4.offset(var5);
        }

        if (!var2.canModify(var4, var5, var1)) {
            return false;
        }

        if (!this.doorBlock.canBePlacedAtPos(var3, var4)) {
            return false;
        }

        place(var3, var4, Direction.fromRotation(var2.yaw), this.doorBlock);
        var1.count--;
        return true;
    }

    public static void place(World var0, BlockPos var1, Direction var2, Block var3) {
        BlockPos var4 = var1.offset(var2.rotateYClockwise());
        BlockPos var5 = var1.offset(var2.rotateYCounterclockwise());
        int var6 = (var0.getBlockState(var5).getBlock().isFullCube() ? 1 : 0) + (var0.getBlockState(var5.up()).getBlock().isFullCube() ? 1 : 0);
        int var7 = (var0.getBlockState(var4).getBlock().isFullCube() ? 1 : 0) + (var0.getBlockState(var4.up()).getBlock().isFullCube() ? 1 : 0);
        boolean var8 = var0.getBlockState(var5).getBlock() == var3 || var0.getBlockState(var5.up()).getBlock() == var3;
        boolean var9 = var0.getBlockState(var4).getBlock() == var3 || var0.getBlockState(var4.up()).getBlock() == var3;
        boolean var10 = false;
        if (var8 && !var9 || var7 > var6) {
            var10 = true;
        }

        BlockPos var11 = var1.up();
        BlockState var12 = var3.getDefaultState().with(DoorBlock.FACING, var2).with(DoorBlock.HINGE, var10 ? DoorHinge.RIGHT : DoorHinge.LEFT);
        var0.setBlockState(var1, var12.with(DoorBlock.HALF, DoubleBlockHalf.LOWER), 2);
        var0.setBlockState(var11, var12.with(DoorBlock.HALF, DoubleBlockHalf.UPPER), 2);
        var0.updateNeighborsAlways(var1, var3);
        var0.updateNeighborsAlways(var11, var3);
    }
}

