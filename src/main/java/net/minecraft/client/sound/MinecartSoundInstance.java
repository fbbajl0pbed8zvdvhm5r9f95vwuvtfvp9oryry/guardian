package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.living.player.InputClientPlayerEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class MinecartSoundInstance implements Tickable {
    private final SoundEngine soundSystem;
    private final MinecartEntity minecart;
    private final InputClientPlayerEntity player;
    private boolean playerIsRidingMinecart = false;
    private boolean minecartIsRemoved = false;
    private boolean minecartIsMoving = false;
    private boolean stopped = false;
    private float pitch = 0.0F;
    private float volumeOutside = 0.0F;
    private float volumeInside = 0.0F;
    private double minecartVelocity = 0.0;

    public MinecartSoundInstance(SoundEngine var1, MinecartEntity var2, InputClientPlayerEntity var3) {
        this.soundSystem = var1;
        this.minecart = var2;
        this.player = var3;
    }

    @Override
    public void tick() {
        boolean var1 = false;
        boolean var2 = this.playerIsRidingMinecart;
        boolean var3 = this.minecartIsRemoved;
        boolean var4 = this.minecartIsMoving;
        float var5 = this.volumeOutside;
        float var6 = this.pitch;
        float var7 = this.volumeInside;
        double var8 = this.minecartVelocity;
        this.playerIsRidingMinecart = this.player != null && this.minecart.rider == this.player;
        this.minecartIsRemoved = this.minecart.removed;
        this.minecartVelocity = MathHelper.sqrt(this.minecart.velocityX * this.minecart.velocityX + this.minecart.velocityZ * this.minecart.velocityZ);
        this.minecartIsMoving = this.minecartVelocity >= 0.01;
        if (var2 && !this.playerIsRidingMinecart) {
            this.soundSystem.stop(this.player);
        }

        if (this.minecartIsRemoved || !this.stopped && this.volumeOutside == 0.0F && this.volumeInside == 0.0F) {
            if (!var3) {
                this.soundSystem.stop(this.minecart);
                if (var2 || this.playerIsRidingMinecart) {
                    this.soundSystem.stop(this.player);
                }
            }

            this.stopped = true;
            if (this.minecartIsRemoved) {
                return;
            }
        }

        if (!this.soundSystem.isPlaying(this.minecart) && this.volumeOutside > 0.0F) {
            this.soundSystem.play("minecart.base", this.minecart, this.volumeOutside, this.pitch, false);
            this.stopped = false;
            var1 = true;
        }

        if (this.playerIsRidingMinecart && !this.soundSystem.isPlaying(this.player) && this.volumeInside > 0.0F) {
            this.soundSystem.play("minecart.inside", this.player, this.volumeInside, 1.0F, true);
            this.stopped = false;
            var1 = true;
        }

        if (this.minecartIsMoving) {
            if (this.pitch < 1.0F) {
                this.pitch += 0.0025F;
            }

            if (this.pitch > 1.0F) {
                this.pitch = 1.0F;
            }

            float var10 = MathHelper.clamp((float)this.minecartVelocity, 0.0F, 4.0F) / 4.0F;
            this.volumeInside = 0.0F + var10 * 0.75F;
            var10 = MathHelper.clamp(var10 * 2.0F, 0.0F, 1.0F);
            this.volumeOutside = 0.0F + var10 * 0.7F;
        } else if (var4) {
            this.volumeOutside = 0.0F;
            this.pitch = 0.0F;
            this.volumeInside = 0.0F;
        }

        if (!this.stopped) {
            if (this.pitch != var6) {
                this.soundSystem.setPitch(this.minecart, this.pitch);
            }

            if (this.volumeOutside != var5) {
                this.soundSystem.setVolume(this.minecart, this.volumeOutside);
            }

            if (this.volumeInside != var7) {
                this.soundSystem.setVolume(this.player, this.volumeInside);
            }
        }

        if (!var1 && (this.volumeOutside > 0.0F || this.volumeInside > 0.0F)) {
            this.soundSystem.updatePositionAndVelocity(this.minecart);
            if (this.playerIsRidingMinecart) {
                this.soundSystem.updatePositionAndVelocity(this.player, this.minecart);
            }
        } else {
            if (this.soundSystem.isPlaying(this.minecart)) {
                this.soundSystem.stop(this.minecart);
            }

            if (this.playerIsRidingMinecart && this.soundSystem.isPlaying(this.player)) {
                this.soundSystem.stop(this.player);
            }
        }
    }
}

