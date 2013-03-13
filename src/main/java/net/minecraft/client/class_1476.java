package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.AbstractTexture;

@Environment(EnvType.CLIENT)
final class class_1476 extends AbstractTexture {
    public boolean method_4925(class_287 var1) {
        return class_305.NUMBER == var1.method_702();
    }

    @Override
    public String method_684() {
        return "A short form nullable number";
    }

    public String method_4926(class_287 var1) {
        return var1.method_707();
    }

    @Override
    public String toString() {
        return "a value that is a number";
    }
}

