package net.minecraft.entity.ai.goal;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

public class PlayerControlGoal extends Goal {
    private final MobEntity mob;
    private final float maxVelocity;
    private float speed = 0.0F;

    public PlayerControlGoal(MobEntity var1, float var2) {
        this.mob = var1;
        this.maxVelocity = var2;
        this.setControls(7);
    }

    @Override
    public void start() {
        this.speed = 0.0F;
    }

    @Override
    public boolean canStart() {
        return this.mob.isAlive() && this.mob.rider != null && this.mob.rider instanceof PlayerEntity && this.mob.isLuredByCarrotOnStick();
    }

    @Override
    public void tick() {
        PlayerEntity var1 = (PlayerEntity)this.mob.rider;
        float var2 = MathHelper.wrapDegrees(var1.yaw - this.mob.yaw) * 0.5F;
        if (var2 > 5.0F) {
            var2 = 5.0F;
        }

        if (var2 < -5.0F) {
            var2 = -5.0F;
        }

        this.mob.yaw = MathHelper.wrapDegrees(this.mob.yaw + var2);
        if (this.speed < this.maxVelocity) {
            this.speed = this.speed + (this.maxVelocity - this.speed) * 0.01F;
        }

        if (this.speed > this.maxVelocity) {
            this.speed = this.maxVelocity;
        }

        this.mob.moveRelative(0.0F, this.speed);
    }
}

