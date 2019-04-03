package net.minecraft.client.entity.living.player;

import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class RemoteClientPlayerEntity extends ClientPlayerEntity {
    public RemoteClientPlayerEntity(ClientWorld clientWorld, GameProfile gameProfile) {
        super(clientWorld, gameProfile);
        this.stepHeight = 1.0F;
        this.noClip = true;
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
    public void tick() {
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
            this.yaw = (float)(this.yaw + MathHelper.wrapDegrees(this.lerpYaw - this.yaw) / this.lerpSteps);
            this.pitch = (float)(this.pitch + (this.lerpPitch - this.pitch) / this.lerpSteps);
            this.lerpSteps--;
            this.setPosition(d, e, f);
            this.setRotation(this.yaw, this.pitch);
        }

        if (this.f_50629512 > 0) {
            this.headYaw = (float)(this.headYaw + MathHelper.wrapDegrees(this.f_37357557 - this.headYaw) / this.f_50629512);
            this.f_50629512--;
        }

        this.lastBob = this.bob;
        this.updateArmSwing();
        float h;
        if (this.onGround && !(this.getHealth() <= 0.0F)) {
            h = Math.min(0.1F, MathHelper.sqrt(m_23572928(this.m_94091929())));
        } else {
            h = 0.0F;
        }

        float j;
        if (!this.onGround && !(this.getHealth() <= 0.0F)) {
            j = (float)Math.atan(-this.m_94091929().y * 0.2F) * 15.0F;
        } else {
            j = 0.0F;
        }

        this.bob = this.bob + (h - this.bob) * 0.4F;
        this.tilt = this.tilt + (j - this.tilt) * 0.8F;
        this.world.m_29372137().push("push");
        this.pushAwayCollidingEntities();
        this.world.m_29372137().pop();
    }

    @Override
    public void sendMessage(Text text) {
        Minecraft.getInstance().gui.getChat().addMessage(text);
    }

    @Override
    protected void updatePlayerPose() {
    }
}

