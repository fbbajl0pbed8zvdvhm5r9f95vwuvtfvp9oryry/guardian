package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.VertexFormatElement__Usage;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class WorldRenderer__63976075 {
    static {
        try {
            f_98076440[VertexFormatElement__Usage.POSITION.ordinal()] = 1;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_98076440[VertexFormatElement__Usage.UV.ordinal()] = 2;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_98076440[VertexFormatElement__Usage.COLOR.ordinal()] = 3;
        } catch (NoSuchFieldError var1) {
        }
    }
}

