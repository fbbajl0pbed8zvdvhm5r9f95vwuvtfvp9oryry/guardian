package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.broadcast.StatType;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class IngestTester__35774615 {
    static {
        try {
            f_68740799[IngestTester__State.STARTING.ordinal()] = 1;
        } catch (NoSuchFieldError var11) {
        }

        try {
            f_68740799[IngestTester__State.DONE_TESTING_SERVER.ordinal()] = 2;
        } catch (NoSuchFieldError var10) {
        }

        try {
            f_68740799[IngestTester__State.CONNECTING_TO_SERVER.ordinal()] = 3;
        } catch (NoSuchFieldError var9) {
        }

        try {
            f_68740799[IngestTester__State.TESTING_SERVER.ordinal()] = 4;
        } catch (NoSuchFieldError var8) {
        }

        try {
            f_68740799[IngestTester__State.CANCELLING.ordinal()] = 5;
        } catch (NoSuchFieldError var7) {
        }

        try {
            f_68740799[IngestTester__State.UNINITALIZED.ordinal()] = 6;
        } catch (NoSuchFieldError var6) {
        }

        try {
            f_68740799[IngestTester__State.FINISHED.ordinal()] = 7;
        } catch (NoSuchFieldError var5) {
        }

        try {
            f_68740799[IngestTester__State.CANCELLED.ordinal()] = 8;
        } catch (NoSuchFieldError var4) {
        }

        try {
            f_68740799[IngestTester__State.FAILED.ordinal()] = 9;
        } catch (NoSuchFieldError var3) {
        }

        f_90660526 = new int[StatType.values().length];

        try {
            f_90660526[StatType.TTV_ST_RTMPSTATE.ordinal()] = 1;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_90660526[StatType.TTV_ST_RTMPDATASENT.ordinal()] = 2;
        } catch (NoSuchFieldError var1) {
        }
    }
}

