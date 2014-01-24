package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class ComparatorRenderer__8208920 {
    static {
        try {
            f_7160278[Direction.SOUTH.ordinal()] = 1;
        } catch (NoSuchFieldError var4) {
        }

        try {
            f_7160278[Direction.NORTH.ordinal()] = 2;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_7160278[Direction.EAST.ordinal()] = 3;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_7160278[Direction.WEST.ordinal()] = 4;
        } catch (NoSuchFieldError var1) {
        }
    }
}

