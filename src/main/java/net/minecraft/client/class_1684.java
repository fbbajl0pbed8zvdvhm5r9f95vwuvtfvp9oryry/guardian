package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.SoundSystem;

@Environment(EnvType.CLIENT)
class class_1684 implements Runnable {
    class_1684(SoundSystem var1) {
        this.field_6678 = var1;
    }

    @Override
    public void run() {
        SoundSystem.method_5985(this.field_6678, new paulscode.sound.SoundSystem());
        SoundSystem.method_5986(this.field_6678, true);
    }
}

