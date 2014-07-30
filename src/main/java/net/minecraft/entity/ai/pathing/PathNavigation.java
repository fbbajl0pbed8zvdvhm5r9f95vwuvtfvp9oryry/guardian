package net.minecraft.entity.ai.pathing;

import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListeningExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.util.concurrent.Executors;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldRegion;

public abstract class PathNavigation {
    private static final ListeningExecutorService f_94969755 = MoreExecutors.listeningDecorator(
        Executors.newCachedThreadPool(new ThreadFactoryBuilder().setDaemon(true).build())
    );
    protected MobEntity mob;
    protected World world;
    protected Path path;
    protected double speed;
    private final EntityAttributeInstance followRange;
    private int ticks;
    private int lastStuckCheckTime;
    private Vec3d lastStuckCheckPos = new Vec3d(0.0, 0.0, 0.0);
    private float offset = 1.0F;
    private ListenableFuture f_17536495 = Futures.immediateCancelledFuture();

    public PathNavigation(MobEntity var1, World var2) {
        this.mob = var1;
        this.world = var2;
        this.followRange = var1.getAttribute(EntityAttributes.FOLLOW_RANGE);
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
        Path var6 = this.createPathFinder().findPath(var5, this.mob, var1, var2);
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
        Path var6 = this.createPathFinder().findPath(var5, this.mob, var1, var2);
        this.world.profiler.pop();
        return var6;
    }

    public boolean moveTo(Entity var1, double var2) {
        this.f_17536495.cancel(true);
        this.f_17536495 = f_94969755.submit(new PathNavigation__93827292(this, var1));
        Futures.addCallback(this.f_17536495, new PathNavigation__23690931(this, var2));
        return true;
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
            }

            if (!this.isDone()) {
                Vec3d var1 = this.path.getCurrentPos(this.mob);
                if (var1 != null) {
                    this.mob.getMovementControl().update(var1.x, var1.y, var1.z, this.speed);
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
            if (var1.squaredDistanceTo(this.path.getPos(this.mob, var4)) < var8) {
                this.path.setCurrentIndex(var4 + 1);
            }
        }

        int var9 = MathHelper.ceil(this.mob.width);
        int var5 = (int)this.mob.height + 1;
        int var6 = var9;

        for (int var7 = var2 - 1; var7 >= this.path.getCurrentIndex(); var7--) {
            if (this.canMoveDirectly(var1, this.path.getPos(this.mob, var7), var9, var5, var6)) {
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

