package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.twitch.StreamError;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class class_1838 {
    static {
        try {
            field_7877[StreamError.NOT_LOGGED_IN.ordinal()] = 1;
        } catch (NoSuchFieldError var2) {
        }

        try {
            field_7877[StreamError.UNSUPPORTED_MAC.ordinal()] = 2;
        } catch (NoSuchFieldError var1) {
        }
    }
}

