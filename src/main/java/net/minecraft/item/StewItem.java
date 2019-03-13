package net.minecraft.item;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.world.World;

public class StewItem extends Item {
    public StewItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsing(ItemStack itemStack, World world, LivingEntity livingEntity) {
        super.finishUsing(itemStack, world, livingEntity);
        return new ItemStack(Items.BOWL);
    }
}

