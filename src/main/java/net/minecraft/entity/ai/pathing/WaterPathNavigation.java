package net.minecraft.entity.ai.pathing;

import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.RayTraceFluidContext;
import net.minecraft.world.World;

public class WaterPathNavigation extends PathNavigation {
    public WaterPathNavigation(MobEntity mobEntity, World world) {
        super(mobEntity, world);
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
        Vec3d vec3d = this.getTempPos();
        float f = this.mob.width * this.mob.width;
        int i = 6;
        if (vec3d.squaredDistanceTo(this.path.getPos(this.mob, this.path.getCurrentIndex())) < f) {
            this.path.advance();
        }

        for (int j = Math.min(this.path.getCurrentIndex() + 6, this.path.length() - 1); j > this.path.getCurrentIndex(); j--) {
            Vec3d vec3d2 = this.path.getPos(this.mob, j);
            if (!(vec3d2.squaredDistanceTo(vec3d) > 36.0) && this.canMoveDirectly(vec3d, vec3d2, 0, 0, 0)) {
                this.path.setCurrentIndex(j);
                break;
            }
        }

        this.doStuckCheck(vec3d);
    }

    @Override
    protected boolean canMoveDirectly(Vec3d vec3d, Vec3d vec3d2, int i, int j, int k) {
        HitResult hitResult = this.world
            .rayTrace(vec3d, new Vec3d(vec3d2.x, vec3d2.y + this.mob.height * 0.5, vec3d2.z), RayTraceFluidContext.NEVER, true, false);
        return hitResult == null || hitResult.type == HitResult.Type.MISS;
    }

    @Override
    public boolean isStableDestination(BlockPos blockPos) {
        return !this.world.getBlockState(blockPos).isSolidRender(this.world, blockPos);
    }
}

