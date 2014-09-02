package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.hit.HitResultType;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class class_4724 {
    static {
        try {
            field_10314[class_2638.FURNACE.ordinal()] = 1;
        } catch (NoSuchFieldError var8) {
        }

        try {
            field_10314[class_2638.CHEST.ordinal()] = 2;
        } catch (NoSuchFieldError var7) {
        }

        try {
            field_10314[class_2638.TNT.ordinal()] = 3;
        } catch (NoSuchFieldError var6) {
        }

        try {
            field_10314[class_2638.HOPPER.ordinal()] = 4;
        } catch (NoSuchFieldError var5) {
        }

        try {
            field_10314[class_2638.COMMAND_BLOCK.ordinal()] = 5;
        } catch (NoSuchFieldError var4) {
        }

        field_10313 = new int[HitResultType.values().length];

        try {
            field_10313[HitResultType.ENTITY.ordinal()] = 1;
        } catch (NoSuchFieldError var3) {
        }

        try {
            field_10313[HitResultType.BLOCK.ordinal()] = 2;
        } catch (NoSuchFieldError var2) {
        }

        try {
            field_10313[HitResultType.MISS.ordinal()] = 3;
        } catch (NoSuchFieldError var1) {
        }
    }
}

