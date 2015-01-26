package net.minecraft.client.sound.instance;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public interface SoundInstance {
    Identifier getLocation();

    boolean isLooping();

    int getPeriod();

    float getVolume();

    float getPitch();

    float getX();

    float getY();

    float getZ();

    SoundInstance.Attenuation getAttenuationType();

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

