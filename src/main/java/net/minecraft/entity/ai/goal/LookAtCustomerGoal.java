package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.unmapped.C_3178861;

public class LookAtCustomerGoal extends LookAtEntityGoal {
    private final C_3178861 villager;

    public LookAtCustomerGoal(C_3178861 c_3178861) {
        super(c_3178861, PlayerEntity.class, 8.0F);
        this.villager = c_3178861;
    }

    @Override
    public boolean canStart() {
        if (this.villager.m_5865958()) {
            this.targetEntity = this.villager.getCustomer();
            return true;
        } else {
            return false;
        }
    }
}

