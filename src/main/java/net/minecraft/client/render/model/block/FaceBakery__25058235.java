package net.minecraft.client.render.model.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Axis;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class FaceBakery__25058235 {
    static {
        try {
            f_48824024[Direction__Axis.X.ordinal()] = 1;
        } catch (NoSuchFieldError var9) {
        }

        try {
            f_48824024[Direction__Axis.Y.ordinal()] = 2;
        } catch (NoSuchFieldError var8) {
        }

        try {
            f_48824024[Direction__Axis.Z.ordinal()] = 3;
        } catch (NoSuchFieldError var7) {
        }

        f_18717402 = new int[Direction.values().length];

        try {
            f_18717402[Direction.DOWN.ordinal()] = 1;
        } catch (NoSuchFieldError var6) {
        }

        try {
            f_18717402[Direction.UP.ordinal()] = 2;
        } catch (NoSuchFieldError var5) {
        }

        try {
            f_18717402[Direction.NORTH.ordinal()] = 3;
        } catch (NoSuchFieldError var4) {
        }

        try {
            f_18717402[Direction.SOUTH.ordinal()] = 4;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_18717402[Direction.WEST.ordinal()] = 5;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_18717402[Direction.EAST.ordinal()] = 6;
        } catch (NoSuchFieldError var1) {
        }
    }
}

