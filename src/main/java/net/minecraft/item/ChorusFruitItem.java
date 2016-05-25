package net.minecraft.item;

import javax.annotation.Nullable;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class ChorusFruitItem extends FoodItem {
    public ChorusFruitItem(int i, float f) {
        super(i, f, false);
    }

    @Nullable
    @Override
    public ItemStack finishUsing(ItemStack itemStack, World world, LivingEntity livingEntity) {
        ItemStack itemStack2 = super.finishUsing(itemStack, world, livingEntity);
        if (!world.isClient) {
            double d = livingEntity.x;
            double e = livingEntity.y;
            double f = livingEntity.z;

            for (int i = 0; i < 16; i++) {
                double g = livingEntity.x + (livingEntity.getRandom().nextDouble() - 0.5) * 16.0;
                double h = MathHelper.clamp(livingEntity.y + (livingEntity.getRandom().nextInt(16) - 8), 0.0, world.getDimensionHeight() - 1);
                double j = livingEntity.z + (livingEntity.getRandom().nextDouble() - 0.5) * 16.0;
                if (livingEntity.isRiding()) {
                    livingEntity.stopRiding();
                }

                if (livingEntity.tryTeleport(g, h, j)) {
                    world.playSound(null, d, e, f, SoundEvents.ITEM_CHORUS_FRUIT_TELEPORT, SoundCategory.PLAYERS, 1.0F, 1.0F);
                    livingEntity.playSound(SoundEvents.ITEM_CHORUS_FRUIT_TELEPORT, 1.0F, 1.0F);
                    break;
                }
            }

            if (livingEntity instanceof PlayerEntity) {
                ((PlayerEntity)livingEntity).getItemCooldownManager().set(this, 20);
            }
        }

        return itemStack2;
    }
}

