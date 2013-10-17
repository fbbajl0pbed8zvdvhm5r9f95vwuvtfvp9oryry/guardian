package net.minecraft.client.sound.system;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class SoundEngine__68627886 implements Runnable {
    SoundEngine__68627886(SoundEngine var1) {
        this.soundSystem = var1;
    }

    @Override
    public void run() {
        SoundEngine.m_02188743(this.soundSystem, new SoundEngine__System(this.soundSystem, null));
        SoundEngine.m_66450185(this.soundSystem, true);
    }
}

