package net.minecraft.entity.ai.goal;

import java.util.Random;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EscapeSunlightGoal extends Goal {
    private PathAwareEntity mob;
    private double targetX;
    private double targetY;
    private double targetZ;
    private double speed;
    private World world;

    public EscapeSunlightGoal(PathAwareEntity var1, double var2) {
        this.mob = var1;
        this.speed = var2;
        this.world = var1.world;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        if (!this.world.isDay()) {
            return false;
        }

        if (!this.mob.isOnFire()) {
            return false;
        }

        if (!this.world.hasDirectSunlight(new BlockPos(this.mob.x, this.mob.getBoundingBox().minY, this.mob.z))) {
            return false;
        }

        Vec3d var1 = this.locateShadedPos();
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
        this.mob.getNavigation().startMovingTo(this.targetX, this.targetY, this.targetZ, this.speed);
    }

    private Vec3d locateShadedPos() {
        Random var1 = this.mob.getRandom();
        BlockPos var2 = new BlockPos(this.mob.x, this.mob.getBoundingBox().minY, this.mob.z);

        for (int var3 = 0; var3 < 10; var3++) {
            BlockPos var4 = var2.add(var1.nextInt(20) - 10, var1.nextInt(6) - 3, var1.nextInt(20) - 10);
            if (!this.world.hasDirectSunlight(var4) && this.mob.getPathfindingFavor(var4) < 0.0F) {
                return new Vec3d(var4.getX(), var4.getY(), var4.getZ());
            }
        }

        return null;
    }
}

