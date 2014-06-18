package net.minecraft.client.resource.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Axis;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class BakedQuad__36347536 {
    static {
        try {
            f_10249328[Direction.DOWN.ordinal()] = 1;
        } catch (NoSuchFieldError var9) {
        }

        try {
            f_10249328[Direction.UP.ordinal()] = 2;
        } catch (NoSuchFieldError var8) {
        }

        try {
            f_10249328[Direction.NORTH.ordinal()] = 3;
        } catch (NoSuchFieldError var7) {
        }

        try {
            f_10249328[Direction.SOUTH.ordinal()] = 4;
        } catch (NoSuchFieldError var6) {
        }

        try {
            f_10249328[Direction.WEST.ordinal()] = 5;
        } catch (NoSuchFieldError var5) {
        }

        try {
            f_10249328[Direction.EAST.ordinal()] = 6;
        } catch (NoSuchFieldError var4) {
        }

        f_45458587 = new int[Direction__Axis.values().length];

        try {
            f_45458587[Direction__Axis.X.ordinal()] = 1;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_45458587[Direction__Axis.Y.ordinal()] = 2;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_45458587[Direction__Axis.Z.ordinal()] = 3;
        } catch (NoSuchFieldError var1) {
        }
    }
}

