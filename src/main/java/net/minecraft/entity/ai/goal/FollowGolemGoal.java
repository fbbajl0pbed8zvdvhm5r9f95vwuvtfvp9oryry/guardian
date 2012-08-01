package net.minecraft.entity.ai.goal;

import java.util.List;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.VillagerEntity;

public class FollowGolemGoal extends Goal {
    private VillagerEntity villager;
    private IronGolemEntity golem;
    private int field_3606;
    private boolean field_3607 = false;

    public FollowGolemGoal(VillagerEntity var1) {
        this.villager = var1;
        this.setCategoryBits(3);
    }

    @Override
    public boolean canStart() {
        if (this.villager.age() >= 0) {
            return false;
        }

        if (!this.villager.world.isDay()) {
            return false;
        }

        List var1 = this.villager.world.getEntitiesInBox(IronGolemEntity.class, this.villager.boundingBox.expand(6.0, 2.0, 6.0));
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
        this.field_3606 = this.villager.method_2618().nextInt(320);
        this.field_3607 = false;
        this.golem.getNavigation().stop();
    }

    @Override
    public void stop() {
        this.golem = null;
        this.villager.getNavigation().stop();
    }

    @Override
    public void tick() {
        this.villager.getLookControl().lookAt(this.golem, 30.0F, 30.0F);
        if (this.golem.getLookingAtVillagerTicks() == this.field_3606) {
            this.villager.getNavigation().method_2779(this.golem, 0.15F);
            this.field_3607 = true;
        }

        if (this.field_3607 && this.villager.squaredDistanceTo(this.golem) < 4.0) {
            this.golem.setLookingAtVillager(false);
            this.villager.getNavigation().stop();
        }
    }
}

