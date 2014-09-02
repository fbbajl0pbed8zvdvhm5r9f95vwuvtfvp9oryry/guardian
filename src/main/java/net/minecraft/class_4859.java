package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1921;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class class_4859 {
    static {
        try {
            field_8262[class_1921.AUTHENTICATED.ordinal()] = 1;
        } catch (NoSuchFieldError var12) {
        }

        try {
            field_8262[class_1921.LOGGED_IN.ordinal()] = 2;
        } catch (NoSuchFieldError var11) {
        }

        try {
            field_8262[class_1921.RECEIVED_INGEST_SERVERS.ordinal()] = 3;
        } catch (NoSuchFieldError var10) {
        }

        try {
            field_8262[class_1921.STARTING.ordinal()] = 4;
        } catch (NoSuchFieldError var9) {
        }

        try {
            field_8262[class_1921.STOPPING.ordinal()] = 5;
        } catch (NoSuchFieldError var8) {
        }

        try {
            field_8262[class_1921.FINDING_INGEST_SERVER.ordinal()] = 6;
        } catch (NoSuchFieldError var7) {
        }

        try {
            field_8262[class_1921.AUTHENTICATING.ordinal()] = 7;
        } catch (NoSuchFieldError var6) {
        }

        try {
            field_8262[class_1921.INITIALIZED.ordinal()] = 8;
        } catch (NoSuchFieldError var5) {
        }

        try {
            field_8262[class_1921.UNINITIALIZED.ordinal()] = 9;
        } catch (NoSuchFieldError var4) {
        }

        try {
            field_8262[class_1921.INGEST_TESTING.ordinal()] = 10;
        } catch (NoSuchFieldError var3) {
        }

        try {
            field_8262[class_1921.PAUSED.ordinal()] = 11;
        } catch (NoSuchFieldError var2) {
        }

        try {
            field_8262[class_1921.BROADCASTING.ordinal()] = 12;
        } catch (NoSuchFieldError var1) {
        }
    }
}

