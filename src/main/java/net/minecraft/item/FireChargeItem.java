package net.minecraft.item;

import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class FireChargeItem extends Item {
    public FireChargeItem() {
        this.setItemGroup(ItemGroup.MISC);
    }

    @Override
    public boolean use(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (var3.isClient) {
            return true;
        }

        var4 = var4.offset(var5);
        if (!var2.canModify(var4, var5, var1)) {
            return false;
        }

        if (var3.getBlockState(var4).getBlock().getMaterial() == Material.AIR) {
            var3.playSound(
                var4.getX() + 0.5, var4.getY() + 0.5, var4.getZ() + 0.5, "item.fireCharge.use", 1.0F, (RANDOM.nextFloat() - RANDOM.nextFloat()) * 0.2F + 1.0F
            );
            var3.setBlockState(var4, Blocks.FIRE.getDefaultState());
        }

        if (!var2.abilities.creativeMode) {
            var1.count--;
        }

        return true;
    }
}

