package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class RedstoneItem extends Item {
    public RedstoneItem() {
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        boolean var9 = var3.getBlockState(var4).getBlock().canBeReplaced(var3, var4);
        BlockPos var10 = var9 ? var4 : var4.offset(var5);
        if (!var2.canUseItemOn(var10, var5, var1)) {
            return false;
        } else {
            Block var11 = var3.getBlockState(var10).getBlock();
            if (!var3.canPlace(var11, var10, false, var5, null, var1)) {
                return false;
            } else if (Blocks.REDSTONE_WIRE.canBePlaced(var3, var10)) {
                var1.size--;
                var3.setBlockState(var10, Blocks.REDSTONE_WIRE.defaultState());
                return true;
            } else {
                return false;
            }
        }
    }
}

