package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.chat.ChatEvent;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class class_1924 {
    static {
        try {
            field_8295[class_1925.UNINITIALIZED.ordinal()] = 1;
        } catch (NoSuchFieldError var7) {
        }

        try {
            field_8295[class_1925.INITIALIZED.ordinal()] = 2;
        } catch (NoSuchFieldError var6) {
        }

        try {
            field_8295[class_1925.CONNECTING.ordinal()] = 3;
        } catch (NoSuchFieldError var5) {
        }

        try {
            field_8295[class_1925.CONNECTED.ordinal()] = 4;
        } catch (NoSuchFieldError var4) {
        }

        try {
            field_8295[class_1925.DISCONNECTED.ordinal()] = 5;
        } catch (NoSuchFieldError var3) {
        }

        field_8294 = new int[ChatEvent.values().length];

        try {
            field_8294[ChatEvent.TTV_CHAT_JOINED_CHANNEL.ordinal()] = 1;
        } catch (NoSuchFieldError var2) {
        }

        try {
            field_8294[ChatEvent.TTV_CHAT_LEFT_CHANNEL.ordinal()] = 2;
        } catch (NoSuchFieldError var1) {
        }
    }
}

