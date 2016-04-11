package net.minecraft.item;

import javax.annotation.Nullable;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.world.World;

public class StewItem extends FoodItem {
    public StewItem(int i) {
        super(i, false);
        this.setMaxStackSize(1);
    }

    @Nullable
    @Override
    public ItemStack finishUsing(ItemStack itemStack, World world, LivingEntity livingEntity) {
        super.finishUsing(itemStack, world, livingEntity);
        return new ItemStack(Items.BOWL);
    }
}

