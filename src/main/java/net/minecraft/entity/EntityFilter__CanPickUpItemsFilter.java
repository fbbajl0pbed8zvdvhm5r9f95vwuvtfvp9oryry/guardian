package net.minecraft.entity;

import com.google.common.base.Predicate;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public class EntityFilter__CanPickUpItemsFilter implements Predicate {
    private final ItemStack item;

    public EntityFilter__CanPickUpItemsFilter(ItemStack var1) {
        this.item = var1;
    }

    public boolean apply(Entity var1) {
        if (!var1.isAlive()) {
            return false;
        } else if (!(var1 instanceof LivingEntity)) {
            return false;
        } else {
            LivingEntity var2 = (LivingEntity)var1;
            if (var2.getEquipment(MobEntity.getEquipmentSlot(this.item)) != null) {
                return false;
            } else if (var2 instanceof MobEntity) {
                return ((MobEntity)var2).canPickupLoot();
            } else {
                return var2 instanceof ArmorStandEntity ? true : var2 instanceof PlayerEntity;
            }
        }
    }
}

