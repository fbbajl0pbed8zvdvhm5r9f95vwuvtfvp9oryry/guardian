package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import paulscode.sound.SoundSystemConfig;
import paulscode.sound.Source;

@Environment(EnvType.CLIENT)
class class_1907 extends paulscode.sound.SoundSystem {
    private class_1907(SoundSystem var1) {
        this.field_8205 = var1;
    }

    @Override
    public boolean playing(String var1) {
        synchronized (SoundSystemConfig.THREAD_SYNC) {
            if (this.soundLibrary == null) {
                return false;
            }

            Source var3 = this.soundLibrary.getSources().get(var1);
            return var3 == null ? false : var3.playing() || var3.paused() || var3.preLoad;
        }
    }
}

