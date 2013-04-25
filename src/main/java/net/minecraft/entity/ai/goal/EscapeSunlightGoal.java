package net.minecraft.entity.ai.goal;

import java.util.Random;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EscapeSunlightGoal extends Goal {
    private PathFinderMobEntity entity;
    private double targetX;
    private double targetY;
    private double targetZ;
    private double speed;
    private World world;

    public EscapeSunlightGoal(PathFinderMobEntity var1, double var2) {
        this.entity = var1;
        this.speed = var2;
        this.world = var1.world;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        if (!this.world.isSunny()) {
            return false;
        }

        if (!this.entity.isOnFire()) {
            return false;
        }

        if (!this.world.hasSkyAccess(MathHelper.floor(this.entity.x), (int)this.entity.shape.minY, MathHelper.floor(this.entity.z))) {
            return false;
        }

        Vec3d var1 = this.getShadedLocationPos();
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
        return !this.entity.getNavigation().isDone();
    }

    @Override
    public void start() {
        this.entity.getNavigation().moveTo(this.targetX, this.targetY, this.targetZ, this.speed);
    }

    private Vec3d getShadedLocationPos() {
        Random var1 = this.entity.getRandom();

        for (int var2 = 0; var2 < 10; var2++) {
            int var3 = MathHelper.floor(this.entity.x + var1.nextInt(20) - 10.0);
            int var4 = MathHelper.floor(this.entity.shape.minY + var1.nextInt(6) - 3.0);
            int var5 = MathHelper.floor(this.entity.z + var1.nextInt(20) - 10.0);
            if (!this.world.hasSkyAccess(var3, var4, var5) && this.entity.getPathfindingFavor(var3, var4, var5) < 0.0F) {
                return this.world.getVec3dPool().create(var3, var4, var5);
            }
        }

        return null;
    }
}

