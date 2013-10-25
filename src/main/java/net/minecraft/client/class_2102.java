package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.NetworkState;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class class_2102 {
    static {
        try {
            field_8901[NetworkState.LOGIN.ordinal()] = 1;
        } catch (NoSuchFieldError var2) {
        }

        try {
            field_8901[NetworkState.STATUS.ordinal()] = 2;
        } catch (NoSuchFieldError var1) {
        }
    }
}

