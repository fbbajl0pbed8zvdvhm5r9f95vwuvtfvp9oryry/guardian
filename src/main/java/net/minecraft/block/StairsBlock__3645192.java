package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class StairsBlock__3645192 {
    static {
        try {
            f_5008536[Direction.NORTH.ordinal()] = 1;
        } catch (NoSuchFieldError var4) {
        }

        try {
            f_5008536[Direction.SOUTH.ordinal()] = 2;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_5008536[Direction.WEST.ordinal()] = 3;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_5008536[Direction.EAST.ordinal()] = 4;
        } catch (NoSuchFieldError var1) {
        }
    }
}

