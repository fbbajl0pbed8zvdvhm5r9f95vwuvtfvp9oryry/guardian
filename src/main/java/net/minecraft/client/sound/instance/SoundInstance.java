package net.minecraft.client.sound.instance;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.Sound;
import net.minecraft.client.sound.SoundPool;
import net.minecraft.client.sound.system.SoundManager;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundCategory;

@Environment(EnvType.CLIENT)
public interface SoundInstance {
    Identifier getLocation();

    @Nullable
    SoundPool resolve(SoundManager soundManager);

    Sound getSound();

    SoundCategory getCategory();

    boolean isLooping();

    boolean isRelative();

    int getPeriod();

    float getVolume();

    float getPitch();

    float getX();

    float getY();

    float getZ();

    SoundInstance.Attenuation getAttenuationType();

    default boolean canStartSilent() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    enum Attenuation {
        NONE(0),
        LINEAR(2);

        private final int attenuation;

        Attenuation(int i) {
            this.attenuation = i;
        }

        public int get() {
            return this.attenuation;
        }
    }
}

