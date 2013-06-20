package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import paulscode.sound.SoundSystem;

@Environment(EnvType.CLIENT)
class SoundEngine__0841016 implements Runnable {
    SoundEngine__0841016(SoundEngine var1) {
        this.soundSystem = var1;
    }

    @Override
    public void run() {
        SoundEngine.m_6695760(this.soundSystem, new SoundSystem());
        SoundEngine.m_6464814(this.soundSystem, true);
    }
}

