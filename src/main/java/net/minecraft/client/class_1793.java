package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.hit.HitResultType;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class class_1793 {
    static {
        try {
            field_7634[HitResultType.ENTITY.ordinal()] = 1;
        } catch (NoSuchFieldError var2) {
        }

        try {
            field_7634[HitResultType.BLOCK.ordinal()] = 2;
        } catch (NoSuchFieldError var1) {
        }
    }
}

