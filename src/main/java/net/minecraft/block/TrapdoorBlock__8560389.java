package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class TrapdoorBlock__8560389 {
    static {
        try {
            f_9214073[Direction.NORTH.ordinal()] = 1;
        } catch (NoSuchFieldError var4) {
        }

        try {
            f_9214073[Direction.SOUTH.ordinal()] = 2;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_9214073[Direction.WEST.ordinal()] = 3;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_9214073[Direction.EAST.ordinal()] = 4;
        } catch (NoSuchFieldError var1) {
        }
    }
}

