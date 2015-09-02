package net.minecraft.client.entity.living.player;

import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class RemoteClientPlayerEntity extends ClientPlayerEntity {
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private double lerpYaw;
    private double lerpPitch;

    public RemoteClientPlayerEntity(World world, GameProfile gameProfile) {
        super(world, gameProfile);
        this.stepHeight = 0.0F;
        this.noClip = true;
        this.sleepingCameraOffsetY = 0.25F;
    }

    @Override
    public boolean shouldRender(double d) {
        double e = this.getShape().getAverageSideLength() * 10.0;
        if (Double.isNaN(e)) {
            e = 1.0;
        }

        e *= 64.0 * getViewDistanceScaling();
        return d < e * e;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        return true;
    }

    @Override
    public void lerpPositionAndAngles(double d, double e, double f, float g, float h, int i, boolean bl) {
        this.lerpX = d;
        this.lerpY = e;
        this.lerpZ = f;
        this.lerpYaw = g;
        this.lerpPitch = h;
        this.lerpSteps = i;
    }

    @Override
    public void tick() {
        this.sleepingCameraOffsetY = 0.0F;
        super.tick();
        this.lastWalkAnimationSpeed = this.walkAnimationSpeed;
        double d = this.x - this.lastX;
        double e = this.z - this.lastZ;
        float f = MathHelper.sqrt(d * d + e * e) * 4.0F;
        if (f > 1.0F) {
            f = 1.0F;
        }

        this.walkAnimationSpeed = this.walkAnimationSpeed + (f - this.walkAnimationSpeed) * 0.4F;
        this.walkAnimationProgress = this.walkAnimationProgress + this.walkAnimationSpeed;
    }

    @Override
    public void mobTick() {
        if (this.lerpSteps > 0) {
            double d = this.x + (this.lerpX - this.x) / this.lerpSteps;
            double e = this.y + (this.lerpY - this.y) / this.lerpSteps;
            double f = this.z + (this.lerpZ - this.z) / this.lerpSteps;
            double g = this.lerpYaw - this.yaw;

            while (g < -180.0) {
                g += 360.0;
            }

            while (g >= 180.0) {
                g -= 360.0;
            }

            this.yaw = (float)(this.yaw + g / this.lerpSteps);
            this.pitch = (float)(this.pitch + (this.lerpPitch - this.pitch) / this.lerpSteps);
            this.lerpSteps--;
            this.setPosition(d, e, f);
            this.setRotation(this.yaw, this.pitch);
        }

        this.lastBob = this.bob;
        this.updateArmSwing();
        float h = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        float i = (float)Math.atan(-this.velocityY * 0.2F) * 15.0F;
        if (h > 0.1F) {
            h = 0.1F;
        }

        if (!this.onGround || this.getHealth() <= 0.0F) {
            h = 0.0F;
        }

        if (this.onGround || this.getHealth() <= 0.0F) {
            i = 0.0F;
        }

        this.bob = this.bob + (h - this.bob) * 0.4F;
        this.tilt = this.tilt + (i - this.tilt) * 0.8F;
        this.world.profiler.push("push");
        this.pushAwayCollidingEntities();
        this.world.profiler.pop();
    }

    @Override
    public void sendMessage(Text text) {
        Minecraft.getInstance().gui.getChat().addMessage(text);
    }

    @Override
    public boolean canUseCommand(int i, String string) {
        return false;
    }

    @Override
    public BlockPos getCommandSourceBlockPos() {
        return new BlockPos(this.x + 0.5, this.y + 0.5, this.z + 0.5);
    }
}

