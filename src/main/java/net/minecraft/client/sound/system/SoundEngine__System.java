package net.minecraft.client.sound.system;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import paulscode.sound.SoundSystem;
import paulscode.sound.SoundSystemConfig;
import paulscode.sound.Source;

@Environment(EnvType.CLIENT)
class SoundEngine__System extends SoundSystem {
    private SoundEngine__System(SoundEngine var1) {
        this.soundSystem = var1;
    }

    @Override
    public boolean playing(String var1) {
        synchronized (SoundSystemConfig.THREAD_SYNC) {
            if (this.soundLibrary == null) {
                return false;
            }

            Source var3 = this.soundLibrary.getSources().get(var1);
            return var3 == null ? false : var3.playing() || var3.paused() || var3.toStream || var3.toPlay;
        }
    }
}

