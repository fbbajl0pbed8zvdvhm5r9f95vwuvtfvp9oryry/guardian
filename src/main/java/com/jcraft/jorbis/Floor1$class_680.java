package com.jcraft.jorbis;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Floor1$class_680 {
    static final int VIF_POSIT = 63;
    int[] sorted_index;
    int[] forward_index;
    int[] reverse_index;
    int[] hineighbor;
    int[] loneighbor;
    int posts;
    int field_2507;
    int quant_q;
    Floor1$class_679 field_2508;
    int phrasebits;
    int postbits;
    int frames;

    Floor1$class_680(Floor1 var1) {
        this.this$0 = var1;
        this.sorted_index = new int[65];
        this.forward_index = new int[65];
        this.reverse_index = new int[65];
        this.hineighbor = new int[63];
        this.loneighbor = new int[63];
    }

    void free() {
        this.sorted_index = null;
        this.forward_index = null;
        this.reverse_index = null;
        this.hineighbor = null;
        this.loneighbor = null;
    }
}

