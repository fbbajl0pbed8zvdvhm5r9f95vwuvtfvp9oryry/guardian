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
    private float offset = 0.75F;
    private Vec3d timeoutCacheNode = new Vec3d(0.0, 0.0, 0.0);
    private long timeoutTimer = 0L;
    private long lastTimeoutCheck = 0L;
    private double timeoutLimit;
    private int f_77256045 = 0;
    private BlockPos target;
    private final PathFinder pathFinder;

    public PathNavigation(MobEntity mobEntity, World world) {
        this.mob = mobEntity;
        this.world = world;
        this.followRange = mobEntity.getAttribute(EntityAttributes.FOLLOW_RANGE);
        this.pathFinder = this.createPathFinder();
        this.world.m_55654331().m_38256086(this);
    }

    protected abstract PathFinder createPathFinder();

    public void setSpeed(double d) {
        this.speed = d;
    }

    public float getFollowRange() {
        return (float)this.followRange.get();
    }

    public final Path findPath(double d, double e, double f) {
        return this.findPath(new BlockPos(MathHelper.floor(d), (int)e, MathHelper.floor(f)));
    }

    public Path findPath(BlockPos blockPos) {
        if (!this.canUpdatePath()) {
            return null;
        }

        if (this.path != null && !this.path.isDone() && blockPos.equals(this.target)) {
            return this.path;
        }

        this.target = blockPos;
        float f = this.getFollowRange();
        this.world.profiler.push("pathfind");
        BlockPos blockPos2 = new BlockPos(this.mob);
        int i = (int)(f + 8.0F);
        WorldRegion worldRegion = new WorldRegion(this.world, blockPos2.add(-i, -i, -i), blockPos2.add(i, i, i), 0);
        Path path = this.pathFinder.findPath(worldRegion, this.mob, this.target, f);
        this.world.profiler.pop();
        return path;
    }

    public Path findPath(Entity entity) {
        if (!this.canUpdatePath()) {
            return null;
        }

        BlockPos blockPos = new BlockPos(entity);
        if (this.path != null && !this.path.isDone() && blockPos.equals(this.target)) {
            return this.path;
        }

        this.target = blockPos;
        float f = this.getFollowRange();
        this.world.profiler.push("pathfind");
        BlockPos blockPos2 = new BlockPos(this.mob).up();
        int i = (int)(f + 16.0F);
        WorldRegion worldRegion = new WorldRegion(this.world, blockPos2.add(-i, -i, -i), blockPos2.add(i, i, i), 0);
        Path path = this.pathFinder.findPath(worldRegion, this.mob, entity, f);
        this.world.profiler.pop();
        return path;
    }

    public void setOffset(float f) {
        this.offset = f;
    }

    public boolean moveTo(double d, double e, double f, double g) {
        Path path = this.findPath(MathHelper.floor(d), (int)e, MathHelper.floor(f));
        return this.moveAlong(path, g);
    }

    public boolean moveTo(Entity entity, double d) {
        Path path = this.findPath(entity);
        return path != null ? this.moveAlong(path, d) : false;
    }

    public boolean moveAlong(Path path, double d) {
        if (path == null) {
            this.path = null;
            return false;
        }

        if (!path.equals(this.path)) {
            this.path = path;
        }

        this.trimPath();
        if (this.path.length() == 0) {
            return false;
        }

        this.speed = d;
        Vec3d vec3d = this.getTempPos();
        this.lastStuckCheckTime = this.ticks;
        this.lastStuckCheckPos = vec3d;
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
                Vec3d vec3d = this.getTempPos();
                Vec3d vec3d2 = this.path.getPos(this.mob, this.path.getCurrentIndex());
                if (vec3d.y > vec3d2.y
                    && !this.mob.onGround
                    && MathHelper.floor(vec3d.x) == MathHelper.floor(vec3d2.x)
                    && MathHelper.floor(vec3d.z) == MathHelper.floor(vec3d2.z)) {
                    this.path.setCurrentIndex(this.path.getCurrentIndex() + 1);
                }
            }

            if (!this.isDone()) {
                Vec3d vec3d3 = this.path.getCurrentPos(this.mob);
                if (vec3d3 != null) {
                    Box box = new Box(vec3d3.x, vec3d3.y, vec3d3.z, vec3d3.x, vec3d3.y, vec3d3.z).grown(0.5, 0.5, 0.5);
                    List<Box> list = this.world.getCollisions(this.mob, box.expanded(0.0, -1.0, 0.0));
                    double d = -1.0;
                    box = box.moved(0.0, 1.0, 0.0);

                    for (Box box2 : list) {
                        d = box2.intersectY(box, d);
                    }

                    this.mob.getMovementControl().update(vec3d3.x, vec3d3.y + d, vec3d3.z, this.speed);
                }
            }
        }
    }

    protected void updatePath() {
        Vec3d vec3d = this.getTempPos();
        int i = this.path.length();

        for (int j = this.path.getCurrentIndex(); j < this.path.length(); j++) {
            if (this.path.getNode(j).y != (int)vec3d.y) {
                i = j;
                break;
            }
        }

        float f = this.mob.width * this.mob.width * this.offset;

        for (int k = this.path.getCurrentIndex(); k < i; k++) {
            Vec3d vec3d2 = this.path.getPos(this.mob, k);
            if (vec3d.squaredDistanceTo(vec3d2) < f) {
                this.path.setCurrentIndex(k + 1);
            }
        }

        int l = MathHelper.ceil(this.mob.width);
        int m = (int)this.mob.height + 1;
        int n = l;

        for (int o = i - 1; o >= this.path.getCurrentIndex(); o--) {
            if (this.canMoveDirectly(vec3d, this.path.getPos(this.mob, o), l, m, n)) {
                this.path.setCurrentIndex(o);
                break;
            }
        }

        this.doStuckCheck(vec3d);
    }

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
            if (!vec3d2.equals(this.timeoutCacheNode)) {
                this.timeoutCacheNode = vec3d2;
                double d = vec3d.distanceTo(this.timeoutCacheNode);
                this.timeoutLimit = this.mob.getSpeed() > 0.0F ? d / this.mob.getSpeed() * 1000.0 : 0.0;
            } else {
                this.timeoutTimer = this.timeoutTimer + (System.currentTimeMillis() - this.lastTimeoutCheck);
            }

            if (this.timeoutLimit > 0.0 && this.timeoutTimer > this.timeoutLimit * 3.0) {
                this.timeoutCacheNode = new Vec3d(0.0, 0.0, 0.0);
                this.timeoutTimer = 0L;
                this.timeoutLimit = 0.0;
                this.stop();
            }

            this.lastTimeoutCheck = System.currentTimeMillis();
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

