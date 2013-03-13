package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.AbstractTexture;

@Environment(EnvType.CLIENT)
final class class_1477 extends AbstractTexture {
    public boolean method_4927(class_287 var1) {
        return class_305.TRUE == var1.method_702() || class_305.FALSE == var1.method_702();
    }

    @Override
    public String method_684() {
        return "A short form boolean";
    }

    public Boolean method_4928(class_287 var1) {
        return class_305.TRUE == var1.method_702();
    }

    @Override
    public String toString() {
        return "a true or false";
    }
}

