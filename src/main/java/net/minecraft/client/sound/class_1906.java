package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_1906 implements Runnable {
    class_1906(SoundSystem var1) {
        this.field_8202 = var1;
    }

    @Override
    public void run() {
        SoundSystem.method_7102(this.field_8202, new class_1907(this.field_8202, null));
        SoundSystem.method_5986(this.field_8202, true);
        SoundSystem.method_7107(this.field_8202).setMasterVolume(SoundSystem.method_7101(this.field_8202).getSoundVolume(SoundCategory.MASTER));
        SoundSystem.method_7113().info(SoundSystem.method_7112(), "Sound engine started");
    }
}

