package net.minecraft.item;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.InteractionHand;

public class NameTagItem extends Item {
    public NameTagItem() {
        this.setCreativeModeTab(CreativeModeTab.TOOLS);
    }

    @Override
    public boolean interact(ItemStack itemStack, PlayerEntity playerEntity, LivingEntity livingEntity, InteractionHand interactionHand) {
        if (!itemStack.hasCustomHoverName()) {
            return false;
        } else if (livingEntity instanceof MobEntity) {
            MobEntity mobEntity = (MobEntity)livingEntity;
            mobEntity.setCustomName(itemStack.getHoverName());
            mobEntity.setPersistent();
            itemStack.decrease(1);
            return true;
        } else {
            return super.interact(itemStack, playerEntity, livingEntity, interactionHand);
        }
    }
}

