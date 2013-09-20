package net.minecraft.item;

import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;

public class FireChargeItem extends Item {
    public FireChargeItem() {
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var3.isMultiplayer) {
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

        if (!var2.canUseItemOn(var4, var5, var6, var7, var1)) {
            return false;
        }

        if (var3.getBlock(var4, var5, var6).getMaterial() == Material.AIR) {
            var3.playSound(var4 + 0.5, var5 + 0.5, var6 + 0.5, "fire.ignite", 1.0F, random.nextFloat() * 0.4F + 0.8F, SoundCategory.BLOCKS);
            var3.setBlock(var4, var5, var6, Blocks.FIRE);
        }

        if (!var2.abilities.creativeMode) {
            var1.size--;
        }

        return true;
    }
}

