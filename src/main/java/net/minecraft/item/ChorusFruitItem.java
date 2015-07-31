package net.minecraft.item;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class ChorusFruitItem extends FoodItem {
    public ChorusFruitItem(int i, float f) {
        super(i, f, false);
    }

    @Override
    public ItemStack finishUsing(ItemStack itemStack, World world, LivingEntity livingEntity) {
        ItemStack itemStack2 = super.finishUsing(itemStack, world, livingEntity);

        for (int i = 0; i < 16; i++) {
            double d = livingEntity.x + (livingEntity.getRandom().nextDouble() - 0.5) * 64.0;
            double e = MathHelper.clamp(livingEntity.y + (livingEntity.getRandom().nextInt(64) - 32), 0.0, world.getDimensionHeight());
            double f = livingEntity.z + (livingEntity.getRandom().nextDouble() - 0.5) * 64.0;
            if (EndermanEntity.teleportTo(livingEntity, d, e, f)) {
                break;
            }
        }

        return itemStack2;
    }
}

