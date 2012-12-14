package net.minecraft.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.thrown.EnderPearlEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class EnderPearlItem extends Item {
    public EnderPearlItem(int var1) {
        super(var1);
        this.maxCount = 16;
        this.setItemGroup(ItemGroup.MISC);
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        if (var3.abilities.creativeMode) {
            return var1;
        }

        if (var3.vehicle != null) {
            return var1;
        }

        var1.count--;
        var2.playSound((Entity)var3, "random.bow", 0.5F, 0.4F / (RANDOM.nextFloat() * 0.4F + 0.8F));
        if (!var2.isClient) {
            var2.spawnEntity(new EnderPearlEntity(var2, var3));
        }

        return var1;
    }
}

