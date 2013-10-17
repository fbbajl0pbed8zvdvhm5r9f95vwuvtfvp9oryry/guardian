package net.minecraft.client.sound.system;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.SoundList__Sound__Type;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class SoundManager__4396536 {
    static {
        try {
            f_1514544[SoundList__Sound__Type.FILE.ordinal()] = 1;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_1514544[SoundList__Sound__Type.EVENT.ordinal()] = 2;
        } catch (NoSuchFieldError var1) {
        }
    }
}

