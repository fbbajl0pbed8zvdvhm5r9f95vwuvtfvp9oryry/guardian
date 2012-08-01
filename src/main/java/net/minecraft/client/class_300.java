package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.AbstractTexture;

@Environment(EnvType.CLIENT)
final class class_300 extends AbstractTexture {
    public boolean method_746(class_287 var1) {
        return class_305.STRING == var1.method_702();
    }

    @Override
    public String method_684() {
        return "A short form string";
    }

    public String method_747(class_287 var1) {
        return var1.method_707();
    }

    @Override
    public String toString() {
        return "a value that is a string";
    }
}

