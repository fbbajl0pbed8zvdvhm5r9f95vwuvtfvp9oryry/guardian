package net.minecraft.entity.ai.goal;

import java.util.List;
import net.minecraft.entity.mob.IronGolemEntity;
import net.minecraft.entity.mob.passive.VillagerEntity;

public class FollowGolemGoal extends Goal {
    private VillagerEntity villager;
    private IronGolemEntity golem;
    private int golemLookingTicks;
    private boolean isFollowingGolem = false;

    public FollowGolemGoal(VillagerEntity var1) {
        this.villager = var1;
        this.setControls(3);
    }

    @Override
    public boolean canStart() {
        if (this.villager.getBreedingAge() >= 0) {
            return false;
        }

        if (!this.villager.world.isSunny()) {
            return false;
        }

        List var1 = this.villager.world.getEntitiesOfType(IronGolemEntity.class, this.villager.shape.grown(6.0, 2.0, 6.0));
        if (var1.isEmpty()) {
            return false;
        }

        for (IronGolemEntity var3 : var1) {
            if (var3.getLookingAtVillagerTicks() > 0) {
                this.golem = var3;
                break;
            }
        }

        return this.golem != null;
    }

    @Override
    public boolean shouldContinue() {
        return this.golem.getLookingAtVillagerTicks() > 0;
    }

    @Override
    public void start() {
        this.golemLookingTicks = this.villager.getRandom().nextInt(320);
        this.isFollowingGolem = false;
        this.golem.getPathNavigation().stop();
    }

    @Override
    public void stop() {
        this.golem = null;
        this.villager.getPathNavigation().stop();
    }

    @Override
    public void tick() {
        this.villager.getLookControl().setLookatValues(this.golem, 30.0F, 30.0F);
        if (this.golem.getLookingAtVillagerTicks() == this.golemLookingTicks) {
            this.villager.getPathNavigation().moveTo(this.golem, 0.15F);
            this.isFollowingGolem = true;
        }

        if (this.isFollowingGolem && this.villager.squaredDistanceTo(this.golem) < 4.0) {
            this.golem.setLookingAtVillager(false);
            this.villager.getPathNavigation().stop();
        }
    }
}

