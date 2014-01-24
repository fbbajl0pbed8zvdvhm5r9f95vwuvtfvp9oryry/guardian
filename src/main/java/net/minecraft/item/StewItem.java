package net.minecraft.item;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;

public class StewItem extends FoodItem {
    public StewItem(int var1) {
        super(var1, false);
        this.setMaxStackSize(1);
    }

    @Override
    public ItemStack finishUsing(ItemStack var1, World var2, PlayerEntity var3) {
        super.finishUsing(var1, var2, var3);
        return new ItemStack(Items.BOWL);
    }
}

