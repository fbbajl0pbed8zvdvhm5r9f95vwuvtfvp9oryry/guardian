package net.minecraft.entity.ai.pathing;

import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class AirPathNavigation extends PathNavigation {
    public AirPathNavigation(MobEntity mobEntity, World world) {
        super(mobEntity, world);
    }

    @Override
    protected PathFinder createPathFinder() {
        this.nodeEvaluator = new FlyNodeEvaluator();
        this.nodeEvaluator.setCanPassThroughDoors(true);
        return new PathFinder(this.nodeEvaluator);
    }

    @Override
    protected boolean canUpdatePath() {
        return this.canSwim() && this.isInLiquid() || !this.mob.isRiding();
    }

    @Override
    protected Vec3d getTempPos() {
        return new Vec3d(this.mob.x, this.mob.y, this.mob.z);
    }

    @Override
    public Path findPath(BlockPos blockPos) {
        return super.findPath(blockPos);
    }

    @Override
    public Path findPath(Entity entity) {
        return this.findPath(new BlockPos(entity));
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
    protected boolean canMoveDirectly(Vec3d vec3d, Vec3d vec3d2, int i, int j, int k) {
        int l = MathHelper.floor(vec3d.x);
        int m = MathHelper.floor(vec3d.y);
        int n = MathHelper.floor(vec3d.z);
        double d = vec3d2.x - vec3d.x;
        double e = vec3d2.y - vec3d.y;
        double f = vec3d2.z - vec3d.z;
        double g = d * d + e * e + f * f;
        if (g < 1.0E-8) {
            return false;
        }

        double h = 1.0 / Math.sqrt(g);
        d *= h;
        e *= h;
        f *= h;
        double o = 1.0 / Math.abs(d);
        double p = 1.0 / Math.abs(e);
        double q = 1.0 / Math.abs(f);
        double r = l - vec3d.x;
        double s = m - vec3d.y;
        double t = n - vec3d.z;
        if (d >= 0.0) {
            r++;
        }

        if (e >= 0.0) {
            s++;
        }

        if (f >= 0.0) {
            t++;
        }

        r /= d;
        s /= e;
        t /= f;
        int u = d < 0.0 ? -1 : 1;
        int v = e < 0.0 ? -1 : 1;
        int w = f < 0.0 ? -1 : 1;
        int x = MathHelper.floor(vec3d2.x);
        int y = MathHelper.floor(vec3d2.y);
        int z = MathHelper.floor(vec3d2.z);
        int ab = x - l;
        int bb = y - m;
        int cb = z - n;

        while (ab * u > 0 || bb * v > 0 || cb * w > 0) {
            if (r < t && r <= s) {
                r += o;
                l += u;
                ab = x - l;
            } else if (s < r && s <= t) {
                s += p;
                m += v;
                bb = y - m;
            } else {
                t += q;
                n += w;
                cb = z - n;
            }
        }

        return true;
    }

    public void setCanOpenDoors(boolean bl) {
        this.nodeEvaluator.setCanOpenDoors(bl);
    }

    public void setCanPassThroughDoors(boolean bl) {
        this.nodeEvaluator.setCanPassThroughDoors(bl);
    }

    public void setCanSwim(boolean bl) {
        this.nodeEvaluator.setCanFloat(bl);
    }

    public boolean canSwim() {
        return this.nodeEvaluator.canFloat();
    }

    @Override
    public boolean isStableDestination(BlockPos blockPos) {
        return this.world.getBlockState(blockPos).isFullBlock();
    }
}

