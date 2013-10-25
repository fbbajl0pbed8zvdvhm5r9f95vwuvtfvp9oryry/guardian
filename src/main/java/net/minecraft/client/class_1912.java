package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.class_1898;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class class_1912 {
    static {
        try {
            field_8223[class_1898.FILE.ordinal()] = 1;
        } catch (NoSuchFieldError var2) {
        }

        try {
            field_8223[class_1898.SOUND_EVENT.ordinal()] = 2;
        } catch (NoSuchFieldError var1) {
        }
    }
}

