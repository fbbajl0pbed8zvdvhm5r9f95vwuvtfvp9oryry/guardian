package net.minecraft.entity.living.mob;

import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.WanderThroughVillageGoal;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public abstract class PathFinderMobEntity extends MobEntity {
    public static final UUID FLEEING_SPEED_BONUS_UUID = UUID.fromString("E199AD21-BA8A-4C53-8D13-6182D5C69D3A");
    public static final AttributeModifier FLEEING_SPEED_BONUS = new AttributeModifier(FLEEING_SPEED_BONUS_UUID, "Fleeing speed bonus", 2.0, 2)
        .setSerialized(false);
    private Path path;
    protected Entity walkTarget;
    protected boolean stoppedMoving;
    protected int fastMovementCooldown;
    private Vec3i pos = new Vec3i(0, 0, 0);
    private float villageRadius = -1.0F;
    private Goal goToWalkTargetGoal = new WanderThroughVillageGoal(this, 1.0);
    private boolean leechedNavigation;

    public PathFinderMobEntity(World var1) {
        super(var1);
    }

    protected boolean hasStoppedMoving() {
        return false;
    }

    @Override
    protected void aiTick() {
        this.world.profiler.push("ai");
        if (this.fastMovementCooldown > 0 && --this.fastMovementCooldown == 0) {
            EntityAttributeInstance var1 = this.getAttribute(EntityAttributes.MOVEMENT_SPEED);
            var1.removeModifier(FLEEING_SPEED_BONUS);
        }

        this.stoppedMoving = this.hasStoppedMoving();
        float var21 = 16.0F;
        if (this.walkTarget == null) {
            this.walkTarget = this.findTarget();
            if (this.walkTarget != null) {
                this.path = this.world.findPath(this, this.walkTarget, var21, true, false, false, true);
            }
        } else if (this.walkTarget.isAlive()) {
            float var2 = this.walkTarget.distanceTo(this);
            if (this.canSee(this.walkTarget)) {
                this.targetInSight(this.walkTarget, var2);
            }
        } else {
            this.walkTarget = null;
        }

        if (this.walkTarget instanceof ServerPlayerEntity && ((ServerPlayerEntity)this.walkTarget).interactionManager.isCreative()) {
            this.walkTarget = null;
        }

        this.world.profiler.pop();
        if (this.stoppedMoving || this.walkTarget == null || this.path != null && this.random.nextInt(20) != 0) {
            if (!this.stoppedMoving
                && (this.path == null && this.random.nextInt(180) == 0 || this.random.nextInt(120) == 0 || this.fastMovementCooldown > 0)
                && this.farFromPlayerTicks < 100) {
                this.updateWanderingPath();
            }
        } else {
            this.path = this.world.findPath(this, this.walkTarget, var21, true, false, false, true);
        }

        int var22 = MathHelper.floor(this.shape.minY + 0.5);
        boolean var3 = this.isInWater();
        boolean var4 = this.isInLava();
        this.pitch = 0.0F;
        if (this.path != null && this.random.nextInt(100) != 0) {
            this.world.profiler.push("followpath");
            Vec3d var5 = this.path.getCurrentPos(this);
            double var6 = this.width * 2.0F;

            while (var5 != null && var5.squaredDistanceTo(this.x, var5.y, this.z) < var6 * var6) {
                this.path.advance();
                if (this.path.isDone()) {
                    var5 = null;
                    this.path = null;
                } else {
                    var5 = this.path.getCurrentPos(this);
                }
            }

            this.jumping = false;
            if (var5 != null) {
                double var8 = var5.x - this.x;
                double var10 = var5.z - this.z;
                double var12 = var5.y - var22;
                float var14 = (float)(Math.atan2(var10, var8) * 180.0 / (float) Math.PI) - 90.0F;
                float var15 = MathHelper.wrapDegrees(var14 - this.yaw);
                this.forwardSpeed = (float)this.getAttribute(EntityAttributes.MOVEMENT_SPEED).get();
                if (var15 > 30.0F) {
                    var15 = 30.0F;
                }

                if (var15 < -30.0F) {
                    var15 = -30.0F;
                }

                this.yaw += var15;
                if (this.stoppedMoving && this.walkTarget != null) {
                    double var16 = this.walkTarget.x - this.x;
                    double var18 = this.walkTarget.z - this.z;
                    float var20 = this.yaw;
                    this.yaw = (float)(Math.atan2(var18, var16) * 180.0 / (float) Math.PI) - 90.0F;
                    var15 = (var20 - this.yaw + 90.0F) * (float) Math.PI / 180.0F;
                    this.sidewaysSpeed = -MathHelper.sin(var15) * this.forwardSpeed * 1.0F;
                    this.forwardSpeed = MathHelper.cos(var15) * this.forwardSpeed * 1.0F;
                }

                if (var12 > 0.0) {
                    this.jumping = true;
                }
            }

            if (this.walkTarget != null) {
                this.lookAt(this.walkTarget, 30.0F, 30.0F);
            }

            if (this.collidingHorizontally && !this.hasPath()) {
                this.jumping = true;
            }

            if (this.random.nextFloat() < 0.8F && (var3 || var4)) {
                this.jumping = true;
            }

            this.world.profiler.pop();
        } else {
            super.aiTick();
            this.path = null;
        }
    }

    protected void updateWanderingPath() {
        this.world.profiler.push("stroll");
        boolean var1 = false;
        int var2 = -1;
        int var3 = -1;
        int var4 = -1;
        float var5 = -99999.0F;

        for (int var6 = 0; var6 < 10; var6++) {
            int var7 = MathHelper.floor(this.x + this.random.nextInt(13) - 6.0);
            int var8 = MathHelper.floor(this.y + this.random.nextInt(7) - 3.0);
            int var9 = MathHelper.floor(this.z + this.random.nextInt(13) - 6.0);
            float var10 = this.getPathfindingFavor(var7, var8, var9);
            if (var10 > var5) {
                var5 = var10;
                var2 = var7;
                var3 = var8;
                var4 = var9;
                var1 = true;
            }
        }

        if (var1) {
            this.path = this.world.findPath(this, var2, var3, var4, 10.0F, true, false, false, true);
        }

        this.world.profiler.pop();
    }

    protected void targetInSight(Entity var1, float var2) {
    }

    public float getPathfindingFavor(int var1, int var2, int var3) {
        return 0.0F;
    }

    protected Entity findTarget() {
        return null;
    }

    @Override
    public boolean canSpawn() {
        int var1 = MathHelper.floor(this.x);
        int var2 = MathHelper.floor(this.shape.minY);
        int var3 = MathHelper.floor(this.z);
        return super.canSpawn() && this.getPathfindingFavor(var1, var2, var3) >= 0.0F;
    }

    public boolean hasPath() {
        return this.path != null;
    }

    public void setPath(Path var1) {
        this.path = var1;
    }

    public Entity getWalkTarget() {
        return this.walkTarget;
    }

    public void setWalkTarget(Entity var1) {
        this.walkTarget = var1;
    }

    public boolean isInVillage() {
        return this.isValidGoalTarget(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z));
    }

    public boolean isValidGoalTarget(int var1, int var2, int var3) {
        return this.villageRadius == -1.0F ? true : this.pos.squaredDistanceTo(var1, var2, var3) < this.villageRadius * this.villageRadius;
    }

    public void setVillagePosAndRadius(int var1, int var2, int var3, int var4) {
        this.pos.setPosition(var1, var2, var3);
        this.villageRadius = var4;
    }

    public Vec3i getPos() {
        return this.pos;
    }

    public float getVillageRadius() {
        return this.villageRadius;
    }

    public void resetVillageRadius() {
        this.villageRadius = -1.0F;
    }

    public boolean inVillage() {
        return this.villageRadius != -1.0F;
    }

    @Override
    protected void updateLeashStatus() {
        super.updateLeashStatus();
        if (this.isLeashed() && this.getLeashHolder() != null && this.getLeashHolder().world == this.world) {
            Entity var1 = this.getLeashHolder();
            this.setVillagePosAndRadius((int)var1.x, (int)var1.y, (int)var1.z, 5);
            float var2 = this.distanceTo(var1);
            if (this instanceof TameableEntity && ((TameableEntity)this).isSitting()) {
                if (var2 > 10.0F) {
                    this.detachLeash(true, true);
                }

                return;
            }

            if (!this.leechedNavigation) {
                this.goalSelector.addGoal(2, this.goToWalkTargetGoal);
                this.getNavigation().setCanFloat(false);
                this.leechedNavigation = true;
            }

            this.updateForLeashLength(var2);
            if (var2 > 4.0F) {
                this.getNavigation().moveTo(var1, 1.0);
            }

            if (var2 > 6.0F) {
                double var3 = (var1.x - this.x) / var2;
                double var5 = (var1.y - this.y) / var2;
                double var7 = (var1.z - this.z) / var2;
                this.velocityX = this.velocityX + var3 * Math.abs(var3) * 0.4;
                this.velocityY = this.velocityY + var5 * Math.abs(var5) * 0.4;
                this.velocityZ = this.velocityZ + var7 * Math.abs(var7) * 0.4;
            }

            if (var2 > 10.0F) {
                this.detachLeash(true, true);
            }
        } else if (!this.isLeashed() && this.leechedNavigation) {
            this.leechedNavigation = false;
            this.goalSelector.removeGoal(this.goToWalkTargetGoal);
            this.getNavigation().setCanFloat(true);
            this.resetVillageRadius();
        }
    }

    protected void updateForLeashLength(float var1) {
    }
}

