package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.json.ModelElementTexture;

@Environment(EnvType.CLIENT)
abstract class class_796$class_797 {
    private class_796$class_797() {
    }

    public ModelElementTexture method_3469(ModelElementTexture modelElementTexture) {
        float f = modelElementTexture.getU(modelElementTexture.method_3414(0));
        float g = modelElementTexture.getV(modelElementTexture.method_3414(0));
        float h = modelElementTexture.getU(modelElementTexture.method_3414(2));
        float i = modelElementTexture.getV(modelElementTexture.method_3414(2));
        return this.method_3470(f, g, h, i);
    }

    abstract ModelElementTexture method_3470(float f, float g, float h, float i);
}

