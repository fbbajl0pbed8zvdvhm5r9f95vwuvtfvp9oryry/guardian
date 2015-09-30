package net.minecraft.entity.living.mob;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.WanderThroughVillageGoal;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.ai.pathing.PathBlockingType;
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
    private Goal goToWalkTargetGoal;
    private boolean leechedNavigation;
    private Map<PathBlockingType, Float> f_40267302 = Maps.newEnumMap(PathBlockingType.class);
    private float waterPenalty = PathBlockingType.WATER.getPenalty();

    public PathFinderMobEntity(World world) {
        super(world);
        this.goToWalkTargetGoal = new WanderThroughVillageGoal(this, 1.0);
    }

    public float m_36678812(PathBlockingType pathBlockingType) {
        Float float_ = this.f_40267302.get(pathBlockingType);
        return float_ == null ? pathBlockingType.getPenalty() : float_;
    }

    public void m_76502419(PathBlockingType pathBlockingType, float f) {
        this.f_40267302.put(pathBlockingType, f);
    }

    public float getPathfindingFavor(BlockPos blockPos) {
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

    public boolean isValidGoalTarget(BlockPos blockPos) {
        return this.villageRadius == -1.0F ? true : this.pos.squaredDistanceTo(blockPos) < this.villageRadius * this.villageRadius;
    }

    public void setVillagePosAndRadius(BlockPos blockPos, int i) {
        this.pos = blockPos;
        this.villageRadius = i;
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
            Entity entity = this.getLeashHolder();
            this.setVillagePosAndRadius(new BlockPos((int)entity.x, (int)entity.y, (int)entity.z), 5);
            float f = this.distanceTo(entity);
            if (this instanceof TameableEntity && ((TameableEntity)this).isSitting()) {
                if (f > 10.0F) {
                    this.detachLeash(true, true);
                }

                return;
            }

            if (!this.leechedNavigation) {
                this.goalSelector.addGoal(2, this.goToWalkTargetGoal);
                if (this.getNavigation() instanceof GroundPathNavigation) {
                    this.waterPenalty = this.m_36678812(PathBlockingType.WATER);
                    this.m_76502419(PathBlockingType.WATER, 1.0F);
                }

                this.leechedNavigation = true;
            }

            this.updateForLeashLength(f);
            if (f > 4.0F) {
                this.getNavigation().moveTo(entity, 1.0);
            }

            if (f > 6.0F) {
                double d = (entity.x - this.x) / f;
                double e = (entity.y - this.y) / f;
                double g = (entity.z - this.z) / f;
                this.velocityX = this.velocityX + d * Math.abs(d) * 0.4;
                this.velocityY = this.velocityY + e * Math.abs(e) * 0.4;
                this.velocityZ = this.velocityZ + g * Math.abs(g) * 0.4;
            }

            if (f > 10.0F) {
                this.detachLeash(true, true);
            }
        } else if (!this.isLeashed() && this.leechedNavigation) {
            this.leechedNavigation = false;
            this.goalSelector.removeGoal(this.goToWalkTargetGoal);
            if (this.getNavigation() instanceof GroundPathNavigation) {
                this.m_76502419(PathBlockingType.WATER, this.waterPenalty);
            }

            this.resetVillageRadius();
        }
    }

    protected void updateForLeashLength(float f) {
    }
}

