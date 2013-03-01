package net.minecraft.entity;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public class EntityFilter__CanPickUpItemsFilter implements EntityFilter {
    private final ItemStack item;

    public EntityFilter__CanPickUpItemsFilter(ItemStack var1) {
        this.item = var1;
    }

    @Override
    public boolean apply(Entity var1) {
        if (!var1.isAlive()) {
            return false;
        }

        if (!(var1 instanceof MobEntity)) {
            return false;
        }

        MobEntity var2 = (MobEntity)var1;
        return var2.getEquipment(MobEntity.getEquipmentSlot(this.item)) != null ? false : var2.canPickUpLoot() || var2 instanceof PlayerEntity;
    }
}

