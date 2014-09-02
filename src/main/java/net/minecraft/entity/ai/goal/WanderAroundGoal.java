package net.minecraft.entity.ai.goal;

import net.minecraft.entity.PathAwareEntity;
import net.minecraft.util.RandomVectorGenerator;
import net.minecraft.util.math.Vec3d;

public class WanderAroundGoal extends Goal {
    private PathAwareEntity mob;
    private double targetX;
    private double targetY;
    private double targetZ;
    private double speed;
    private int chance;
    private boolean ignoringChance;

    public WanderAroundGoal(PathAwareEntity var1, double var2) {
        this(var1, var2, 120);
    }

    public WanderAroundGoal(PathAwareEntity var1, double var2, int var4) {
        this.mob = var1;
        this.speed = var2;
        this.chance = var4;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        if (!this.ignoringChance) {
            if (this.mob.method_6117() >= 100) {
                return false;
            }

            if (this.mob.getRandom().nextInt(this.chance) != 0) {
                return false;
            }
        }

        Vec3d var1 = RandomVectorGenerator.method_2799(this.mob, 10, 7);
        if (var1 == null) {
            return false;
        }

        this.targetX = var1.x;
        this.targetY = var1.y;
        this.targetZ = var1.z;
        this.ignoringChance = false;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        return !this.mob.getNavigation().isIdle();
    }

    @Override
    public void start() {
        this.mob.getNavigation().startMovingTo(this.targetX, this.targetY, this.targetZ, this.speed);
    }

    public void ignoreChanceOnce() {
        this.ignoringChance = true;
    }

    public void setChance(int var1) {
        this.chance = var1;
    }
}

