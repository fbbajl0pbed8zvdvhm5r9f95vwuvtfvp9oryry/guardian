package net.minecraft.entity.ai.pathing;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkCache;

public abstract class EntityNavigation {
    protected MobEntity mob;
    protected World world;
    protected Path currentPath;
    protected double speed;
    private final EntityAttributeInstance followRange;
    private int tickCount;
    private int pathStartTime;
    private Vec3d pathStartPos = new Vec3d(0.0, 0.0, 0.0);
    private float field_11967 = 1.0F;
    private final PathNodeNavigator navigator;

    public EntityNavigation(MobEntity var1, World var2) {
        this.mob = var1;
        this.world = var2;
        this.followRange = var1.initializeAttribute(EntityAttributes.GENERIC_FOLLOW_RANGE);
        this.navigator = this.createNavigator();
    }

    protected abstract PathNodeNavigator createNavigator();

    public void setSpeed(double var1) {
        this.speed = var1;
    }

    public float getFollowRange() {
        return (float)this.followRange.getValue();
    }

    public final Path findPathTo(double var1, double var3, double var5) {
        return this.findPathTo(new BlockPos(MathHelper.floor(var1), (int)var3, MathHelper.floor(var5)));
    }

    public Path findPathTo(BlockPos var1) {
        if (!this.isAtValidPosition()) {
            return null;
        }

        float var2 = this.getFollowRange();
        this.world.profiler.push("pathfind");
        BlockPos var3 = new BlockPos(this.mob);
        int var4 = (int)(var2 + 8.0F);
        ChunkCache var5 = new ChunkCache(this.world, var3.add(-var4, -var4, -var4), var3.add(var4, var4, var4), 0);
        Path var6 = this.navigator.findPathToAny(var5, this.mob, var1, var2);
        this.world.profiler.pop();
        return var6;
    }

    public boolean startMovingTo(double var1, double var3, double var5, double var7) {
        Path var9 = this.findPathTo(MathHelper.floor(var1), (int)var3, MathHelper.floor(var5));
        return this.startMovingAlong(var9, var7);
    }

    public void method_11038(float var1) {
        this.field_11967 = var1;
    }

    public Path findPathTo(Entity var1) {
        if (!this.isAtValidPosition()) {
            return null;
        }

        float var2 = this.getFollowRange();
        this.world.profiler.push("pathfind");
        BlockPos var3 = new BlockPos(this.mob).up();
        int var4 = (int)(var2 + 16.0F);
        ChunkCache var5 = new ChunkCache(this.world, var3.add(-var4, -var4, -var4), var3.add(var4, var4, var4), 0);
        Path var6 = this.navigator.findPathToAny(var5, this.mob, var1, var2);
        this.world.profiler.pop();
        return var6;
    }

    public boolean startMovingTo(Entity var1, double var2) {
        Path var4 = this.findPathTo(var1);
        return var4 != null ? this.startMovingAlong(var4, var2) : false;
    }

    public boolean startMovingAlong(Path var1, double var2) {
        if (var1 == null) {
            this.currentPath = null;
            return false;
        }

        if (!var1.equalsPath(this.currentPath)) {
            this.currentPath = var1;
        }

        this.adjustPath();
        if (this.currentPath.getNodeCount() == 0) {
            return false;
        }

        this.speed = var2;
        Vec3d var4 = this.getPos();
        this.pathStartTime = this.tickCount;
        this.pathStartPos = var4;
        return true;
    }

    public Path getCurrentPath() {
        return this.currentPath;
    }

    public void tick() {
        this.tickCount++;
        if (!this.isIdle()) {
            if (this.isAtValidPosition()) {
                this.continueFollowingPath();
            } else if (this.currentPath != null && this.currentPath.getCurrentNode() < this.currentPath.getNodeCount()) {
                Vec3d var1 = this.getPos();
                Vec3d var2 = this.currentPath.getNodePosition(this.mob, this.currentPath.getCurrentNode());
                if (var1.y > var2.y
                    && !this.mob.onGround
                    && MathHelper.floor(var1.x) == MathHelper.floor(var2.x)
                    && MathHelper.floor(var1.z) == MathHelper.floor(var2.z)) {
                    this.currentPath.setCurrentNode(this.currentPath.getCurrentNode() + 1);
                }
            }

            if (!this.isIdle()) {
                Vec3d var8 = this.currentPath.getCurrentPosition(this.mob);
                if (var8 != null) {
                    Box var9 = new Box(var8.x, var8.y, var8.z, var8.x, var8.y, var8.z).expand(0.5, 0.5, 0.5);
                    List var3 = this.world.doesBoxCollide(this.mob, var9.stretch(0.0, -1.0, 0.0));
                    double var4 = -1.0;
                    var9 = var9.offset(0.0, 1.0, 0.0);

                    for (Box var7 : var3) {
                        var4 = var7.method_589(var9, var4);
                    }

                    this.mob.getMotionHelper().moveTo(var8.x, var8.y + var4, var8.z, this.speed);
                }
            }
        }
    }

    protected void continueFollowingPath() {
        Vec3d var1 = this.getPos();
        int var2 = this.currentPath.getNodeCount();

        for (int var3 = this.currentPath.getCurrentNode(); var3 < this.currentPath.getNodeCount(); var3++) {
            if (this.currentPath.getNode(var3).posY != (int)var1.y) {
                var2 = var3;
                break;
            }
        }

        float var8 = this.mob.width * this.mob.width * this.field_11967;

        for (int var4 = this.currentPath.getCurrentNode(); var4 < var2; var4++) {
            Vec3d var5 = this.currentPath.getNodePosition(this.mob, var4);
            if (var1.squaredDistanceTo(var5) < var8) {
                this.currentPath.setCurrentNode(var4 + 1);
            }
        }

        int var9 = MathHelper.ceil(this.mob.width);
        int var10 = (int)this.mob.height + 1;
        int var6 = var9;

        for (int var7 = var2 - 1; var7 >= this.currentPath.getCurrentNode(); var7--) {
            if (this.canPathDirectlyThrough(var1, this.currentPath.getNodePosition(this.mob, var7), var9, var10, var6)) {
                this.currentPath.setCurrentNode(var7);
                break;
            }
        }

        this.checkTimeouts(var1);
    }

    protected void checkTimeouts(Vec3d var1) {
        if (this.tickCount - this.pathStartTime > 100) {
            if (var1.squaredDistanceTo(this.pathStartPos) < 2.25) {
                this.stop();
            }

            this.pathStartTime = this.tickCount;
            this.pathStartPos = var1;
        }
    }

    public boolean isIdle() {
        return this.currentPath == null || this.currentPath.isFinished();
    }

    public void stop() {
        this.currentPath = null;
    }

    protected abstract Vec3d getPos();

    protected abstract boolean isAtValidPosition();

    protected boolean isInLiquid() {
        return this.mob.isTouchingWater() || this.mob.isTouchingLava();
    }

    protected void adjustPath() {
    }

    protected abstract boolean canPathDirectlyThrough(Vec3d origin, Vec3d target, int sizeX, int sizeY, int sizeZ);
}

