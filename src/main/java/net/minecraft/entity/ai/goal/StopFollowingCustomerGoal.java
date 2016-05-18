package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.menu.InventoryMenu;

public class StopFollowingCustomerGoal extends Goal {
    private final VillagerEntity villager;

    public StopFollowingCustomerGoal(VillagerEntity villagerEntity) {
        this.villager = villagerEntity;
        this.setControls(5);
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
                return this.villager.squaredDistanceTo(playerEntity) > 16.0 ? false : playerEntity.menu instanceof InventoryMenu;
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

