package com.jcraft.jorbis;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Floor0$InfoFloor0 {
    int order;
    int rate;
    int barkmap;
    int ampbits;
    int ampdB;
    int numbooks;
    int[] books;

    Floor0$InfoFloor0(Floor0 var1) {
        this.this$0 = var1;
        this.books = new int[16];
    }
}

