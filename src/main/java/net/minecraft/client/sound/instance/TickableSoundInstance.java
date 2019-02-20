package net.minecraft.client.sound.instance;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface TickableSoundInstance extends SoundInstance {
    boolean isStopped();

    void m_65302345();
}

