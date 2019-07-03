package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_3507785 extends C_7267878 {
    public final int f_7971011;

    public C_3507785(int i) {
        super(503, "Retry operation", -1, "");
        if (i >= 0 && i <= 120) {
            this.f_7971011 = i;
        } else {
            this.f_7971011 = 5;
        }
    }
}

