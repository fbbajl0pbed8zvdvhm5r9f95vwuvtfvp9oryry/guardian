package net.minecraft.client.Minecraft$net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft__OS;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class Minecraft__7 {
    static {
        try {
            f_7831269[Minecraft__OS.LINUX.ordinal()] = 1;
        } catch (NoSuchFieldError var4) {
        }

        try {
            f_7831269[Minecraft__OS.SOLARIS.ordinal()] = 2;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_7831269[Minecraft__OS.WINDOWS.ordinal()] = 3;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_7831269[Minecraft__OS.MACOS.ordinal()] = 4;
        } catch (NoSuchFieldError var1) {
        }
    }
}

