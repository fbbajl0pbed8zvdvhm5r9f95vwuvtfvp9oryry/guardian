package net.minecraft.client;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.AbstractTexture;

@Environment(EnvType.CLIENT)
final class class_304 extends AbstractTexture {
    public boolean method_754(class_287 var1) {
        return class_305.ARRAY == var1.method_702();
    }

    @Override
    public String method_684() {
        return "A short form array";
    }

    public List method_755(class_287 var1) {
        return var1.method_705();
    }

    @Override
    public String toString() {
        return "an array";
    }
}

