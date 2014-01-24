package net.minecraft.client.sound.instance;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;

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

    SoundInstance__Attenuation getAttenuationType();
}

