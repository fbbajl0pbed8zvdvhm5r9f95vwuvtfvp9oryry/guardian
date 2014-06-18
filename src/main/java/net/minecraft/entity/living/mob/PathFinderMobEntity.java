package net.minecraft.entity.living.mob;

import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.WanderThroughVillageGoal;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class PathFinderMobEntity extends MobEntity {
    public static final UUID FLEEING_SPEED_BONUS_UUID = UUID.fromString("E199AD21-BA8A-4C53-8D13-6182D5C69D3A");
    public static final AttributeModifier FLEEING_SPEED_BONUS = new AttributeModifier(FLEEING_SPEED_BONUS_UUID, "Fleeing speed bonus", 2.0, 2)
        .setSerialized(false);
    private BlockPos pos = BlockPos.ORIGIN;
    private float villageRadius = -1.0F;
    private Goal goToWalkTargetGoal = new WanderThroughVillageGoal(this, 1.0);
    private boolean leechedNavigation;

    public PathFinderMobEntity(World var1) {
        super(var1);
    }

    public float getPathfindingFavor(BlockPos var1) {
        return 0.0F;
    }

    @Override
    public boolean canSpawn() {
        return super.canSpawn() && this.getPathfindingFavor(new BlockPos(this.x, this.getShape().minY, this.z)) >= 0.0F;
    }

    public boolean isNavigating() {
        return !this.entityNavigation.isDone();
    }

    public boolean isInVillage() {
        return this.isValidGoalTarget(new BlockPos(this));
    }

    public boolean isValidGoalTarget(BlockPos var1) {
        return this.villageRadius == -1.0F ? true : this.pos.squaredDistanceTo(var1) < this.villageRadius * this.villageRadius;
    }

    public void setVillagePosAndRadius(BlockPos var1, int var2) {
        this.pos = var1;
        this.villageRadius = var2;
    }

    public BlockPos getPos() {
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
            this.setVillagePosAndRadius(new BlockPos((int)var1.x, (int)var1.y, (int)var1.z), 5);
            float var2 = this.distanceTo(var1);
            if (this instanceof TameableEntity && ((TameableEntity)this).isSitting()) {
                if (var2 > 10.0F) {
                    this.detachLeash(true, true);
                }

                return;
            }

            if (!this.leechedNavigation) {
                this.goalSelector.addGoal(2, this.goToWalkTargetGoal);
                if (this.getNavigation() instanceof GroundPathNavigation) {
                    ((GroundPathNavigation)this.getNavigation()).setCanSwim(false);
                }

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
            if (this.getNavigation() instanceof GroundPathNavigation) {
                ((GroundPathNavigation)this.getNavigation()).setCanSwim(true);
            }

            this.resetVillageRadius();
        }
    }

    protected void updateForLeashLength(float var1) {
    }
}

