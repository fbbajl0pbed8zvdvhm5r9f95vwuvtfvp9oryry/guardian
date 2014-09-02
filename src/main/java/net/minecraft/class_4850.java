package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.client.sound.class_1907;
import paulscode.sound.SoundSystemConfig;

@Environment(EnvType.CLIENT)
class class_4850 implements Runnable {
    class_4850(SoundSystem var1) {
        this.field_8202 = var1;
    }

    @Override
    public void run() {
        SoundSystemConfig.setLogger(new class_4851(this));
        SoundSystem.method_7102(this.field_8202, new class_1907(this.field_8202, null));
        SoundSystem.method_5986(this.field_8202, true);
        SoundSystem.method_7107(this.field_8202).setMasterVolume(SoundSystem.method_7101(this.field_8202).getSoundVolume(SoundCategory.MASTER));
        SoundSystem.method_7113().info(SoundSystem.method_7112(), "Sound engine started");
    }
}

