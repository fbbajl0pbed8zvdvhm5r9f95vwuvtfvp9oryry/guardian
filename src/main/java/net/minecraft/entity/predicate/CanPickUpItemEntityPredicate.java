package net.minecraft.entity.predicate;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public class CanPickUpItemEntityPredicate implements EntityPredicate {
    private final ItemStack stack;

    public CanPickUpItemEntityPredicate(ItemStack var1) {
        this.stack = var1;
    }

    @Override
    public boolean test(Entity var1) {
        if (!var1.isAlive()) {
            return false;
        }

        if (!(var1 instanceof MobEntity)) {
            return false;
        }

        MobEntity var2 = (MobEntity)var1;
        return var2.method_4484(MobEntity.method_4471(this.stack)) != null ? false : var2.canPickUpLoot() || var2 instanceof PlayerEntity;
    }
}

