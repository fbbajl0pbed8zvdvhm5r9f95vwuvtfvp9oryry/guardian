package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.SoundSystem;
import paulscode.sound.SoundSystemLogger;

@Environment(EnvType.CLIENT)
class class_4851 extends SoundSystemLogger {
    class_4851(class_4850 var1) {
        this.field_11345 = var1;
    }

    @Override
    public void message(String var1, int var2) {
        if (!var1.isEmpty()) {
            SoundSystem.method_7113().info(var1);
        }
    }

    @Override
    public void importantMessage(String var1, int var2) {
        if (!var1.isEmpty()) {
            SoundSystem.method_7113().warn(var1);
        }
    }

    @Override
    public void errorMessage(String var1, String var2, int var3) {
        if (!var2.isEmpty()) {
            SoundSystem.method_7113().error("Error in class '" + var1 + "'");
            SoundSystem.method_7113().error(var2);
        }
    }
}

