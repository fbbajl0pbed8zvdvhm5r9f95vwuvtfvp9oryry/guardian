package net.minecraft.entity.ai.pathing;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.unmapped.C_58640458;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldRegion;
import net.minecraft.world.WorldView;

public abstract class PathNavigation {
    protected final MobEntity mob;
    protected final World world;
    @Nullable
    protected Path path;
    protected double speed;
    private final EntityAttributeInstance followRange;
    protected int ticks;
    protected int lastStuckCheckTime;
    protected Vec3d lastStuckCheckPos = Vec3d.ZERO;
    protected Vec3d timeoutCacheNode = Vec3d.ZERO;
    protected long timeoutTimer;
    protected long lastTimeoutCheck;
    protected double timeoutLimit;
    protected float maxDistanceToWaypoint = 0.5F;
    protected boolean delayedRecomputation;
    protected long lastRecomputeTime;
    protected NodeEvaluator nodeEvaluator;
    private BlockPos f_43936689;
    private int f_92104654;
    private PathFinder pathFinder;

    public PathNavigation(MobEntity mobEntity, World world) {
        this.mob = mobEntity;
        this.world = world;
        this.followRange = mobEntity.getAttribute(EntityAttributes.FOLLOW_RANGE);
        this.pathFinder = this.createPathFinder(MathHelper.floor(this.followRange.get() * 16.0));
    }

    public BlockPos getTarget() {
        return this.f_43936689;
    }

    protected abstract PathFinder createPathFinder(int i);

    public void setSpeed(double d) {
        this.speed = d;
    }

    public float getFollowRange() {
        return (float)this.followRange.get();
    }

    public boolean hasDelayedRecomputation() {
        return this.delayedRecomputation;
    }

    public void recomputePath() {
        if (this.world.getTime() - this.lastRecomputeTime > 20L) {
            if (this.f_43936689 != null) {
                this.path = null;
                this.path = this.findPath(this.f_43936689, this.f_92104654);
                this.lastRecomputeTime = this.world.getTime();
                this.delayedRecomputation = false;
            }
        } else {
            this.delayedRecomputation = true;
        }
    }

    @Nullable
    public final Path findPath(double d, double e, double f, int i) {
        return this.findPath(new BlockPos(d, e, f), i);
    }

    @Nullable
    public Path m_23001857(Stream<BlockPos> stream, int i) {
        return this.m_58670179(stream.collect(Collectors.toSet()), 8, false, i);
    }

    @Nullable
    public Path findPath(BlockPos blockPos, int i) {
        return this.m_58670179(ImmutableSet.of(blockPos), 8, false, i);
    }

    @Nullable
    public Path findPath(Entity entity, int i) {
        return this.m_58670179(ImmutableSet.of(new BlockPos(entity)), 16, true, i);
    }

    @Nullable
    protected Path m_58670179(Set<BlockPos> set, int i, boolean bl, int j) {
        if (set.isEmpty()) {
            return null;
        }

        if (this.mob.y < 0.0) {
            return null;
        }

        if (!this.canUpdatePath()) {
            return null;
        }

        if (this.path != null && !this.path.isDone() && set.contains(this.f_43936689)) {
            return this.path;
        }

        this.world.m_29372137().push("pathfind");
        float f = this.getFollowRange();
        BlockPos blockPos = bl ? new BlockPos(this.mob).up() : new BlockPos(this.mob);
        int k = (int)(f + i);
        WorldView worldView = new WorldRegion(this.world, blockPos.add(-k, -k, -k), blockPos.add(k, k, k));
        Path path = this.pathFinder.findPath(worldView, this.mob, set, f, j);
        this.world.m_29372137().pop();
        if (path != null && path.getDebugTarget() != null) {
            this.f_43936689 = path.getDebugTarget();
            this.f_92104654 = j;
        }

        return path;
    }

    public boolean moveTo(double d, double e, double f, double g) {
        return this.moveAlong(this.findPath(d, e, f, 1), g);
    }

    public boolean moveTo(Entity entity, double d) {
        Path path = this.findPath(entity, 1);
        return path != null && this.moveAlong(path, d);
    }

    public boolean moveAlong(@Nullable Path path, double d) {
        if (path == null) {
            this.path = null;
            return false;
        }

        if (!path.equals(this.path)) {
            this.path = path;
        }

        this.trimPath();
        if (this.path.length() <= 0) {
            return false;
        }

        this.speed = d;
        Vec3d vec3d = this.getTempPos();
        this.lastStuckCheckTime = this.ticks;
        this.lastStuckCheckPos = vec3d;
        return true;
    }

