package net.minecraft.entity.ai.goal;

import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;

public class LookAtCustomerGoal extends LookAtEntityGoal {
    private final VillagerEntity villager;

    public LookAtCustomerGoal(VillagerEntity var1) {
        super(var1, PlayerEntity.class, 8.0F);
        this.villager = var1;
    }

    @Override
    public boolean canStart() {
        if (this.villager.hasCustomer()) {
            this.target = this.villager.getCurrentCustomer();
            return true;
        } else {
            return false;
        }
    }
}

