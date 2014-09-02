package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class class_4804 {
    static {
        try {
            field_11018[Direction.NORTH.ordinal()] = 1;
        } catch (NoSuchFieldError var4) {
        }

        try {
            field_11018[Direction.SOUTH.ordinal()] = 2;
        } catch (NoSuchFieldError var3) {
        }

        try {
            field_11018[Direction.WEST.ordinal()] = 3;
        } catch (NoSuchFieldError var2) {
        }

        try {
            field_11018[Direction.EAST.ordinal()] = 4;
        } catch (NoSuchFieldError var1) {
        }
    }
}

