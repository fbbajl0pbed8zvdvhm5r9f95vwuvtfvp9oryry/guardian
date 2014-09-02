package net.minecraft.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

public class MilkBucketItem extends Item {
    public MilkBucketItem() {
        this.setMaxCount(1);
        this.setItemGroup(ItemGroup.MISC);
    }

    @Override
    public ItemStack onFinishUse(ItemStack var1, World var2, PlayerEntity var3) {
        if (!var3.abilities.creativeMode) {
            var1.count--;
        }

        if (!var2.isClient) {
            var3.clearStatusEffects();
        }

        var3.incrementStat(Stats.USED[Item.getRawId(this)]);
        return var1.count <= 0 ? new ItemStack(Items.BUCKET) : var1;
    }

    @Override
    public int getMaxUseTime(ItemStack var1) {
        return 32;
    }

    @Override
    public UseAction getUseAction(ItemStack var1) {
        return UseAction.DRINK;
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        var3.setUseItem(var1, this.getMaxUseTime(var1));
        return var1;
    }
}

