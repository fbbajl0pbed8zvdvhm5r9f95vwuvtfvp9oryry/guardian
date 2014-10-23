package net.minecraft.entity.ai.goal;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.ai.pathing.MobNavigation;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class FollowOwnerGoal extends Goal {
    private TameableEntity tameable;
    private LivingEntity owner;
    World world;
    private double speed;
    private EntityNavigation navigation;
    private int updateCountdownTicks;
    float maxDistance;
    float minDistance;
    private boolean field_3500;

    public FollowOwnerGoal(TameableEntity var1, double var2, float var4, float var5) {
        this.tameable = var1;
        this.world = var1.world;
        this.speed = var2;
        this.navigation = var1.getNavigation();
        this.minDistance = var4;
        this.maxDistance = var5;
        this.setCategoryBits(3);
        if (!(var1.getNavigation() instanceof MobNavigation)) {
            throw new IllegalArgumentException("Unsupported mob type for FollowOwnerGoal");
        }
    }

    @Override
    public boolean canStart() {
        LivingEntity var1 = this.tameable.getOwner();
        if (var1 == null) {
            return false;
        }

        if (this.tameable.isSitting()) {
            return false;
        }

        if (this.tameable.squaredDistanceTo(var1) < this.minDistance * this.minDistance) {
            return false;
        }

        this.owner = var1;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        return !this.navigation.isIdle() && this.tameable.squaredDistanceTo(this.owner) > this.maxDistance * this.maxDistance && !this.tameable.isSitting();
    }

    @Override
    public void start() {
        this.updateCountdownTicks = 0;
        this.field_3500 = ((MobNavigation)this.tameable.getNavigation()).method_11032();
        ((MobNavigation)this.tameable.getNavigation()).method_11027(false);
    }

    @Override
    public void stop() {
        this.owner = null;
        this.navigation.stop();
        ((MobNavigation)this.tameable.getNavigation()).method_11027(true);
    }

    private boolean canTeleportTo(BlockPos var1) {
        BlockState var2 = this.world.getBlockState(var1);
        Block var3 = var2.getBlock();
        return var3 == Blocks.AIR ? true : !var3.renderAsNormalBlock();
    }

    @Override
    public void tick() {
        this.tameable.getLookControl().lookAt(this.owner, 10.0F, this.tameable.getLookPitchSpeed());
        if (!this.tameable.isSitting()) {
            if (--this.updateCountdownTicks <= 0) {
                this.updateCountdownTicks = 10;
                if (!this.navigation.startMovingTo(this.owner, this.speed)) {
                    if (!this.tameable.isLeashed()) {
                        if (!(this.tameable.squaredDistanceTo(this.owner) < 144.0)) {
                            int var1 = MathHelper.floor(this.owner.x) - 2;
                            int var2 = MathHelper.floor(this.owner.z) - 2;
                            int var3 = MathHelper.floor(this.owner.getBoundingBox().minY);

                            for (int var4 = 0; var4 <= 4; var4++) {
                                for (int var5 = 0; var5 <= 4; var5++) {
                                    if ((var4 < 1 || var5 < 1 || var4 > 3 || var5 > 3)
                                        && World.isOpaque(this.world, new BlockPos(var1 + var4, var3 - 1, var2 + var5))
                                        && this.canTeleportTo(new BlockPos(var1 + var4, var3, var2 + var5))
                                        && this.canTeleportTo(new BlockPos(var1 + var4, var3 + 1, var2 + var5))) {
                                        this.tameable
                                            .refreshPositionAndAngles(var1 + var4 + 0.5F, var3, var2 + var5 + 0.5F, this.tameable.yaw, this.tameable.pitch);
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

