package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class class_4633 {
    static {
        try {
            field_9470[Direction.WEST.ordinal()] = 1;
        } catch (NoSuchFieldError var4) {
        }

        try {
            field_9470[Direction.EAST.ordinal()] = 2;
        } catch (NoSuchFieldError var3) {
        }

        try {
            field_9470[Direction.NORTH.ordinal()] = 3;
        } catch (NoSuchFieldError var2) {
        }

        try {
            field_9470[Direction.SOUTH.ordinal()] = 4;
        } catch (NoSuchFieldError var1) {
        }
    }
}

