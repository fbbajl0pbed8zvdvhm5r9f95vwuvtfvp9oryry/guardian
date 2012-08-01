package net.minecraft.entity.ai.goal;

import net.minecraft.entity.mob.PathFinderMobEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public class TemptGoal extends Goal {
    private PathFinderMobEntity mob;
    private float speed;
    private double targetX;
    private double targetY;
    private double targetZ;
    private double targetPitch;
    private double targetYaw;
    private PlayerEntity player;
    private int delay = 0;
    private boolean active;
    private int temptItem;
    private boolean scaredByMovement;
    private boolean inWater;

    public TemptGoal(PathFinderMobEntity var1, float var2, int var3, boolean var4) {
        this.mob = var1;
        this.speed = var2;
        this.temptItem = var3;
        this.scaredByMovement = var4;
        this.setControls(3);
    }

    @Override
    public boolean canStart() {
        if (this.delay > 0) {
            this.delay--;
            return false;
        }

        this.player = this.mob.world.getNearestPlayer(this.mob, 10.0);
        if (this.player == null) {
            return false;
        }

        ItemStack var1 = this.player.getItemInHand();
        return var1 == null ? false : var1.id == this.temptItem;
    }

    @Override
    public boolean shouldContinue() {
        if (this.scaredByMovement) {
            if (this.mob.squaredDistanceTo(this.player) < 36.0) {
                if (this.player.squaredDistanceTo(this.targetX, this.targetY, this.targetZ) > 0.010000000000000002) {
                    return false;
                }

                if (Math.abs(this.player.pitch - this.targetPitch) > 5.0 || Math.abs(this.player.yaw - this.targetYaw) > 5.0) {
                    return false;
                }
            } else {
                this.targetX = this.player.x;
                this.targetY = this.player.y;
                this.targetZ = this.player.z;
            }

            this.targetPitch = this.player.pitch;
            this.targetYaw = this.player.yaw;
        }

        return this.canStart();
    }

    @Override
    public void start() {
        this.targetX = this.player.x;
        this.targetY = this.player.y;
        this.targetZ = this.player.z;
        this.active = true;
        this.inWater = this.mob.getPathNavigation().canFloat();
        this.mob.getPathNavigation().setCanFloat(false);
    }

    @Override
    public void stop() {
        this.player = null;
        this.mob.getPathNavigation().stop();
        this.delay = 100;
        this.active = false;
        this.mob.getPathNavigation().setCanFloat(this.inWater);
    }

    @Override
    public void tick() {
        this.mob.getLookControl().setLookatValues(this.player, 30.0F, this.mob.verticleLookSpeed());
        if (this.mob.squaredDistanceTo(this.player) < 6.25) {
            this.mob.getPathNavigation().stop();
        } else {
            this.mob.getPathNavigation().moveTo(this.player, this.speed);
        }
    }

    public boolean isActive() {
        return this.active;
    }
}

