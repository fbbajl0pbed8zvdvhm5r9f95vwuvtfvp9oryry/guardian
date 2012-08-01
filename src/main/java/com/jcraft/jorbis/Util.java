package com.jcraft.jorbis;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Util {
    static int ilog(int var0) {
        int var1 = 0;

        while (var0 != 0) {
            var1++;
            var0 >>>= 1;
        }

        return var1;
    }

    static int ilog2(int var0) {
        int var1 = 0;

        while (var0 > 1) {
            var1++;
            var0 >>>= 1;
        }

        return var1;
    }

    static int icount(int var0) {
        int var1 = 0;

        while (var0 != 0) {
            var1 += var0 & 1;
            var0 >>>= 1;
        }

        return var1;
    }
}

