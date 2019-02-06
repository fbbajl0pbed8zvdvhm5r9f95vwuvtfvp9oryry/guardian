package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.system.SoundEngine;

@Environment(EnvType.CLIENT)
public interface SoundContainer<T> {
    int getWeight();

    T get();

    void m_01898177(SoundEngine soundEngine);
}

