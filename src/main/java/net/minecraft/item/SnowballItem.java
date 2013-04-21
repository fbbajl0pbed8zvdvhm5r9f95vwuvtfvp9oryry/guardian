package net.minecraft.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.world.World;

public class SnowballItem extends Item {
    public SnowballItem(int var1) {
        super(var1);
        this.maxStackSize = 16;
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        if (!var3.abilities.creativeMode) {
            var1.size--;
        }

        var2.playSound((Entity)var3, "random.bow", 0.5F, 0.4F / (random.nextFloat() * 0.4F + 0.8F));
        if (!var2.isMultiplayer) {
            var2.addEntity(new SnowballEntity(var2, var3));
        }

        return var1;
    }
}

