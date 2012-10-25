package net.minecraft.entity.ai.goal;

import net.minecraft.entity.PathAwareEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.RandomVectorGenerator;
import net.minecraft.util.math.Vec3d;

public class GoToEntityTargetGoal extends Goal {
    private PathAwareEntity mob;
    private MobEntity field_3556;
    private double x;
    private double y;
    private double z;
    private float field_3560;
    private float maxDistance;

    public GoToEntityTargetGoal(PathAwareEntity var1, float var2, float var3) {
        this.mob = var1;
        this.field_3560 = var2;
        this.maxDistance = var3;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        this.field_3556 = this.mob.method_2623();
        if (this.field_3556 == null) {
            return false;
        }

        if (this.field_3556.squaredDistanceTo(this.mob) > this.maxDistance * this.maxDistance) {
            return false;
        }

        Vec3d var1 = RandomVectorGenerator.method_2800(
            this.mob, 16, 7, this.mob.world.getVectorPool().getOrCreate(this.field_3556.x, this.field_3556.y, this.field_3556.z)
        );
        if (var1 == null) {
            return false;
        }

        this.x = var1.x;
        this.y = var1.y;
        this.z = var1.z;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        return !this.mob.getNavigation().isIdle()
            && this.field_3556.isAlive()
            && this.field_3556.squaredDistanceTo(this.mob) < this.maxDistance * this.maxDistance;
    }

    @Override
    public void stop() {
        this.field_3556 = null;
    }

    @Override
    public void start() {
        this.mob.getNavigation().method_2773(this.x, this.y, this.z, this.field_3560);
    }
}

