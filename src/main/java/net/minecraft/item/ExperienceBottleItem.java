package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.thrown.ExperienceBottleEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class ExperienceBottleItem extends Item {
    public ExperienceBottleItem(int var1) {
        super(var1);
        this.setItemGroup(ItemGroup.MISC);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack var1) {
        return true;
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        if (!var3.abilities.creativeMode) {
            var1.count--;
        }

        var2.playSound((Entity)var3, "random.bow", 0.5F, 0.4F / (RANDOM.nextFloat() * 0.4F + 0.8F));
        if (!var2.isClient) {
            var2.spawnEntity(new ExperienceBottleEntity(var2, var3));
        }

        return var1;
    }
}

