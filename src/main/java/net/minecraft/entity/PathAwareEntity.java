package net.minecraft.entity;

import java.util.UUID;
import net.minecraft.entity.ai.goal.GoToWalkTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.MobNavigation;
import net.minecraft.entity.attribute.AttributeModifier;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class PathAwareEntity extends MobEntity {
    public static final UUID FLEEING_SPEED_BONUS_ID = UUID.fromString("E199AD21-BA8A-4C53-8D13-6182D5C69D3A");
    public static final AttributeModifier FLEEING_SPEED_MODIFIER = new AttributeModifier(FLEEING_SPEED_BONUS_ID, "Fleeing speed bonus", 2.0, 2)
        .setSerialized(false);
    private BlockPos positionTarget = BlockPos.ORIGIN;
    private float positionTargetRange = -1.0F;
    private Goal goal = new GoToWalkTargetGoal(this, 1.0);
    private boolean field_6809;

    public PathAwareEntity(World var1) {
        super(var1);
    }

    public float getPathfindingFavor(BlockPos var1) {
        return 0.0F;
    }

    @Override
    public boolean canSpawn() {
        return super.canSpawn() && this.getPathfindingFavor(new BlockPos(this.x, this.getBoundingBox().minY, this.z)) >= 0.0F;
    }

    public boolean shouldContinue() {
        return !this.navigation.isIdle();
    }

    public boolean isInWalkTargetRange() {
        return this.isInWalkTargetRange(new BlockPos(this));
    }

    public boolean isInWalkTargetRange(BlockPos var1) {
        return this.positionTargetRange == -1.0F ? true : this.positionTarget.getSquaredDistance(var1) < this.positionTargetRange * this.positionTargetRange;
    }

    public void setPositionTarget(BlockPos var1, int var2) {
        this.positionTarget = var1;
        this.positionTargetRange = var2;
    }

    public BlockPos getPositionTarget() {
        return this.positionTarget;
    }

    public float getPositionTargetRange() {
        return this.positionTargetRange;
    }

    public void method_6173() {
        this.positionTargetRange = -1.0F;
    }

    public boolean hasPositionTarget() {
        return this.positionTargetRange != -1.0F;
    }

    @Override
    protected void updateLeash() {
        super.updateLeash();
        if (this.isLeashed() && this.getLeashOwner() != null && this.getLeashOwner().world == this.world) {
            Entity var1 = this.getLeashOwner();
            this.setPositionTarget(new BlockPos((int)var1.x, (int)var1.y, (int)var1.z), 5);
            float var2 = this.distanceTo(var1);
            if (this instanceof TameableEntity && ((TameableEntity)this).isSitting()) {
                if (var2 > 10.0F) {
                    this.detachLeash(true, true);
                }

                return;
            }

            if (!this.field_6809) {
                this.goals.add(2, this.goal);
                if (this.getNavigation() instanceof MobNavigation) {
                    ((MobNavigation)this.getNavigation()).method_11027(false);
                }

                this.field_6809 = true;
            }

            this.method_6175(var2);
            if (var2 > 4.0F) {
                this.getNavigation().startMovingTo(var1, 1.0);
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
        } else if (!this.isLeashed() && this.field_6809) {
            this.field_6809 = false;
            this.goals.method_4497(this.goal);
            if (this.getNavigation() instanceof MobNavigation) {
                ((MobNavigation)this.getNavigation()).method_11027(true);
            }

            this.method_6173();
        }
    }

    protected void method_6175(float var1) {
    }
}

