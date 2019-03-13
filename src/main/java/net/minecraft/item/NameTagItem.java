package net.minecraft.item;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.InteractionHand;

public class NameTagItem extends Item {
    public NameTagItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public boolean interact(ItemStack itemStack, PlayerEntity playerEntity, LivingEntity livingEntity, InteractionHand interactionHand) {
        if (itemStack.hasCustomHoverName() && !(livingEntity instanceof PlayerEntity)) {
            if (livingEntity.isAlive()) {
                livingEntity.setCustomName(itemStack.getHoverName());
                if (livingEntity instanceof MobEntity) {
                    ((MobEntity)livingEntity).setPersistent();
                }

                itemStack.decrease(1);
            }

            return true;
        } else {
            return false;
        }
    }
}

