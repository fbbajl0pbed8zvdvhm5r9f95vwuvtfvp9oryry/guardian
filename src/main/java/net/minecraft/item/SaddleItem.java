package net.minecraft.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;

public class SaddleItem extends Item {
    public SaddleItem() {
        this.maxCount = 1;
        this.setItemGroup(ItemGroup.TRANSPORTATION);
    }

    @Override
    public boolean canUseOnEntity(ItemStack var1, PlayerEntity var2, LivingEntity var3) {
        if (var3 instanceof PigEntity) {
            PigEntity var4 = (PigEntity)var3;
            if (!var4.isSaddled() && !var4.isBaby()) {
                var4.setSaddled(true);
                var4.world.playSound(var4, "mob.horse.leather", 0.5F, 1.0F);
                var1.count--;
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean onEntityHit(ItemStack var1, LivingEntity var2, LivingEntity var3) {
        this.canUseOnEntity(var1, null, var2);
        return true;
    }
}

