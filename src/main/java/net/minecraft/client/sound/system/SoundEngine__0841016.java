package net.minecraft.client.sound.system;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.SoundCategory;
import paulscode.sound.SoundSystemConfig;

@Environment(EnvType.CLIENT)
class SoundEngine__0841016 implements Runnable {
    SoundEngine__0841016(SoundEngine var1) {
        this.soundSystem = var1;
    }

    @Override
    public void run() {
        SoundSystemConfig.setLogger(new SoundEngine__68627886__7119818(this));
        SoundEngine.m_4360244(this.soundSystem, new SoundEngine__System(this.soundSystem, null));
        SoundEngine.m_6464814(this.soundSystem, true);
        SoundEngine.m_7376284(this.soundSystem).setMasterVolume(SoundEngine.m_1983122(this.soundSystem).getSoundCategoryVolume(SoundCategory.MASTER));
        SoundEngine.m_3632552().info(SoundEngine.m_3552848(), "Sound engine started");
    }
}

