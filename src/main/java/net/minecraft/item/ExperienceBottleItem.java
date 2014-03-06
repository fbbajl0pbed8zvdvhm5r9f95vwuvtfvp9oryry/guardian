package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.stat.Stats;
import net.minecraft.world.World;

public class ExperienceBottleItem extends Item {
    public ExperienceBottleItem() {
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack var1) {
        return true;
    }

    @Override
    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        if (!var3.abilities.creativeMode) {
            var1.size--;
        }

        var2.playSound((Entity)var3, "random.bow", 0.5F, 0.4F / (random.nextFloat() * 0.4F + 0.8F));
        if (!var2.isClient) {
            var2.addEntity(new ExperienceBottleEntity(var2, var3));
        }

        var3.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
        return var1;
    }
}

