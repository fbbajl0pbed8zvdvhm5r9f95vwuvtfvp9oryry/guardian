package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.instance.SoundInstance;

@Environment(EnvType.CLIENT)
public interface SoundEventListener {
    void onPlaySound(SoundInstance soundInstance, SoundPool soundPool);
}

