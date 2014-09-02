package net.minecraft;

import net.minecraft.util.class_32;
import net.minecraft.util.math.Direction;

// $VF: synthetic class
class class_4695 {
    static {
        try {
            field_10222[Direction.NORTH.ordinal()] = 1;
        } catch (NoSuchFieldError var8) {
        }

        try {
            field_10222[Direction.SOUTH.ordinal()] = 2;
        } catch (NoSuchFieldError var7) {
        }

        try {
            field_10222[Direction.WEST.ordinal()] = 3;
        } catch (NoSuchFieldError var6) {
        }

        try {
            field_10222[Direction.EAST.ordinal()] = 4;
        } catch (NoSuchFieldError var5) {
        }

        field_10221 = new int[class_32.values().length];

        try {
            field_10221[class_32.OPENING.ordinal()] = 1;
        } catch (NoSuchFieldError var4) {
        }

        try {
            field_10221[class_32.WOOD_DOOR.ordinal()] = 2;
        } catch (NoSuchFieldError var3) {
        }

        try {
            field_10221[class_32.GRATES.ordinal()] = 3;
        } catch (NoSuchFieldError var2) {
        }

        try {
            field_10221[class_32.IRON_DOOR.ordinal()] = 4;
        } catch (NoSuchFieldError var1) {
        }
    }
}

