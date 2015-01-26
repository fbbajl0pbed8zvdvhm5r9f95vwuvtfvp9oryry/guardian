package net.minecraft.item;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;

public class StewItem extends FoodItem {
    public StewItem(int i) {
        super(i, false);
        this.setMaxStackSize(1);
    }

    @Override
    public ItemStack finishUsing(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        super.finishUsing(itemStack, world, playerEntity);
        return new ItemStack(Items.BOWL);
    }
}

