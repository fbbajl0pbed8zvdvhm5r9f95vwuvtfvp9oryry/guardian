package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.chat.ChatEvent;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class TwitchChat__65676818 {
    static {
        try {
            f_13860485[TwitchChat__Tokenization.NONE.ordinal()] = 1;
        } catch (NoSuchFieldError var10) {
        }

        try {
            f_13860485[TwitchChat__Tokenization.URL.ordinal()] = 2;
        } catch (NoSuchFieldError var9) {
        }

        try {
            f_13860485[TwitchChat__Tokenization.TEXTURE_ATLAS.ordinal()] = 3;
        } catch (NoSuchFieldError var8) {
        }

        f_47315189 = new int[ChatEvent.values().length];

        try {
            f_47315189[ChatEvent.TTV_CHAT_JOINED_CHANNEL.ordinal()] = 1;
        } catch (NoSuchFieldError var7) {
        }

        try {
            f_47315189[ChatEvent.TTV_CHAT_LEFT_CHANNEL.ordinal()] = 2;
        } catch (NoSuchFieldError var6) {
        }

        f_47910079 = new int[TwitchChat__ChannelState.values().length];

        try {
            f_47910079[TwitchChat__ChannelState.CONNECTED.ordinal()] = 1;
        } catch (NoSuchFieldError var5) {
        }

        try {
            f_47910079[TwitchChat__ChannelState.CONNECTING.ordinal()] = 2;
        } catch (NoSuchFieldError var4) {
        }

        try {
            f_47910079[TwitchChat__ChannelState.CREATED.ordinal()] = 3;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_47910079[TwitchChat__ChannelState.DISCONNECTED.ordinal()] = 4;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_47910079[TwitchChat__ChannelState.DISCONNECTING.ordinal()] = 5;
        } catch (NoSuchFieldError var1) {
        }
    }
}

