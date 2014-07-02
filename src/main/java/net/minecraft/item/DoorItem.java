package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.material.Material;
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

        var4 = var4.offset(var5);
        Block var9 = this.material == Material.WOOD ? Blocks.WOODEN_DOOR : Blocks.IRON_DOOR;
        if (!var2.canUseItemOn(var4, var5, var1)) {
            return false;
        }

        if (!var9.canBePlaced(var3, var4)) {
            return false;
        }

        place(var3, var4, Direction.byRotation(var2.yaw), var9);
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
        var0.setBlockWithMetadata(var1, var3, DoorBlock.getMetadataClosedLowerHalf(var2), 2);
        var0.setBlockWithMetadata(var11, var3, 8 | (var10 ? 1 : 0), 2);
        var0.updateNeighbors(var1, var3);
        var0.updateNeighbors(var11, var3);
    }
}

