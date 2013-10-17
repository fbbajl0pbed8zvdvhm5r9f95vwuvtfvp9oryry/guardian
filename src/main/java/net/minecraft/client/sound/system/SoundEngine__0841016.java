package net.minecraft.client.sound.system;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class SoundEngine__0841016 implements Runnable {
    SoundEngine__0841016(SoundEngine var1) {
        this.soundSystem = var1;
    }

    @Override
    public void run() {
        SoundEngine.m_4360244(this.soundSystem, new SoundEngine__System(this.soundSystem, null));
        SoundEngine.m_6464814(this.soundSystem, true);
    }
}

