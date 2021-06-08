package net.minecraft.world.entity.ai.navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.FlyNodeEvaluator;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.phys.Vec3;

public class FlyingPathNavigation extends PathNavigation {
    public FlyingPathNavigation(Mob mob, Level level) {
        super(mob, level);
    }

    @Override
    protected PathFinder createPathFinder(int i) {
        this.nodeEvaluator = new FlyNodeEvaluator();
        this.nodeEvaluator.setCanPassDoors(true);
        return new PathFinder(this.nodeEvaluator, i);
    }

    /**
     * If on ground or swimming and can swim
     */
    @Override
    protected boolean canUpdatePath() {
        return this.canFloat() && this.isInLiquid() || !this.mob.isPassenger();
    }

    @Override
    protected Vec3 getTempMobPos() {
        return this.mob.position();
    }

    /**
     * Returns a path to the given entity or null
     */
    @Override
    public Path createPath(Entity entity, int i) {
        return this.createPath(entity.blockPosition(), i);
    }

    @Override
    public void tick() {
        this.tick++;
        if (this.hasDelayedRecomputation) {
            this.recomputePath();
        }

        if (!this.isDone()) {
            if (this.canUpdatePath()) {
                this.followThePath();
            } else if (this.path != null && !this.path.isDone()) {
                Vec3 vec3 = this.path.getNextEntityPos(this.mob);
                if (this.mob.getBlockX() == Mth.floor(vec3.x) && this.mob.getBlockY() == Mth.floor(vec3.y) && this.mob.getBlockZ() == Mth.floor(vec3.z)) {
                    this.path.advance();
                }
            }

            DebugPackets.sendPathFindingPacket(this.level, this.mob, this.path, this.maxDistanceToWaypoint);
            if (!this.isDone()) {
                Vec3 vec32 = this.path.getNextEntityPos(this.mob);
                this.mob.getMoveControl().setWantedPosition(vec32.x, vec32.y, vec32.z, this.speedModifier);
            }
        }
    }

    /**
     * Checks if the specified entity can safely walk to the specified location.
     */
    @Override
    protected boolean canMoveDirectly(Vec3 posVec31, Vec3 posVec32, int sizeX, int sizeY, int sizeZ) {
        int i = Mth.floor(posVec31.x);
        int j = Mth.floor(posVec31.y);
        int k = Mth.floor(posVec31.z);
        double d = posVec32.x - posVec31.x;
        double e = posVec32.y - posVec31.y;
        double f = posVec32.z - posVec31.z;
        double g = d * d + e * e + f * f;
        if (g < 1.0E-8) {
            return false;
        }

        double h = 1.0 / Math.sqrt(g);
        d *= h;
        e *= h;
        f *= h;
        double l = 1.0 / Math.abs(d);
        double m = 1.0 / Math.abs(e);
        double n = 1.0 / Math.abs(f);
        double o = i - posVec31.x;
        double p = j - posVec31.y;
        double q = k - posVec31.z;
        if (d >= 0.0) {
            o++;
        }

        if (e >= 0.0) {
            p++;
        }

        if (f >= 0.0) {
            q++;
        }

        o /= d;
        p /= e;
        q /= f;
        int r = d < 0.0 ? -1 : 1;
        int s = e < 0.0 ? -1 : 1;
        int t = f < 0.0 ? -1 : 1;
        int u = Mth.floor(posVec32.x);
        int v = Mth.floor(posVec32.y);
        int w = Mth.floor(posVec32.z);
        int x = u - i;
        int y = v - j;
        int z = w - k;

        while (x * r > 0 || y * s > 0 || z * t > 0) {
            if (o < q && o <= p) {
                o += l;
                i += r;
                x = u - i;
            } else if (p < o && p <= q) {
                p += m;
                j += s;
                y = v - j;
            } else {
                q += n;
                k += t;
                z = w - k;
            }
        }

        return true;
    }

    public void setCanOpenDoors(boolean canOpenDoors) {
        this.nodeEvaluator.setCanOpenDoors(canOpenDoors);
    }

    public boolean canPassDoors() {
        return this.nodeEvaluator.canPassDoors();
    }

    public void setCanPassDoors(boolean canEnterDoors) {
        this.nodeEvaluator.setCanPassDoors(canEnterDoors);
    }

    public boolean canOpenDoors() {
        return this.nodeEvaluator.canPassDoors();
    }

    @Override
    public boolean isStableDestination(BlockPos pos) {
        return this.level.getBlockState(pos).entityCanStandOn(this.level, pos, this.mob);
    }
}

