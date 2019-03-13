package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.unmapped.C_3178861;

public class StopFollowingCustomerGoal extends Goal {
    private final C_3178861 villager;

    public StopFollowingCustomerGoal(C_3178861 c_3178861) {
        this.villager = c_3178861;
        this.setControls(EnumSet.of(Goal.C_6614172.f_8551593, Goal.C_6614172.f_0740888));
    }

    @Override
    public boolean canStart() {
        if (!this.villager.isAlive()) {
            return false;
        } else if (this.villager.isInWater()) {
            return false;
        } else if (!this.villager.onGround) {
            return false;
        } else if (this.villager.damaged) {
            return false;
        } else {
            PlayerEntity playerEntity = this.villager.getCustomer();
            if (playerEntity == null) {
                return false;
            } else {
                return this.villager.squaredDistanceTo(playerEntity) > 16.0 ? false : playerEntity.menu != null;
            }
        }
    }

    @Override
    public void start() {
        this.villager.getNavigation().stop();
    }

    @Override
    public void stop() {
        this.villager.setCustomer(null);
    }
}

