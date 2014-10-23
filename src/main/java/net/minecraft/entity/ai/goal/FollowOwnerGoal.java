package net.minecraft.entity.ai.goal;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class FollowOwnerGoal extends Goal {
    private TameableEntity pet;
    private LivingEntity owner;
    World world;
    private double speed;
    private PathNavigation navigation;
    private int updateTimer;
    float maxDistance;
    float minDistance;
    private boolean isInWater;

    public FollowOwnerGoal(TameableEntity var1, double var2, float var4, float var5) {
        this.pet = var1;
        this.world = var1.world;
        this.speed = var2;
        this.navigation = var1.getNavigation();
        this.minDistance = var4;
        this.maxDistance = var5;
        this.setControls(3);
        if (!(var1.getNavigation() instanceof GroundPathNavigation)) {
            throw new IllegalArgumentException("Unsupported mob type for FollowOwnerGoal");
        }
    }

    @Override
    public boolean canStart() {
        LivingEntity var1 = this.pet.getOwner();
        if (var1 == null) {
            return false;
        }

        if (this.pet.isSitting()) {
            return false;
        }

        if (this.pet.squaredDistanceTo(var1) < this.minDistance * this.minDistance) {
            return false;
        }

        this.owner = var1;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        return !this.navigation.isDone() && this.pet.squaredDistanceTo(this.owner) > this.maxDistance * this.maxDistance && !this.pet.isSitting();
    }

    @Override
    public void start() {
        this.updateTimer = 0;
        this.isInWater = ((GroundPathNavigation)this.pet.getNavigation()).canSwim();
        ((GroundPathNavigation)this.pet.getNavigation()).setCanSwim(false);
    }

    @Override
    public void stop() {
        this.owner = null;
        this.navigation.stop();
        ((GroundPathNavigation)this.pet.getNavigation()).setCanSwim(true);
    }

    private boolean canTeleportTo(BlockPos var1) {
        BlockState var2 = this.world.getBlockState(var1);
        Block var3 = var2.getBlock();
        return var3 == Blocks.AIR ? true : !var3.isCube();
    }

    @Override
    public void tick() {
        this.pet.getLookControl().setLookatValues(this.owner, 10.0F, this.pet.getLookPitchSpeed());
        if (!this.pet.isSitting()) {
            if (--this.updateTimer <= 0) {
                this.updateTimer = 10;
                if (!this.navigation.moveTo(this.owner, this.speed)) {
                    if (!this.pet.isLeashed()) {
                        if (!(this.pet.squaredDistanceTo(this.owner) < 144.0)) {
                            int var1 = MathHelper.floor(this.owner.x) - 2;
                            int var2 = MathHelper.floor(this.owner.z) - 2;
                            int var3 = MathHelper.floor(this.owner.getShape().minY);

                            for (int var4 = 0; var4 <= 4; var4++) {
                                for (int var5 = 0; var5 <= 4; var5++) {
                                    if ((var4 < 1 || var5 < 1 || var4 > 3 || var5 > 3)
                                        && World.hasSolidTop(this.world, new BlockPos(var1 + var4, var3 - 1, var2 + var5))
                                        && this.canTeleportTo(new BlockPos(var1 + var4, var3, var2 + var5))
                                        && this.canTeleportTo(new BlockPos(var1 + var4, var3 + 1, var2 + var5))) {
                                        this.pet.setPositionAndAngles(var1 + var4 + 0.5F, var3, var2 + var5 + 0.5F, this.pet.yaw, this.pet.pitch);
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
}

