package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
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

        var4 = var4.up();
        Block var9;
        if (this.material == Material.WOOD) {
            var9 = Blocks.WOODEN_DOOR;
        } else {
            var9 = Blocks.IRON_DOOR;
        }

        if (!var2.canUseItemOn(var4, var5, var1) || !var2.canUseItemOn(var4.up(), var5, var1)) {
            return false;
        }

        if (!var9.canBePlaced(var3, var4)) {
            return false;
        }

        int var10 = MathHelper.floor((var2.yaw + 180.0F) * 4.0F / 360.0F - 0.5) & 3;
        place(var3, var4, var10, var9);
        var1.size--;
        return true;
    }

    public static void place(World var0, BlockPos var1, int var2, Block var3) {
        byte var4 = 0;
        byte var5 = 0;
        if (var2 == 0) {
            var5 = 1;
        }

        if (var2 == 1) {
            var4 = -1;
        }

        if (var2 == 2) {
            var5 = -1;
        }

        if (var2 == 3) {
            var4 = 1;
        }

        BlockPos var6 = var1.add(-var4, 0, -var5);
        BlockPos var7 = var1.add(var4, 0, var5);
        int var8 = (var0.getBlock(var6).isSolid() ? 1 : 0) + (var0.getBlock(var6.up()).isSolid() ? 1 : 0);
        int var9 = (var0.getBlock(var7).isSolid() ? 1 : 0) + (var0.getBlock(var7.up()).isSolid() ? 1 : 0);
        boolean var10 = var0.getBlock(var6) == var3 || var0.getBlock(var6.up()) == var3;
        boolean var11 = var0.getBlock(var7) == var3 || var0.getBlock(var7.up()) == var3;
        boolean var12 = false;
        if (var10 && !var11) {
            var12 = true;
        } else if (var9 > var8) {
            var12 = true;
        }

        var0.setBlockWithMetadata(var1, var3, var2, 2);
        var0.setBlockWithMetadata(var1.up(), var3, 8 | (var12 ? 1 : 0), 2);
        var0.updateNeighbors(var1, var3);
        var0.updateNeighbors(var1.up(), var3);
    }
}

