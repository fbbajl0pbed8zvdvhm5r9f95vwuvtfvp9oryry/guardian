package net.minecraft.client.player;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;

@Environment(EnvType.CLIENT)
public class RemotePlayer extends AbstractClientPlayer {
    public RemotePlayer(ClientLevel clientLevel, GameProfile gameProfile) {
        super(clientLevel, gameProfile);
        this.maxUpStep = 1.0F;
        this.noPhysics = true;
    }

    /**
     * Checks if the entity is in range to render.
     */
    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double d = this.getBoundingBox().getSize() * 10.0;
        if (Double.isNaN(d)) {
            d = 1.0;
        }

        d *= 64.0 * getViewScale();
        return distance < d * d;
    }

    /**
     * Called when the entity is attacked.
     */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        return true;
    }

    /**
     * Called to update the entity's position/logic.
     */
    @Override
    public void tick() {
        super.tick();
        this.calculateEntityAnimation(this, false);
    }

    /**
     * Called every tick so the entity can update its state as required. For example, zombies and skeletons use this to react to sunlight and start to burn.
     */
    @Override
    public void aiStep() {
        if (this.lerpSteps > 0) {
            double d = this.getX() + (this.lerpX - this.getX()) / this.lerpSteps;
            double e = this.getY() + (this.lerpY - this.getY()) / this.lerpSteps;
            double f = this.getZ() + (this.lerpZ - this.getZ()) / this.lerpSteps;
            this.yRot = (float)(this.yRot + Mth.wrapDegrees(this.lerpYRot - this.yRot) / this.lerpSteps);
            this.xRot = (float)(this.xRot + (this.lerpXRot - this.xRot) / this.lerpSteps);
            this.lerpSteps--;
            this.setPos(d, e, f);
            this.setRot(this.yRot, this.xRot);
        }

        if (this.lerpHeadSteps > 0) {
            this.yHeadRot = (float)(this.yHeadRot + Mth.wrapDegrees(this.lyHeadRot - this.yHeadRot) / this.lerpHeadSteps);
            this.lerpHeadSteps--;
        }

        this.oBob = this.bob;
        this.updateSwingTime();
        float h;
        if (this.onGround && !this.isDeadOrDying()) {
            h = Math.min(0.1F, Mth.sqrt(getHorizontalDistanceSqr(this.getDeltaMovement())));
        } else {
            h = 0.0F;
        }

        if (!this.onGround && !this.isDeadOrDying()) {
            float j = (float)Math.atan(-this.getDeltaMovement().y * 0.2F) * 15.0F;
        } else {
            float i = 0.0F;
        }

        this.bob = this.bob + (h - this.bob) * 0.4F;
        this.level.getProfiler().push("push");
        this.pushEntities();
        this.level.getProfiler().pop();
    }

    @Override
    protected void updatePlayerPose() {
    }

    /**
     * Send a chat message to the CommandSender
     */
    @Override
    public void sendMessage(Component component, UUID senderUUID) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!minecraft.isBlocked(senderUUID)) {
            minecraft.gui.getChat().addMessage(component);
        }
    }
}

