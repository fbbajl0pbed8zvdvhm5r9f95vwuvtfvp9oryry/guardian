package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.chat.ChatEvent;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class class_4862 {
    static {
        try {
            field_11361[class_2545.NONE.ordinal()] = 1;
        } catch (NoSuchFieldError var10) {
        }

        try {
            field_11361[class_2545.URL.ordinal()] = 2;
        } catch (NoSuchFieldError var9) {
        }

        try {
            field_11361[class_2545.TEXTURE_ATLAS.ordinal()] = 3;
        } catch (NoSuchFieldError var8) {
        }

        field_11360 = new int[ChatEvent.values().length];

        try {
            field_11360[ChatEvent.TTV_CHAT_JOINED_CHANNEL.ordinal()] = 1;
        } catch (NoSuchFieldError var7) {
        }

        try {
            field_11360[ChatEvent.TTV_CHAT_LEFT_CHANNEL.ordinal()] = 2;
        } catch (NoSuchFieldError var6) {
        }

        field_11359 = new int[class_2543.values().length];

        try {
            field_11359[class_2543.CONNECTED.ordinal()] = 1;
        } catch (NoSuchFieldError var5) {
        }

        try {
            field_11359[class_2543.CONNECTING.ordinal()] = 2;
        } catch (NoSuchFieldError var4) {
        }

        try {
            field_11359[class_2543.CREATED.ordinal()] = 3;
        } catch (NoSuchFieldError var3) {
        }

        try {
            field_11359[class_2543.DISCONNECTED.ordinal()] = 4;
        } catch (NoSuchFieldError var2) {
        }

        try {
            field_11359[class_2543.DISCONNECTING.ordinal()] = 5;
        } catch (NoSuchFieldError var1) {
        }
    }
}

