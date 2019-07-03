package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_60790111 extends C_83700169 {
    public final int f_97913480;

    public C_60790111(int i) {
        super(503, "Retry operation", -1, "");
        if (i >= 0 && i <= 120) {
            this.f_97913480 = i;
        } else {
            this.f_97913480 = 5;
        }
    }
}

