package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class class_4799 {
    static {
        try {
            field_10953[class_2558.X.ordinal()] = 1;
        } catch (NoSuchFieldError var9) {
        }

        try {
            field_10953[class_2558.Y.ordinal()] = 2;
        } catch (NoSuchFieldError var8) {
        }

        try {
            field_10953[class_2558.Z.ordinal()] = 3;
        } catch (NoSuchFieldError var7) {
        }

        field_10952 = new int[Direction.values().length];

        try {
            field_10952[Direction.DOWN.ordinal()] = 1;
        } catch (NoSuchFieldError var6) {
        }

        try {
            field_10952[Direction.UP.ordinal()] = 2;
        } catch (NoSuchFieldError var5) {
        }

        try {
            field_10952[Direction.NORTH.ordinal()] = 3;
        } catch (NoSuchFieldError var4) {
        }

        try {
            field_10952[Direction.SOUTH.ordinal()] = 4;
        } catch (NoSuchFieldError var3) {
        }

        try {
            field_10952[Direction.WEST.ordinal()] = 5;
        } catch (NoSuchFieldError var2) {
        }

        try {
            field_10952[Direction.EAST.ordinal()] = 6;
        } catch (NoSuchFieldError var1) {
        }
    }
}

