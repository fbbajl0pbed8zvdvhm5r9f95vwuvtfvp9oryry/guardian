package net.minecraft.client.render.vertex;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class VertexFormat__53981484 {
    static {
        try {
            f_68016880[VertexFormatElement__Usage.NORMAL.ordinal()] = 1;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_68016880[VertexFormatElement__Usage.COLOR.ordinal()] = 2;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_68016880[VertexFormatElement__Usage.UV.ordinal()] = 3;
        } catch (NoSuchFieldError var1) {
        }
    }
}

