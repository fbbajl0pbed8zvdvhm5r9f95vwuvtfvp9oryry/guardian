package net.minecraft.entity.predicate;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public class CanPickUpItemEntityPredicate implements Predicate {
    private final ItemStack stack;

    public CanPickUpItemEntityPredicate(ItemStack var1) {
        this.stack = var1;
    }

    public boolean apply(Entity var1) {
        if (!var1.isAlive()) {
            return false;
        } else if (!(var1 instanceof LivingEntity)) {
            return false;
        } else {
            LivingEntity var2 = (LivingEntity)var1;
            if (var2.getMainSlot(MobEntity.getEquipableSlot(this.stack)) != null) {
                return false;
            } else if (var2 instanceof MobEntity) {
                return ((MobEntity)var2).canPickUpLoot();
            } else {
                return var2 instanceof ArmorStandEntity ? true : var2 instanceof PlayerEntity;
            }
        }
    }
}

