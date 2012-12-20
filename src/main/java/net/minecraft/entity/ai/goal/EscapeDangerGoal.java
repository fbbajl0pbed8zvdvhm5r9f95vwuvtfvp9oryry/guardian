package net.minecraft.entity.ai.goal;

import net.minecraft.entity.PathAwareEntity;
import net.minecraft.util.RandomVectorGenerator;
import net.minecraft.util.math.Vec3d;

public class EscapeDangerGoal extends Goal {
    private PathAwareEntity mob;
    private float field_3580;
    private double targetX;
    private double targetY;
    private double targetZ;

    public EscapeDangerGoal(PathAwareEntity var1, float var2) {
        this.mob = var1;
        this.field_3580 = var2;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        if (this.mob.method_2619() == null && !this.mob.isOnFire()) {
            return false;
        }

        Vec3d var1 = RandomVectorGenerator.method_2799(this.mob, 5, 4);
        if (var1 == null) {
            return false;
        }

        this.targetX = var1.x;
        this.targetY = var1.y;
        this.targetZ = var1.z;
        return true;
    }

    @Override
    public void start() {
        this.mob.getNavigation().method_2773(this.targetX, this.targetY, this.targetZ, this.field_3580);
    }

    @Override
    public boolean shouldContinue() {
        return !this.mob.getNavigation().isIdle();
    }
}

