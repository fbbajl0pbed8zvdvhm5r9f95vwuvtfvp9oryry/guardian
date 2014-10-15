package net.minecraft.entity.ai.pathing;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldRegion;

public abstract class PathNavigation {
    protected MobEntity mob;
    protected World world;
    protected Path path;
    protected double speed;
    private final EntityAttributeInstance followRange;
    private int ticks;
    private int lastStuckCheckTime;
    private Vec3d lastStuckCheckPos = new Vec3d(0.0, 0.0, 0.0);
    private float offset = 1.0F;
    private final PathFinder pathFinder;

    public PathNavigation(MobEntity var1, World var2) {
        this.mob = var1;
        this.world = var2;
        this.followRange = var1.getAttribute(EntityAttributes.FOLLOW_RANGE);
        this.pathFinder = this.createPathFinder();
    }

    protected abstract PathFinder createPathFinder();

    public void setSpeed(double var1) {
        this.speed = var1;
    }

    public float getFollowRange() {
        return (float)this.followRange.get();
    }

    public final Path findPath(double var1, double var3, double var5) {
        return this.findPath(new BlockPos(MathHelper.floor(var1), (int)var3, MathHelper.floor(var5)));
    }

    public Path findPath(BlockPos var1) {
        if (!this.canUpdatePath()) {
            return null;
        }

        float var2 = this.getFollowRange();
        this.world.profiler.push("pathfind");
        BlockPos var3 = new BlockPos(this.mob);
        int var4 = (int)(var2 + 8.0F);
        WorldRegion var5 = new WorldRegion(this.world, var3.add(-var4, -var4, -var4), var3.add(var4, var4, var4), 0);
        Path var6 = this.pathFinder.findPath(var5, this.mob, var1, var2);
        this.world.profiler.pop();
        return var6;
    }

    public boolean moveTo(double var1, double var3, double var5, double var7) {
        Path var9 = this.findPath(MathHelper.floor(var1), (int)var3, MathHelper.floor(var5));
        return this.moveAlong(var9, var7);
    }

    public void setOffset(float var1) {
        this.offset = var1;
    }

    public Path findPath(Entity var1) {
        if (!this.canUpdatePath()) {
            return null;
        }

        float var2 = this.getFollowRange();
        this.world.profiler.push("pathfind");
        BlockPos var3 = new BlockPos(this.mob).up();
        int var4 = (int)(var2 + 16.0F);
        WorldRegion var5 = new WorldRegion(this.world, var3.add(-var4, -var4, -var4), var3.add(var4, var4, var4), 0);
        Path var6 = this.pathFinder.findPath(var5, this.mob, var1, var2);
        this.world.profiler.pop();
        return var6;
    }

    public boolean moveTo(Entity var1, double var2) {
        Path var4 = this.findPath(var1);
        return var4 != null ? this.moveAlong(var4, var2) : false;
    }

    public boolean moveAlong(Path var1, double var2) {
        if (var1 == null) {
            this.path = null;
            return false;
        }

        if (!var1.equals(this.path)) {
            this.path = var1;
        }

        this.trimPath();
        if (this.path.length() == 0) {
            return false;
        }

        this.speed = var2;
        Vec3d var4 = this.getTempPos();
        this.lastStuckCheckTime = this.ticks;
        this.lastStuckCheckPos = var4;
        return true;
    }

    public Path getPath() {
        return this.path;
    }

    public void tick() {
        this.ticks++;
        if (!this.isDone()) {
            if (this.canUpdatePath()) {
                this.updatePath();
            } else if (this.path != null && this.path.getCurrentIndex() < this.path.length()) {
                Vec3d var1 = this.getTempPos();
                Vec3d var2 = this.path.getPos(this.mob, this.path.getCurrentIndex());
                if (var1.y > var2.y
                    && !this.mob.onGround
                    && MathHelper.floor(var1.x) == MathHelper.floor(var2.x)
                    && MathHelper.floor(var1.z) == MathHelper.floor(var2.z)) {
                    this.path.setCurrentIndex(this.path.getCurrentIndex() + 1);
                }
            }

            if (!this.isDone()) {
                Vec3d var8 = this.path.getCurrentPos(this.mob);
                if (var8 != null) {
                    Box var9 = new Box(var8.x, var8.y, var8.z, var8.x, var8.y, var8.z).grown(0.5, 0.5, 0.5);
                    List var3 = this.world.getCollisions(this.mob, var9.expanded(0.0, -1.0, 0.0));
                    double var4 = -1.0;
                    var9 = var9.moved(0.0, 1.0, 0.0);

                    for (Box var7 : var3) {
                        var4 = var7.intersectY(var9, var4);
                    }

                    this.mob.getMovementControl().update(var8.x, var8.y + var4, var8.z, this.speed);
                }
            }
        }
    }

    protected void updatePath() {
        Vec3d var1 = this.getTempPos();
        int var2 = this.path.length();

        for (int var3 = this.path.getCurrentIndex(); var3 < this.path.length(); var3++) {
            if (this.path.getNode(var3).y != (int)var1.y) {
                var2 = var3;
                break;
            }
        }

        float var8 = this.mob.width * this.mob.width * this.offset;

        for (int var4 = this.path.getCurrentIndex(); var4 < var2; var4++) {
            Vec3d var5 = this.path.getPos(this.mob, var4);
            if (var1.squaredDistanceTo(var5) < var8) {
                this.path.setCurrentIndex(var4 + 1);
            }
        }

        int var9 = MathHelper.ceil(this.mob.width);
        int var10 = (int)this.mob.height + 1;
        int var6 = var9;

        for (int var7 = var2 - 1; var7 >= this.path.getCurrentIndex(); var7--) {
            if (this.canMoveDirectly(var1, this.path.getPos(this.mob, var7), var9, var10, var6)) {
                this.path.setCurrentIndex(var7);
                break;
            }
        }

        this.doStuckCheck(var1);
    }

    protected void doStuckCheck(Vec3d var1) {
        if (this.ticks - this.lastStuckCheckTime > 100) {
            if (var1.squaredDistanceTo(this.lastStuckCheckPos) < 2.25) {
                this.stop();
            }

            this.lastStuckCheckTime = this.ticks;
            this.lastStuckCheckPos = var1;
        }
    }

    public boolean isDone() {
        return this.path == null || this.path.isDone();
    }

    public void stop() {
        this.path = null;
    }

    protected abstract Vec3d getTempPos();

    protected abstract boolean canUpdatePath();

    protected boolean isInLiquid() {
        return this.mob.isInWater() || this.mob.isInLava();
    }

    protected void trimPath() {
    }

    protected abstract boolean canMoveDirectly(Vec3d vec3d, Vec3d vec3d2, int i, int j, int k);
}

