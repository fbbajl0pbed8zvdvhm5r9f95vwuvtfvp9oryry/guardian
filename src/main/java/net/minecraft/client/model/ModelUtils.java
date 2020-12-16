package net.minecraft.client.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;

@Environment(EnvType.CLIENT)
public class ModelUtils {
    public static float rotlerpRad(float f, float g, float h) {
        float i;
        for(i = g - f; i < -3.1415927F; i += 6.2831855F) {
        }

        while(i >= 3.1415927F) {
            i -= 6.2831855F;
        }

        return f + h * i;
    }

    public static void setRotation(ModelPart modelPart, float f, float g, float h) {
        modelPart.xRot = f;
        modelPart.yRot = g;
        modelPart.zRot = h;
    }
}

