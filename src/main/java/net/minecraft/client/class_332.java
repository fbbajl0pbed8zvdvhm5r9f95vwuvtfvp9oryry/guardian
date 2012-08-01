package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.OperatingSystem;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
public class class_332 {
    static {
        try {
            field_915[OperatingSystem.LINUX.ordinal()] = 1;
        } catch (NoSuchFieldError var4) {
        }

        try {
            field_915[OperatingSystem.SOLARIS.ordinal()] = 2;
        } catch (NoSuchFieldError var3) {
        }

        try {
            field_915[OperatingSystem.WINDOWS.ordinal()] = 3;
        } catch (NoSuchFieldError var2) {
        }

        try {
            field_915[OperatingSystem.MACOS.ordinal()] = 4;
        } catch (NoSuchFieldError var1) {
        }
    }
}

