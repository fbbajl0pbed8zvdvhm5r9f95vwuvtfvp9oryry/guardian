package net.minecraft.item;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.PigEntity;
import net.minecraft.entity.living.player.PlayerEntity;

public class SaddleItem extends Item {
    public SaddleItem() {
        this.maxStackSize = 1;
        this.setCreativeModeTab(CreativeModeTab.TRANSPORTATION);
    }

    @Override
    public boolean interact(ItemStack var1, PlayerEntity var2, LivingEntity var3) {
        if (var3 instanceof PigEntity) {
            PigEntity var4 = (PigEntity)var3;
            if (!var4.isSaddled() && !var4.isBaby()) {
                var4.setSaddled(true);
                var4.world.playSound(var4, "mob.horse.leather", 0.5F, 1.0F);
                var1.size--;
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean attack(ItemStack var1, LivingEntity var2, LivingEntity var3) {
        this.interact(var1, null, var2);
        return true;
    }
}

