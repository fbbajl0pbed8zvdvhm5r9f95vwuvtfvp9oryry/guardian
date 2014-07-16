package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class ChunkOcclusionGraph__14330863 {
    static {
        try {
            f_85538485[Direction.DOWN.ordinal()] = 1;
        } catch (NoSuchFieldError var6) {
        }

        try {
            f_85538485[Direction.UP.ordinal()] = 2;
        } catch (NoSuchFieldError var5) {
        }

        try {
            f_85538485[Direction.NORTH.ordinal()] = 3;
        } catch (NoSuchFieldError var4) {
        }

        try {
            f_85538485[Direction.SOUTH.ordinal()] = 4;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_85538485[Direction.WEST.ordinal()] = 5;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_85538485[Direction.EAST.ordinal()] = 6;
        } catch (NoSuchFieldError var1) {
        }
    }
}

