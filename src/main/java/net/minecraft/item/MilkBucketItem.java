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
    public ItemStack finishUsing(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        if (!playerEntity.abilities.creativeMode) {
            itemStack.size--;
        }

        if (!world.isClient) {
            playerEntity.clearStatusEffects();
        }

        playerEntity.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
        return itemStack.size <= 0 ? new ItemStack(Items.BUCKET) : itemStack;
    }

    @Override
    public int getUseDuration(ItemStack itemStack) {
        return 32;
    }

    @Override
    public UseAction getUseAction(ItemStack itemStack) {
        return UseAction.DRINK;
    }

    @Override
    public ItemStack startUsing(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        playerEntity.setItemInUse(itemStack, this.getUseDuration(itemStack));
        return itemStack;
    }
}

