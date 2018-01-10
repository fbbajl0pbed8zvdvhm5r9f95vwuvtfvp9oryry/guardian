package net.minecraft.item;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.world.World;

public class StewItem extends FoodItem {
    public StewItem(int i, Item.Properties properties) {
        super(i, 0.6F, false, properties);
    }

    @Override
    public ItemStack finishUsing(ItemStack itemStack, World world, LivingEntity livingEntity) {
        super.finishUsing(itemStack, world, livingEntity);
        return new ItemStack(Items.BOWL);
    }
}

