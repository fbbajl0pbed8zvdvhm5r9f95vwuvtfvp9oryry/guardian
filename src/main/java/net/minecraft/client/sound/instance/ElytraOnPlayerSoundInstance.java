package net.minecraft.client.sound.instance;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ElytraOnPlayerSoundInstance extends AbstractTickableSoundInstance {
    private final LocalClientPlayerEntity player;
    private int ticks;

    public ElytraOnPlayerSoundInstance(LocalClientPlayerEntity localClientPlayerEntity) {
        super(SoundEvents.ITEM_ELYTRA_FLYING, SoundCategory.PLAYERS);
        this.player = localClientPlayerEntity;
        this.looping = true;
        this.period = 0;
        this.volume = 0.1F;
    }

    @Override
    public void tick() {
        this.ticks++;
        if (!this.player.removed && (this.ticks <= 20 || this.player.isFallFlying())) {
            this.x = (float)this.player.x;
            this.y = (float)this.player.y;
            this.z = (float)this.player.z;
            float f = MathHelper.sqrt(
                this.player.velocityX * this.player.velocityX + this.player.velocityZ * this.player.velocityZ + this.player.velocityY * this.player.velocityY
            );
            float g = f / 2.0F;
            if (f >= 0.01) {
                this.volume = MathHelper.clamp(g * g, 0.0F, 1.0F);
            } else {
                this.volume = 0.0F;
            }

            if (this.ticks < 20) {
                this.volume = 0.0F;
            } else if (this.ticks < 40) {
                this.volume = (float)(this.volume * ((this.ticks - 20) / 20.0));
            }

            float h = 0.8F;
            if (this.volume > 0.8F) {
                this.pitch = 1.0F + (this.volume - 0.8F);
            } else {
                this.pitch = 1.0F;
            }
        } else {
            this.done = true;
        }
    }
}

