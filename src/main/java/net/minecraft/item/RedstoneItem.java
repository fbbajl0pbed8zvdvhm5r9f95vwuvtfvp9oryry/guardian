package net.minecraft.item;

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
        if (var3.getBlockState(var4).getBlock() != Blocks.SNOW_LAYER) {
            var4 = var4.offset(var5);
            if (!var3.isAir(var4)) {
                return false;
            }
        }

        if (!var2.canUseItemOn(var4, var5, var1)) {
            return false;
        } else if (Blocks.REDSTONE_WIRE.canBePlaced(var3, var4)) {
            var1.size--;
            var3.setBlockState(var4, Blocks.REDSTONE_WIRE.defaultState());
            return true;
        } else {
            return false;
        }
    }
}

