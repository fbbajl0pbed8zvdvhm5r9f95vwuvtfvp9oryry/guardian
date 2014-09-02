package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class class_4760 {
    static {
        try {
            field_10592[class_2578.ADD_PLAYER.ordinal()] = 1;
        } catch (NoSuchFieldError var7) {
        }

        try {
            field_10592[class_2578.UPDATE_GAME_MODE.ordinal()] = 2;
        } catch (NoSuchFieldError var6) {
        }

        try {
            field_10592[class_2578.UPDATE_LATENCY.ordinal()] = 3;
        } catch (NoSuchFieldError var5) {
        }

        try {
            field_10592[class_2578.UPDATE_DISPLAY_NAME.ordinal()] = 4;
        } catch (NoSuchFieldError var4) {
        }

        field_10591 = new int[class_2586.values().length];

        try {
            field_10591[class_2586.TITLE.ordinal()] = 1;
        } catch (NoSuchFieldError var3) {
        }

        try {
            field_10591[class_2586.SUBTITLE.ordinal()] = 2;
        } catch (NoSuchFieldError var2) {
        }

        try {
            field_10591[class_2586.RESET.ordinal()] = 3;
        } catch (NoSuchFieldError var1) {
        }
    }
}

