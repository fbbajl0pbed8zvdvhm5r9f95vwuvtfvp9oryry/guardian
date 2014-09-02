package net.minecraft.entity.ai.pathing;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class SwimNavigation extends EntityNavigation {
    public SwimNavigation(MobEntity var1, World var2) {
        super(var1, var2);
    }

    @Override
    protected PathNodeNavigator createNavigator() {
        return new PathNodeNavigator(new WaterPathNodeMaker());
    }

    @Override
    protected boolean isAtValidPosition() {
        return this.isInLiquid();
    }

    @Override
    protected Vec3d getPos() {
        return new Vec3d(this.mob.x, this.mob.y + this.mob.height * 0.5, this.mob.z);
    }

    @Override
    protected void continueFollowingPath() {
        Vec3d var1 = this.getPos();
        float var2 = this.mob.width * this.mob.width;
        byte var3 = 6;
        if (var1.squaredDistanceTo(this.currentPath.getNodePosition(this.mob, this.currentPath.getCurrentNode())) < var2) {
            this.currentPath.next();
        }

        for (int var4 = Math.min(this.currentPath.getCurrentNode() + var3, this.currentPath.getNodeCount() - 1);
            var4 > this.currentPath.getCurrentNode();
            var4--
        ) {
            Vec3d var5 = this.currentPath.getNodePosition(this.mob, var4);
            if (!(var5.squaredDistanceTo(var1) > 36.0) && this.canPathDirectlyThrough(var1, var5, 0, 0, 0)) {
                this.currentPath.setCurrentNode(var4);
                break;
            }
        }

        this.checkTimeouts(var1);
    }

    @Override
    protected void adjustPath() {
        super.adjustPath();
    }

    @Override
    protected boolean canPathDirectlyThrough(Vec3d var1, Vec3d var2, int var3, int var4, int var5) {
        BlockHitResult var6 = this.world.rayTrace(var1, new Vec3d(var2.x, var2.y + this.mob.height * 0.5, var2.z), false, true, false);
        return var6 == null || var6.hitResult == HitResultType.MISS;
    }
}

