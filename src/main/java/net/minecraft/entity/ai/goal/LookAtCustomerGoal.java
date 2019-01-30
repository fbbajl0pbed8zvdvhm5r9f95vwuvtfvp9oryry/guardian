package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.unmapped.C_35862624;

public class LookAtCustomerGoal extends LookAtEntityGoal {
    private final C_35862624 villager;

    public LookAtCustomerGoal(C_35862624 c_35862624) {
        super(c_35862624, PlayerEntity.class, 8.0F);
        this.villager = c_35862624;
    }

    @Override
    public boolean canStart() {
        if (this.villager.m_19893999()) {
            this.targetEntity = this.villager.getCustomer();
            return true;
        } else {
            return false;
        }
    }
}

