package net.minecraft.entity.ai.goal;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.world.World;

public class AttackGoal extends Goal {
    World world;
    MobEntity entity;
    MobEntity field_3577;
    int cooldown = 0;

    public AttackGoal(MobEntity var1) {
        this.entity = var1;
        this.world = var1.world;
        this.setCategoryBits(3);
    }

    @Override
    public boolean canStart() {
        MobEntity var1 = this.entity.method_2623();
        if (var1 == null) {
            return false;
        }

        this.field_3577 = var1;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        if (!this.field_3577.isAlive()) {
            return false;
        } else {
            return this.entity.squaredDistanceTo(this.field_3577) > 225.0 ? false : !this.entity.getNavigation().isIdle() || this.canStart();
        }
    }

    @Override
    public void stop() {
        this.field_3577 = null;
        this.entity.getNavigation().stop();
    }

    @Override
    public void tick() {
        this.entity.getLookControl().lookAt(this.field_3577, 30.0F, 30.0F);
        double var1 = this.entity.width * 2.0F * (this.entity.width * 2.0F);
        double var3 = this.entity.squaredDistanceTo(this.field_3577.x, this.field_3577.boundingBox.minY, this.field_3577.z);
        float var5 = 0.23F;
        if (var3 > var1 && var3 < 16.0) {
            var5 = 0.4F;
        } else if (var3 < 225.0) {
            var5 = 0.18F;
        }

        this.entity.getNavigation().method_2779(this.field_3577, var5);
        this.cooldown = Math.max(this.cooldown - 1, 0);
        if (!(var3 > var1)) {
            if (this.cooldown <= 0) {
                this.cooldown = 20;
                this.entity.method_2671(this.field_3577);
            }
        }
    }
}

