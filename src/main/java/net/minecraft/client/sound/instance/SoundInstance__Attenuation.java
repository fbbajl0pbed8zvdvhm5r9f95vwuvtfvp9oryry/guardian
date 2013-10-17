package net.minecraft.client.sound.instance;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum SoundInstance__Attenuation {
    NONE(0),
    LINEAR(2);

    private final int attenuation;

    SoundInstance__Attenuation(int var3) {
        this.attenuation = var3;
    }

    public int get() {
        return this.attenuation;
    }
}

