package net.minecraft.entity.ai.goal;

import net.minecraft.entity.PathAwareEntity;
import net.minecraft.util.RandomVectorGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class GoToWalkTargetGoal extends Goal {
    private PathAwareEntity mob;
    private double x;
    private double y;
    private double z;
    private float field_3554;

    public GoToWalkTargetGoal(PathAwareEntity var1, float var2) {
        this.mob = var1;
        this.field_3554 = var2;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        if (this.mob.method_2589()) {
            return false;
        }

        BlockPos var1 = this.mob.method_2590();
        Vec3d var2 = RandomVectorGenerator.method_2800(this.mob, 16, 7, this.mob.world.getVectorPool().getOrCreate(var1.x, var1.y, var1.z));
        if (var2 == null) {
            return false;
        }

        this.x = var2.x;
        this.y = var2.y;
        this.z = var2.z;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        return !this.mob.getNavigation().isIdle();
    }

    @Override
    public void start() {
        this.mob.getNavigation().method_2773(this.x, this.y, this.z, this.field_3554);
    }
}

