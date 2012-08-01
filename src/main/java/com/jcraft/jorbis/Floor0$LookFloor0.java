package com.jcraft.jorbis;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Floor0$LookFloor0 {
    int n;
    int ln;
    int m;
    int[] linearmap;
    Floor0$InfoFloor0 vi;
    Lpc lpclook;

    Floor0$LookFloor0(Floor0 var1) {
        this.this$0 = var1;
        this.lpclook = new Lpc();
    }
}

