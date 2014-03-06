package net.minecraft.item;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.world.World;

public class MilkBucketItem extends Item {
    public MilkBucketItem() {
        this.setMaxStackSize(1);
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public ItemStack finishUsing(ItemStack var1, World var2, PlayerEntity var3) {
        if (!var3.abilities.creativeMode) {
            var1.size--;
        }

        if (!var2.isClient) {
            var3.clearStatusEffects();
        }

        var3.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
        return var1.size <= 0 ? new ItemStack(Items.BUCKET) : var1;
    }

    @Override
    public int getUseDuration(ItemStack var1) {
        return 32;
    }

    @Override
    public UseAction getUseAction(ItemStack var1) {
        return UseAction.DRINK;
    }

    @Override
    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        var3.setItemInUse(var1, this.getUseDuration(var1));
        return var1;
    }
}

