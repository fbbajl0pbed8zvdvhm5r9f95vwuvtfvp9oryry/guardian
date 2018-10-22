package net.minecraft.client.sound;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_2906;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public interface SoundInstance {
    Identifier getIdentifier();

    @Nullable
    SoundContainerImpl method_12532(SoundManager soundManager);

    class_2906 method_12533();

    SoundCategory getCategory();

    boolean isRepeatable();

    boolean method_19604();

    int getRepeatDelay();

    float getVolume();

    float getPitch();

    float getX();

    float getY();

    float getZ();

    SoundInstance.AttenuationType getAttenuationType();

    default boolean method_19605() {
        return false;
    }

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

