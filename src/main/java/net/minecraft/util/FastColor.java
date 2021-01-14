package net.minecraft.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class FastColor {
    public static class ARGB32 {
        @Environment(EnvType.CLIENT)
        public static int alpha(int packedColor) {
            return packedColor >>> 24;
        }

        public static int red(int packedColor) {
            return packedColor >> 16 & 0xFF;
        }

        public static int green(int packedColor) {
            return packedColor >> 8 & 0xFF;
        }

        public static int blue(int packedColor) {
            return packedColor & 0xFF;
        }

        @Environment(EnvType.CLIENT)
        public static int color(int alpha, int red, int green, int blue) {
            return alpha << 24 | red << 16 | green << 8 | blue;
        }

        @Environment(EnvType.CLIENT)
        public static int multiply(int packedColourOne, int packedColorTwo) {
            return color(
                alpha(packedColourOne) * alpha(packedColorTwo) / 255,
                red(packedColourOne) * red(packedColorTwo) / 255,
                green(packedColourOne) * green(packedColorTwo) / 255,
                blue(packedColourOne) * blue(packedColorTwo) / 255
            );
        }
    }
}

