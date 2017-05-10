package net.minecraft.entity.ai.goal;

import net.minecraft.block.FaceShape;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ai.pathing.AirPathNavigation;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.ai.pathing.PathBlockingType;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class FollowOwnerGoal extends Goal {
    private final TameableEntity pet;
    private LivingEntity owner;
    World world;
    private final double speed;
    private final PathNavigation navigation;
    private int updateTimer;
    float maxDistance;
    float minDistance;
    private float oldWaterWeight;

    public FollowOwnerGoal(TameableEntity tameableEntity, double d, float f, float g) {
        this.pet = tameableEntity;
        this.world = tameableEntity.world;
        this.speed = d;
        this.navigation = tameableEntity.getNavigation();
        this.minDistance = f;
        this.maxDistance = g;
        this.setControls(3);
        if (!(tameableEntity.getNavigation() instanceof GroundPathNavigation) && !(tameableEntity.getNavigation() instanceof AirPathNavigation)) {
            throw new IllegalArgumentException("Unsupported mob type for FollowOwnerGoal");
        }
    }

    @Override
    public boolean canStart() {
        LivingEntity livingEntity = this.pet.getOwner();
        if (livingEntity == null) {
            return false;
        }

        if (livingEntity instanceof PlayerEntity && ((PlayerEntity)livingEntity).isSpectator()) {
            return false;
        }

        if (this.pet.isSitting()) {
            return false;
        }

        if (this.pet.squaredDistanceTo(livingEntity) < this.minDistance * this.minDistance) {
            return false;
        }

        this.owner = livingEntity;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        return !this.navigation.isDone() && this.pet.squaredDistanceTo(this.owner) > this.maxDistance * this.maxDistance && !this.pet.isSitting();
    }

    @Override
    public void start() {
        this.updateTimer = 0;
        this.oldWaterWeight = this.pet.getPathfindingPenalty(PathBlockingType.WATER);
        this.pet.setPathfindingPenalty(PathBlockingType.WATER, 0.0F);
    }

    @Override
    public void stop() {
        this.owner = null;
        this.navigation.stop();
        this.pet.setPathfindingPenalty(PathBlockingType.WATER, this.oldWaterWeight);
    }

    protected boolean canTeleportTo(BlockPos blockPos) {
        BlockState blockState = this.world.getBlockState(blockPos);
        return blockState.getMaterial() == Material.AIR ? true : !blockState.isCube();
    }

    @Override
    public void tick() {
        this.pet.getLookControl().setLookatValues(this.owner, 10.0F, this.pet.getLookPitchSpeed());
        if (!this.pet.isSitting()) {
            if (--this.updateTimer <= 0) {
                this.updateTimer = 10;
                if (!this.navigation.moveTo(this.owner, this.speed)) {
                    if (!this.pet.isLeashed() && !this.pet.isRiding()) {
                        if (!(this.pet.squaredDistanceTo(this.owner) < 144.0)) {
                            int i = MathHelper.floor(this.owner.x) - 2;
                            int j = MathHelper.floor(this.owner.z) - 2;
                            int k = MathHelper.floor(this.owner.getShape().minY);

                            for (int l = 0; l <= 4; l++) {
                                for (int m = 0; m <= 4; m++) {
                                    if ((l < 1 || m < 1 || l > 3 || m > 3) && this.canTeleportTo(i, j, k, l, m)) {
                                        this.pet.setPositionAndAngles(i + l + 0.5F, k, j + m + 0.5F, this.pet.yaw, this.pet.pitch);
                                        this.navigation.stop();
                                        return;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    protected boolean canTeleportTo(int i, int j, int k, int l, int m) {
        BlockPos blockPos = new BlockPos(i + l, k - 1, j + m);
        BlockState blockState = this.world.getBlockState(blockPos);
        return blockState.getFaceShape(this.world, blockPos, Direction.DOWN) == FaceShape.SOLID
            && this.canTeleportTo(blockPos.up())
            && this.canTeleportTo(blockPos.up(2));
    }
}

