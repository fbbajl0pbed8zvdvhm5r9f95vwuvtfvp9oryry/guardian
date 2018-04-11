package net.minecraft.entity.ai.goal;

import java.util.List;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

public class FollowBoatGoal extends Goal {
    private int updatePathCooldown;
    private final PathFinderMobEntity mob;
    private LivingEntity following;
    private BoatGoal goal;

    public FollowBoatGoal(PathFinderMobEntity pathFinderMobEntity) {
        this.mob = pathFinderMobEntity;
    }

    @Override
    public boolean canStart() {
        List<BoatEntity> list = this.mob.world.getEntitiesOfType(BoatEntity.class, this.mob.getShape().expand(5.0));
        boolean bl = false;

        for (BoatEntity boatEntity : list) {
            if (boatEntity.getControllingPassenger() != null
                && (
                    MathHelper.abs(((LivingEntity)boatEntity.getControllingPassenger()).sidewaysSpeed) > 0.0F
                        || MathHelper.abs(((LivingEntity)boatEntity.getControllingPassenger()).forwardSpeed) > 0.0F
                )) {
                bl = true;
                break;
            }
        }

        return this.following != null && (MathHelper.abs(this.following.sidewaysSpeed) > 0.0F || MathHelper.abs(this.following.forwardSpeed) > 0.0F) || bl;
    }

    @Override
    public boolean canStop() {
        return true;
    }

    @Override
    public boolean shouldContinue() {
        return this.following != null
            && this.following.isRiding()
            && (MathHelper.abs(this.following.sidewaysSpeed) > 0.0F || MathHelper.abs(this.following.forwardSpeed) > 0.0F);
    }

    @Override
    public void start() {
        for (BoatEntity boatEntity : this.mob.world.getEntitiesOfType(BoatEntity.class, this.mob.getShape().expand(5.0))) {
            if (boatEntity.getControllingPassenger() != null && boatEntity.getControllingPassenger() instanceof LivingEntity) {
                this.following = (LivingEntity)boatEntity.getControllingPassenger();
                break;
            }
        }

        this.updatePathCooldown = 0;
        this.goal = BoatGoal.GO_TO_BOAT;
    }

    @Override
    public void stop() {
        this.following = null;
    }

    @Override
    public void tick() {
        boolean bl = MathHelper.abs(this.following.sidewaysSpeed) > 0.0F || MathHelper.abs(this.following.forwardSpeed) > 0.0F;
        float f = this.goal == BoatGoal.GO_IN_BOAT_DIRECTION ? (bl ? 0.17999999F : 0.0F) : 0.135F;
        this.mob.updateVelocity(this.mob.sidewaysSpeed, this.mob.verticalSpeed, this.mob.forwardSpeed, f);
        this.mob.move(MoverType.SELF, this.mob.velocityX, this.mob.velocityY, this.mob.velocityZ);
        if (--this.updatePathCooldown <= 0) {
            this.updatePathCooldown = 10;
            if (this.goal == BoatGoal.GO_TO_BOAT) {
                BlockPos blockPos = new BlockPos(this.following).offset(this.following.getHorizontalFacing().getOpposite());
                blockPos = blockPos.add(0, -1, 0);
                this.mob.getNavigation().moveTo(blockPos.getX(), blockPos.getY(), blockPos.getZ(), 1.0);
                if (this.mob.distanceTo(this.following) < 4.0F) {
                    this.updatePathCooldown = 0;
                    this.goal = BoatGoal.GO_IN_BOAT_DIRECTION;
                }
            } else if (this.goal == BoatGoal.GO_IN_BOAT_DIRECTION) {
                Direction direction = this.following.getMovementDirection();
                BlockPos blockPos2 = new BlockPos(this.following).offset(direction, 10);
                this.mob.getNavigation().moveTo(blockPos2.getX(), blockPos2.getY() - 1, blockPos2.getZ(), 1.0);
                if (this.mob.distanceTo(this.following) > 12.0F) {
                    this.updatePathCooldown = 0;
                    this.goal = BoatGoal.GO_TO_BOAT;
                }
            }
        }
    }
}

