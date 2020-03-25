package net.minecraft.item;

import net.minecraft.class_4981;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;

public class SaddleItem extends Item {
    public SaddleItem(Item.Settings settings) {
        super(settings);
    }

    @Override
    public boolean useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity entity, Hand hand) {
        if (entity instanceof class_4981) {
            class_4981 lvt5 = (class_4981)entity;
            if (entity.isAlive() && !lvt5.isSaddled() && !entity.isBaby()) {
                lvt5.setSaddled(true);
                entity.world.playSound(user, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.ENTITY_PIG_SADDLE, SoundCategory.NEUTRAL, 0.5F, 1.0F);
                stack.decrement(1);
                return true;
            }
        }

        return false;
    }
}

