package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.broadcast.StatType;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class class_1928 {
    static {
        try {
            field_8328[class_1930.STARTING.ordinal()] = 1;
        } catch (NoSuchFieldError var10) {
        }

        try {
            field_8328[class_1930.DONE_TESTING_SERVER.ordinal()] = 2;
        } catch (NoSuchFieldError var9) {
        }

        try {
            field_8328[class_1930.CONNECTING_TO_SERVER.ordinal()] = 3;
        } catch (NoSuchFieldError var8) {
        }

        try {
            field_8328[class_1930.TESTING_SERVER.ordinal()] = 4;
        } catch (NoSuchFieldError var7) {
        }

        try {
            field_8328[class_1930.UNINITALIZED.ordinal()] = 5;
        } catch (NoSuchFieldError var6) {
        }

        try {
            field_8328[class_1930.FINISHED.ordinal()] = 6;
        } catch (NoSuchFieldError var5) {
        }

        try {
            field_8328[class_1930.CANCELLED.ordinal()] = 7;
        } catch (NoSuchFieldError var4) {
        }

        try {
            field_8328[class_1930.FAILED.ordinal()] = 8;
        } catch (NoSuchFieldError var3) {
        }

        field_8327 = new int[StatType.values().length];

        try {
            field_8327[StatType.TTV_ST_RTMPSTATE.ordinal()] = 1;
        } catch (NoSuchFieldError var2) {
        }

        try {
            field_8327[StatType.TTV_ST_RTMPDATASENT.ordinal()] = 2;
        } catch (NoSuchFieldError var1) {
        }
    }
}

