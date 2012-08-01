package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
public class Minecraft__47397631 {
    static {
        try {
            f_42587729[Minecraft__OS.LINUX.ordinal()] = 1;
        } catch (NoSuchFieldError var4) {
        }

        try {
            f_42587729[Minecraft__OS.SOLARIS.ordinal()] = 2;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_42587729[Minecraft__OS.WINDOWS.ordinal()] = 3;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_42587729[Minecraft__OS.MACOS.ordinal()] = 4;
        } catch (NoSuchFieldError var1) {
        }
    }
}

