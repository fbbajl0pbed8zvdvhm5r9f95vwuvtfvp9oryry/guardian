package net.minecraft.entity.ai.pathing;

import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.water.DolphinEntity;
import net.minecraft.unmapped.C_17247191;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class WaterPathNavigation extends PathNavigation {
    private boolean f_81692980;

    public WaterPathNavigation(MobEntity mobEntity, World world) {
        super(mobEntity, world);
    }

    @Override
    protected PathFinder createPathFinder() {
        this.f_81692980 = this.mob instanceof DolphinEntity;
        this.nodeEvaluator = new SwimNodeEvaluator(this.f_81692980);
        return new PathFinder(this.nodeEvaluator);
    }

    @Override
    protected boolean canUpdatePath() {
        return this.f_81692980 || this.isInLiquid();
    }

    @Override
    protected Vec3d getTempPos() {
        return new Vec3d(this.mob.x, this.mob.y + this.mob.m_94915055() * 0.5, this.mob.z);
    }

    @Override
    public void tick() {
        this.ticks++;
        if (this.delayedRecomputation) {
            this.recomputePath();
        }

        if (!this.isDone()) {
            if (this.canUpdatePath()) {
                this.updatePath();
            } else if (this.path != null && this.path.getCurrentIndex() < this.path.length()) {
                Vec3d vec3d = this.path.getPos(this.mob, this.path.getCurrentIndex());
                if (MathHelper.floor(this.mob.x) == MathHelper.floor(vec3d.x)
                    && MathHelper.floor(this.mob.y) == MathHelper.floor(vec3d.y)
                    && MathHelper.floor(this.mob.z) == MathHelper.floor(vec3d.z)) {
                    this.path.setCurrentIndex(this.path.getCurrentIndex() + 1);
                }
            }

            this.sendPathFindingPacket();
            if (!this.isDone()) {
                Vec3d vec3d2 = this.path.getCurrentPos(this.mob);
                this.mob.getMovementControl().update(vec3d2.x, vec3d2.y, vec3d2.z, this.speed);
            }
        }
    }

    @Override
    protected void updatePath() {
        if (this.path != null) {
            Vec3d vec3d = this.getTempPos();
            float f = this.mob.m_64705399() > 0.75F ? this.mob.m_64705399() / 2.0F : 0.75F - this.mob.m_64705399() / 2.0F;
            if (MathHelper.abs((float)this.mob.velocityX) > 0.2 || MathHelper.abs((float)this.mob.velocityZ) > 0.2) {
                f *= MathHelper.sqrt(
                        this.mob.velocityX * this.mob.velocityX + this.mob.velocityY * this.mob.velocityY + this.mob.velocityZ * this.mob.velocityZ
                    )
                    * 6.0F;
            }

            int i = 6;
            Vec3d vec3d2 = this.path.getCurrentPos();
            if (MathHelper.abs((float)(this.mob.x - (vec3d2.x + 0.5))) < f
                && MathHelper.abs((float)(this.mob.z - (vec3d2.z + 0.5))) < f
                && Math.abs(this.mob.y - vec3d2.y) < f * 2.0F) {
                this.path.advance();
            }

            for (int j = Math.min(this.path.getCurrentIndex() + 6, this.path.length() - 1); j > this.path.getCurrentIndex(); j--) {
                vec3d2 = this.path.getPos(this.mob, j);
                if (!(vec3d2.squaredDistanceTo(vec3d) > 36.0) && this.canMoveDirectly(vec3d, vec3d2, 0, 0, 0)) {
                    this.path.setCurrentIndex(j);
                    break;
                }
            }

            this.doStuckCheck(vec3d);
        }
    }

    @Override
    protected void doStuckCheck(Vec3d vec3d) {
        if (this.ticks - this.lastStuckCheckTime > 100) {
            if (vec3d.squaredDistanceTo(this.lastStuckCheckPos) < 2.25) {
                this.stop();
            }

            this.lastStuckCheckTime = this.ticks;
            this.lastStuckCheckPos = vec3d;
        }

        if (this.path != null && !this.path.isDone()) {
            Vec3d vec3d2 = this.path.getCurrentPos();
            if (vec3d2.equals(this.timeoutCacheNode)) {
                this.timeoutTimer = this.timeoutTimer + (Utils.getTimeMillis() - this.lastTimeoutCheck);
            } else {
                this.timeoutCacheNode = vec3d2;
                double d = vec3d.distanceTo(this.timeoutCacheNode);
                this.timeoutLimit = this.mob.getSpeed() > 0.0F ? d / this.mob.getSpeed() * 100.0 : 0.0;
            }

            if (this.timeoutLimit > 0.0 && this.timeoutTimer > this.timeoutLimit * 2.0) {
                this.timeoutCacheNode = Vec3d.ZERO;
                this.timeoutTimer = 0L;
                this.timeoutLimit = 0.0;
                this.stop();
            }

            this.lastTimeoutCheck = Utils.getTimeMillis();
        }
    }

    @Override
    protected boolean canMoveDirectly(Vec3d vec3d, Vec3d vec3d2, int i, int j, int k) {
        Vec3d vec3d3 = new Vec3d(vec3d2.x, vec3d2.y + this.mob.m_94915055() * 0.5, vec3d2.z);
        return this.world.m_67280428(new C_17247191(vec3d, vec3d3, C_17247191.C_72602206.COLLIDER, C_17247191.C_33598565.NONE, this.mob)).getType()
            == HitResult.Type.MISS;
    }

    @Override
    public boolean isStableDestination(BlockPos blockPos) {
        return !this.world.getBlockState(blockPos).isSolidRender(this.world, blockPos);
    }

    @Override
    public void setCanFloat(boolean bl) {
    }
}

