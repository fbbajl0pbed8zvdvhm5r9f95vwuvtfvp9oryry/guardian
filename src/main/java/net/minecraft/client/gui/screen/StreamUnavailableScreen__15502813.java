package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.twitch.TwitchStream__ErrorReason;
import net.minecraft.util.Utils__OS;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class StreamUnavailableScreen__15502813 {
    static {
        try {
            f_67764942[TwitchStream__ErrorReason.INVALID_TOKEN.ordinal()] = 1;
        } catch (NoSuchFieldError var11) {
        }

        try {
            f_67764942[TwitchStream__ErrorReason.ERROR.ordinal()] = 2;
        } catch (NoSuchFieldError var10) {
        }

        f_43279484 = new int[Utils__OS.values().length];

        try {
            f_43279484[Utils__OS.WINDOWS.ordinal()] = 1;
        } catch (NoSuchFieldError var9) {
        }

        try {
            f_43279484[Utils__OS.MACOS.ordinal()] = 2;
        } catch (NoSuchFieldError var8) {
        }

        f_89268933 = new int[StreamUnavailableScreen__Reason.values().length];

        try {
            f_89268933[StreamUnavailableScreen__Reason.ACCOUNT_NOT_BOUND.ordinal()] = 1;
        } catch (NoSuchFieldError var7) {
        }

        try {
            f_89268933[StreamUnavailableScreen__Reason.FAILED_TWITCH_AUTH.ordinal()] = 2;
        } catch (NoSuchFieldError var6) {
        }

        try {
            f_89268933[StreamUnavailableScreen__Reason.ACCOUNT_NOT_MIGRATED.ordinal()] = 3;
        } catch (NoSuchFieldError var5) {
        }

        try {
            f_89268933[StreamUnavailableScreen__Reason.UNSUPPORTED_OS_MAC.ordinal()] = 4;
        } catch (NoSuchFieldError var4) {
        }

        try {
            f_89268933[StreamUnavailableScreen__Reason.UNKNOWN.ordinal()] = 5;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_89268933[StreamUnavailableScreen__Reason.LIBRARY_FAILURE.ordinal()] = 6;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_89268933[StreamUnavailableScreen__Reason.INITIALIZATION_FAILURE.ordinal()] = 7;
        } catch (NoSuchFieldError var1) {
        }
    }
}

