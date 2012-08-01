package net.minecraft.client;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.AbstractTexture;

@Environment(EnvType.CLIENT)
final class class_301 extends AbstractTexture {
    public boolean method_748(class_287 var1) {
        return class_305.OBJECT == var1.method_702();
    }

    @Override
    public String method_684() {
        return "A short form object";
    }

    public Map method_749(class_287 var1) {
        return var1.method_708();
    }

    @Override
    public String toString() {
        return "an object";
    }
}

