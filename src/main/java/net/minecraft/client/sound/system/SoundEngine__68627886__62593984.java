package net.minecraft.client.sound.system;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import paulscode.sound.SoundSystemLogger;

@Environment(EnvType.CLIENT)
class SoundEngine__68627886__62593984 extends SoundSystemLogger {
    SoundEngine__68627886__62593984(SoundEngine__68627886 var1) {
        this.f_76692748 = var1;
    }

    @Override
    public void message(String var1, int var2) {
        if (!var1.isEmpty()) {
            SoundEngine.m_28082275().info(var1);
        }
    }

    @Override
    public void importantMessage(String var1, int var2) {
        if (!var1.isEmpty()) {
            SoundEngine.m_28082275().warn(var1);
        }
    }

    @Override
    public void errorMessage(String var1, String var2, int var3) {
        if (!var2.isEmpty()) {
            SoundEngine.m_28082275().error("Error in class '" + var1 + "'");
            SoundEngine.m_28082275().error(var2);
        }
    }
}

