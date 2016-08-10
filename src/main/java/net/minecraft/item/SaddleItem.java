package net.minecraft.item;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.PigEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.InteractionHand;

public class SaddleItem extends Item {
    public SaddleItem() {
        this.maxStackSize = 1;
        this.setCreativeModeTab(CreativeModeTab.TRANSPORTATION);
    }

    @Override
    public boolean interact(ItemStack itemStack, PlayerEntity playerEntity, LivingEntity livingEntity, InteractionHand interactionHand) {
        if (livingEntity instanceof PigEntity) {
            PigEntity pigEntity = (PigEntity)livingEntity;
            if (!pigEntity.isSaddled() && !pigEntity.isBaby()) {
                pigEntity.setSaddled(true);
                pigEntity.world
                    .playSound(playerEntity, pigEntity.x, pigEntity.y, pigEntity.z, SoundEvents.ENTITY_PIG_SADDLE, SoundCategory.ANIMALS, 0.5F, 1.0F);
                itemStack.decrease(1);
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean attack(ItemStack itemStack, LivingEntity livingEntity, LivingEntity livingEntity2) {
        this.interact(itemStack, null, livingEntity, InteractionHand.MAIN_HAND);
        return true;
    }
}

