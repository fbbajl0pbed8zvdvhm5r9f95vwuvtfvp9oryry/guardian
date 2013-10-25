package net.minecraft.item;

import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class FireChargeItem extends Item {
    public FireChargeItem() {
        this.setItemGroup(ItemGroup.MISC);
    }

    @Override
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var3.isClient) {
            return true;
        }

        if (var7 == 0) {
            var5--;
        }

        if (var7 == 1) {
            var5++;
        }

        if (var7 == 2) {
            var6--;
        }

        if (var7 == 3) {
            var6++;
        }

        if (var7 == 4) {
            var4--;
        }

        if (var7 == 5) {
            var4++;
        }

        if (!var2.method_4570(var4, var5, var6, var7, var1)) {
            return false;
        }

        if (var3.getBlock(var4, var5, var6).getMaterial() == Material.AIR) {
            var3.playSound(var4 + 0.5, var5 + 0.5, var6 + 0.5, "fire.ignite", 1.0F, RANDOM.nextFloat() * 0.4F + 0.8F);
            var3.method_4719(var4, var5, var6, Blocks.FIRE);
        }

        if (!var2.abilities.creativeMode) {
            var1.count--;
        }

        return true;
    }
}

