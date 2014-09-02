package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class class_4824 {
    static {
        try {
            field_11125[class_2290.ALWAYS.ordinal()] = 1;
        } catch (NoSuchFieldError var4) {
        }

        try {
            field_11125[class_2290.NEVER.ordinal()] = 2;
        } catch (NoSuchFieldError var3) {
        }

        try {
            field_11125[class_2290.HIDE_FOR_OTHER_TEAMS.ordinal()] = 3;
        } catch (NoSuchFieldError var2) {
        }

        try {
            field_11125[class_2290.HIDE_FOR_OWN_TEAM.ordinal()] = 4;
        } catch (NoSuchFieldError var1) {
        }
    }
}

