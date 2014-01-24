package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class BedRenderer__6583562 {
    static {
        try {
            f_2485602[Direction.NORTH.ordinal()] = 1;
        } catch (NoSuchFieldError var4) {
        }

        try {
            f_2485602[Direction.SOUTH.ordinal()] = 2;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_2485602[Direction.EAST.ordinal()] = 3;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_2485602[Direction.WEST.ordinal()] = 4;
        } catch (NoSuchFieldError var1) {
        }
    }
}

