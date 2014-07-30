package net.minecraft.item;

import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class FireChargeItem extends Item {
    public FireChargeItem() {
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (var3.isClient) {
            return true;
        }

        var4 = var4.offset(var5);
        if (!var2.canUseItemOn(var4, var5, var1)) {
            return false;
        }

        if (var3.getBlockState(var4).getBlock().getMaterial() == Material.AIR) {
            var3.playSound(
                var4.getX() + 0.5, var4.getY() + 0.5, var4.getZ() + 0.5, "item.fireCharge.use", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F
            );
            var3.setBlockState(var4, Blocks.FIRE.defaultState());
        }

        if (!var2.abilities.creativeMode) {
            var1.size--;
        }

        return true;
    }
}