    @Nullable
    public Path getPath() {
        return this.path;
    }

    public void tick() {
        this.ticks++;
        if (this.delayedRecomputation) {
            this.recomputePath();
        }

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

            C_58640458.m_13177546(this.world, this.mob, this.path, this.maxDistanceToWaypoint);
            if (!this.isDone()) {
                Vec3d vec3d3 = this.path.getCurrentPos(this.mob);
                BlockPos blockPos = new BlockPos(vec3d3);
                this.mob
                    .getMovementControl()
                    .update(
                        vec3d3.x,
                        this.world.getBlockState(blockPos.down()).isAir() ? vec3d3.y : WalkNodeEvaluator.m_32138905(this.world, blockPos),
                        vec3d3.z,
                        this.speed
                    );
            }
        }
    }

    protected void updatePath() {
        Vec3d vec3d = this.getTempPos();
        this.maxDistanceToWaypoint = this.mob.m_64705399() > 0.75F ? this.mob.m_64705399() / 2.0F : 0.75F - this.mob.m_64705399() / 2.0F;
        Vec3d vec3d2 = this.path.getCurrentPos();
        if (Math.abs(this.mob.x - (vec3d2.x + 0.5)) < this.maxDistanceToWaypoint
            && Math.abs(this.mob.z - (vec3d2.z + 0.5)) < this.maxDistanceToWaypoint
            && Math.abs(this.mob.y - vec3d2.y) < 1.0) {
            this.path.setCurrentIndex(this.path.getCurrentIndex() + 1);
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
            if (vec3d2.equals(this.timeoutCacheNode)) {
                this.timeoutTimer = this.timeoutTimer + (Utils.getTimeMillis() - this.lastTimeoutCheck);
            } else {
                this.timeoutCacheNode = vec3d2;
                double d = vec3d.distanceTo(this.timeoutCacheNode);
                this.timeoutLimit = this.mob.getSpeed() > 0.0F ? d / this.mob.getSpeed() * 1000.0 : 0.0;
            }

            if (this.timeoutLimit > 0.0 && this.timeoutTimer > this.timeoutLimit * 3.0) {
                this.timeoutCacheNode = Vec3d.ZERO;
                this.timeoutTimer = 0L;
                this.timeoutLimit = 0.0;
                this.stop();
            }

            this.lastTimeoutCheck = Utils.getTimeMillis();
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
        return this.mob.isInWaterOrInBubbleColumn() || this.mob.isInLava();
    }

    protected void trimPath() {
        if (this.path != null) {
            for (int i = 0; i < this.path.length(); i++) {
                PathNode pathNode = this.path.getNode(i);
                PathNode pathNode2 = i + 1 < this.path.length() ? this.path.getNode(i + 1) : null;
                BlockState blockState = this.world.getBlockState(new BlockPos(pathNode.x, pathNode.y, pathNode.z));
                Block block = blockState.getBlock();
                if (block == Blocks.CAULDRON) {
                    this.path.setNode(i, pathNode.clone(pathNode.x, pathNode.y + 1, pathNode.z));
                    if (pathNode2 != null && pathNode.y >= pathNode2.y) {
                        this.path.setNode(i + 1, pathNode2.clone(pathNode2.x, pathNode.y + 1, pathNode2.z));
                    }
                }
            }
        }
    }

    protected abstract boolean canMoveDirectly(Vec3d vec3d, Vec3d vec3d2, int i, int j, int k);

    public boolean isStableDestination(BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.down();
        return this.world.getBlockState(blockPos2).isSolidRender(this.world, blockPos2);
    }

    public NodeEvaluator getNodeEvaluator() {
        return this.nodeEvaluator;
    }

    public void setCanFloat(boolean bl) {
        this.nodeEvaluator.setCanFloat(bl);
    }

    public boolean canFloat() {
        return this.nodeEvaluator.canFloat();
    }

    public void m_54909136(BlockPos blockPos) {
        if (this.path != null && !this.path.isDone() && this.path.length() != 0) {
            PathNode pathNode = this.path.getTarget();
            Vec3d vec3d = new Vec3d((pathNode.x + this.mob.x) / 2.0, (pathNode.y + this.mob.y) / 2.0, (pathNode.z + this.mob.z) / 2.0);
            if (blockPos.m_69706092(vec3d, this.path.length() - this.path.getCurrentIndex())) {
                this.recomputePath();
            }
        }
    }
}

