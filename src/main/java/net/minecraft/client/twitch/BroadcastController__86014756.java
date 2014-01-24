package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class BroadcastController__86014756 {
    static {
        try {
            f_06877205[BroadcastController__State.AUTHENTICATED.ordinal()] = 1;
        } catch (NoSuchFieldError var12) {
        }

        try {
            f_06877205[BroadcastController__State.LOGGED_IN.ordinal()] = 2;
        } catch (NoSuchFieldError var11) {
        }

        try {
            f_06877205[BroadcastController__State.RECEIVED_INGEST_SERVERS.ordinal()] = 3;
        } catch (NoSuchFieldError var10) {
        }

        try {
            f_06877205[BroadcastController__State.STARTING.ordinal()] = 4;
        } catch (NoSuchFieldError var9) {
        }

        try {
            f_06877205[BroadcastController__State.STOPPING.ordinal()] = 5;
        } catch (NoSuchFieldError var8) {
        }

        try {
            f_06877205[BroadcastController__State.FINDING_INGEST_SERVER.ordinal()] = 6;
        } catch (NoSuchFieldError var7) {
        }

        try {
            f_06877205[BroadcastController__State.AUTHENTICATING.ordinal()] = 7;
        } catch (NoSuchFieldError var6) {
        }

        try {
            f_06877205[BroadcastController__State.INITIALIZED.ordinal()] = 8;
        } catch (NoSuchFieldError var5) {
        }

        try {
            f_06877205[BroadcastController__State.UNINITIALIZED.ordinal()] = 9;
        } catch (NoSuchFieldError var4) {
        }

        try {
            f_06877205[BroadcastController__State.INGEST_TESTING.ordinal()] = 10;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_06877205[BroadcastController__State.PAUSED.ordinal()] = 11;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_06877205[BroadcastController__State.BROADCASTING.ordinal()] = 12;
        } catch (NoSuchFieldError var1) {
        }
    }
}

