package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import paulscode.sound.SoundSystem;

@Environment(EnvType.CLIENT)
class SoundEngine__68627886 implements Runnable {
    SoundEngine__68627886(SoundEngine var1) {
        this.soundSystem = var1;
    }

    @Override
    public void run() {
        SoundEngine.m_33073311(this.soundSystem, new SoundSystem());
        SoundEngine.m_66450185(this.soundSystem, true);
    }
}

