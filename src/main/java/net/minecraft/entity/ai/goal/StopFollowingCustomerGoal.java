package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.unmapped.C_35862624;

public class StopFollowingCustomerGoal extends Goal {
    private final C_35862624 villager;

    public StopFollowingCustomerGoal(C_35862624 c_35862624) {
        this.villager = c_35862624;
        this.setControls(EnumSet.of(Goal.C_33472295.JUMP, Goal.C_33472295.MOVE));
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

