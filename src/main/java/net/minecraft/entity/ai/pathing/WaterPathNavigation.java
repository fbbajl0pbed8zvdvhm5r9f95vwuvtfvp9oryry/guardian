package net.minecraft.entity.ai.pathing;

import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult__Type;
import net.minecraft.world.World;

public class WaterPathNavigation extends PathNavigation {
    public WaterPathNavigation(MobEntity var1, World var2) {
        super(var1, var2);
    }

    @Override
    protected PathFinder createPathFinder() {
        return new PathFinder(new SwimNodeEvaluator());
    }

    @Override
    protected boolean canUpdatePath() {
        return this.isInLiquid();
    }

    @Override
    protected Vec3d getTempPos() {
        return new Vec3d(this.mob.x, this.mob.y + this.mob.height * 0.5, this.mob.z);
    }

    @Override
    protected void updatePath() {
        Vec3d var1 = this.getTempPos();
        float var2 = this.mob.width * this.mob.width;
        byte var3 = 6;
        if (var1.squaredDistanceTo(this.path.getPos(this.mob, this.path.getCurrentIndex())) < var2) {
            this.path.advance();
        }

        for (int var4 = Math.min(this.path.getCurrentIndex() + var3, this.path.length() - 1); var4 > this.path.getCurrentIndex(); var4--) {
            Vec3d var5 = this.path.getPos(this.mob, var4);
            if (!(var5.squaredDistanceTo(var1) > 36.0) && this.canMoveDirectly(var1, var5, 0, 0, 0)) {
                this.path.setCurrentIndex(var4);
                break;
            }
        }

        this.doStuckCheck(var1);
    }

    @Override
    protected void trimPath() {
        super.trimPath();
    }

    @Override
    protected boolean canMoveDirectly(Vec3d var1, Vec3d var2, int var3, int var4, int var5) {
        HitResult var6 = this.world.rayTrace(var1, new Vec3d(var2.x, var2.y + this.mob.height * 0.5, var2.z), false, true, false);
        return var6 == null || var6.type == HitResult__Type.MISS;
    }
}

