package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.sound.instance.AbstractTickableSoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

@Environment(EnvType.CLIENT)
public class AmbientSoundLoops {
    @Environment(EnvType.CLIENT)
    public static class MusicLoop extends AbstractTickableSoundInstance {
        private final LocalClientPlayerEntity player;

        protected MusicLoop(LocalClientPlayerEntity localClientPlayerEntity, SoundEvent soundEvent) {
            super(soundEvent, SoundCategory.AMBIENT);
            this.player = localClientPlayerEntity;
            this.looping = false;
            this.period = 0;
            this.pitch = 1.0F;
            this.f_81250317 = true;
        }

        @Override
        public void m_65302345() {
            if (!this.player.removed && this.player.isSubmergedInWater()) {
                this.x = (float)this.player.x;
                this.y = (float)this.player.y;
                this.z = (float)this.player.z;
            } else {
                this.done = true;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Underwater extends AbstractTickableSoundInstance {
        private final LocalClientPlayerEntity player;
        private int transitionTimer;

        public Underwater(LocalClientPlayerEntity localClientPlayerEntity) {
            super(SoundEvents.AMBIANT_UNDERWATER_LOOP, SoundCategory.AMBIENT);
            this.player = localClientPlayerEntity;
            this.looping = true;
            this.period = 0;
            this.pitch = 1.0F;
            this.f_81250317 = true;
        }

        @Override
        public void m_65302345() {
            if (!this.player.removed && this.transitionTimer >= 0) {
                this.x = (float)this.player.x;
                this.y = (float)this.player.y;
                this.z = (float)this.player.z;
                if (this.player.isSubmergedInWater()) {
                    this.transitionTimer++;
                } else {
                    this.transitionTimer -= 2;
                }

                this.transitionTimer = Math.min(this.transitionTimer, 40);
                this.pitch = Math.max(0.0F, Math.min(this.transitionTimer / 40.0F, 1.0F));
            } else {
                this.done = true;
            }
        }
    }
}

