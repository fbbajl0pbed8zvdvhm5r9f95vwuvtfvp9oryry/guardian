package net.minecraft.entity.ai.goal;

import net.minecraft.entity.PathAwareEntity;
import net.minecraft.util.RandomVectorGenerator;
import net.minecraft.util.math.Vec3d;

public class WanderAroundGoal extends Goal {
    private PathAwareEntity mob;
    private double targetX;
    private double targetY;
    private double targetZ;
    private float field_3596;

    public WanderAroundGoal(PathAwareEntity var1, float var2) {
        this.mob = var1;
        this.field_3596 = var2;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        if (this.mob.method_2621() >= 100) {
            return false;
        }

        if (this.mob.method_2618().nextInt(120) != 0) {
            return false;
        }

        Vec3d var1 = RandomVectorGenerator.method_2799(this.mob, 10, 7);
        if (var1 == null) {
            return false;
        }

        this.targetX = var1.x;
        this.targetY = var1.y;
        this.targetZ = var1.z;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        return !this.mob.getNavigation().isIdle();
    }

    @Override
    public void start() {
        this.mob.getNavigation().method_2773(this.targetX, this.targetY, this.targetZ, this.field_3596);
    }
}

