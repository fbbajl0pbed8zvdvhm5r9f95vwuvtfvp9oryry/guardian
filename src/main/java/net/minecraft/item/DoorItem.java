package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.DoorBlock__Half;
import net.minecraft.block.DoorBlock__Hinge;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class DoorItem extends Item {
    private Material material;

    public DoorItem(Material var1) {
        this.material = var1;
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (var5 != Direction.UP) {
            return false;
        }

        BlockState var9 = var3.getBlockState(var4);
        Block var10 = var9.getBlock();
        if (!var10.canBeReplaced(var3, var4)) {
            var4 = var4.offset(var5);
        }

        Block var11 = this.material == Material.WOOD ? Blocks.WOODEN_DOOR : Blocks.IRON_DOOR;
        if (!var2.canUseItemOn(var4, var5, var1)) {
            return false;
        }

        if (!var11.canBePlaced(var3, var4)) {
            return false;
        }

        place(var3, var4, Direction.byRotation(var2.yaw), var11);
        var1.size--;
        return true;
    }

    public static void place(World var0, BlockPos var1, Direction var2, Block var3) {
        BlockPos var4 = var1.offset(var2.clockwiseY());
        BlockPos var5 = var1.offset(var2.counterClockwiseY());
        int var6 = (var0.getBlockState(var5).getBlock().isSolid() ? 1 : 0) + (var0.getBlockState(var5.up()).getBlock().isSolid() ? 1 : 0);
        int var7 = (var0.getBlockState(var4).getBlock().isSolid() ? 1 : 0) + (var0.getBlockState(var4.up()).getBlock().isSolid() ? 1 : 0);
        boolean var8 = var0.getBlockState(var5).getBlock() == var3 || var0.getBlockState(var5.up()).getBlock() == var3;
        boolean var9 = var0.getBlockState(var4).getBlock() == var3 || var0.getBlockState(var4.up()).getBlock() == var3;
        boolean var10 = false;
        if (var8 && !var9 || var7 > var6) {
            var10 = true;
        }

        BlockPos var11 = var1.up();
        BlockState var12 = var3.defaultState().set(DoorBlock.FACING, var2).set(DoorBlock.HINGE, var10 ? DoorBlock__Hinge.RIGHT : DoorBlock__Hinge.LEFT);
        var0.setBlockState(var1, var12.set(DoorBlock.HALF, DoorBlock__Half.LOWER), 2);
        var0.setBlockState(var11, var12.set(DoorBlock.HALF, DoorBlock__Half.UPPER), 2);
        var0.updateNeighbors(var1, var3);
        var0.updateNeighbors(var11, var3);
    }
}

