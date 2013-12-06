package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.twitch.TwitchStream__ErrorReason;
import net.minecraft.util.Utils__OS;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class StreamUnavailableScreen__7521775 {
    static {
        try {
            f_8662632[TwitchStream__ErrorReason.INVALID_TOKEN.ordinal()] = 1;
        } catch (NoSuchFieldError var11) {
        }

        try {
            f_8662632[TwitchStream__ErrorReason.ERROR.ordinal()] = 2;
        } catch (NoSuchFieldError var10) {
        }

        f_4991838 = new int[Utils__OS.values().length];

        try {
            f_4991838[Utils__OS.WINDOWS.ordinal()] = 1;
        } catch (NoSuchFieldError var9) {
        }

        try {
            f_4991838[Utils__OS.MACOS.ordinal()] = 2;
        } catch (NoSuchFieldError var8) {
        }

        f_9544066 = new int[StreamUnavailableScreen__Reason.values().length];

        try {
            f_9544066[StreamUnavailableScreen__Reason.f_4495265.ordinal()] = 1;
        } catch (NoSuchFieldError var7) {
        }

        try {
            f_9544066[StreamUnavailableScreen__Reason.f_1204650.ordinal()] = 2;
        } catch (NoSuchFieldError var6) {
        }

        try {
            f_9544066[StreamUnavailableScreen__Reason.f_2113590.ordinal()] = 3;
        } catch (NoSuchFieldError var5) {
        }

        try {
            f_9544066[StreamUnavailableScreen__Reason.f_0370280.ordinal()] = 4;
        } catch (NoSuchFieldError var4) {
        }

        try {
            f_9544066[StreamUnavailableScreen__Reason.f_6456564.ordinal()] = 5;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_9544066[StreamUnavailableScreen__Reason.f_6540847.ordinal()] = 6;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_9544066[StreamUnavailableScreen__Reason.f_7573801.ordinal()] = 7;
        } catch (NoSuchFieldError var1) {
        }
    }
}

