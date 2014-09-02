package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1932;
import net.minecraft.client.twitch.StreamError;
import net.minecraft.client.util.OperatingSystem;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class class_4749 {
    static {
        try {
            field_7879[class_1932.INVALID_TOKEN.ordinal()] = 1;
        } catch (NoSuchFieldError var11) {
        }

        try {
            field_7879[class_1932.ERROR.ordinal()] = 2;
        } catch (NoSuchFieldError var10) {
        }

        field_7878 = new int[OperatingSystem.values().length];

        try {
            field_7878[OperatingSystem.WINDOWS.ordinal()] = 1;
        } catch (NoSuchFieldError var9) {
        }

        try {
            field_7878[OperatingSystem.OSX.ordinal()] = 2;
        } catch (NoSuchFieldError var8) {
        }

        field_7877 = new int[StreamError.values().length];

        try {
            field_7877[StreamError.ACCOUNT_NOT_BOUND.ordinal()] = 1;
        } catch (NoSuchFieldError var7) {
        }

        try {
            field_7877[StreamError.FAILED_TWITCH_AUTH.ordinal()] = 2;
        } catch (NoSuchFieldError var6) {
        }

        try {
            field_7877[StreamError.ACCOUNT_NOT_MIGRATED.ordinal()] = 3;
        } catch (NoSuchFieldError var5) {
        }

        try {
            field_7877[StreamError.UNSUPPORTED_OS_MAC.ordinal()] = 4;
        } catch (NoSuchFieldError var4) {
        }

        try {
            field_7877[StreamError.UNKNOWN.ordinal()] = 5;
        } catch (NoSuchFieldError var3) {
        }

        try {
            field_7877[StreamError.LIBRARY_FAILURE.ordinal()] = 6;
        } catch (NoSuchFieldError var2) {
        }

        try {
            field_7877[StreamError.INITIALIZATION_FAILURE.ordinal()] = 7;
        } catch (NoSuchFieldError var1) {
        }
    }
}

