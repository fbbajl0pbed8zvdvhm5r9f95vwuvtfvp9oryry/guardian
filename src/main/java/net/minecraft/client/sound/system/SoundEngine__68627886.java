package net.minecraft.client.sound.system;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.SoundCategory;
import paulscode.sound.SoundSystemConfig;

@Environment(EnvType.CLIENT)
class SoundEngine__68627886 implements Runnable {
    SoundEngine__68627886(SoundEngine var1) {
        this.soundSystem = var1;
    }

    @Override
    public void run() {
        SoundSystemConfig.setLogger(new SoundEngine__68627886__62593984(this));
        SoundEngine.m_02188743(this.soundSystem, new SoundEngine__System(this.soundSystem, null));
        SoundEngine.m_66450185(this.soundSystem, true);
        SoundEngine.m_41781214(this.soundSystem).setMasterVolume(SoundEngine.m_95127775(this.soundSystem).getSoundCategoryVolume(SoundCategory.MASTER));
        SoundEngine.m_28082275().info(SoundEngine.m_97692425(), "Sound engine started");
    }
}

