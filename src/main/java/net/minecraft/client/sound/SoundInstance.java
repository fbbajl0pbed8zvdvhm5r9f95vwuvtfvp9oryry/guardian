package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public interface SoundInstance {
    Identifier getIdentifier();

    boolean isRepeatable();

    int getRepeatDelay();

    float getVolume();

    float getPitch();

    float getX();

    float getY();

    float getZ();

    SoundInstance.AttenuationType getAttenuationType();

    @Environment(EnvType.CLIENT)
    enum AttenuationType {
        NONE(0),
        LINEAR(2);

        private final int integer;

        AttenuationType(int i) {
            this.integer = i;
        }

        public int getInteger() {
            return this.integer;
        }
    }
}

