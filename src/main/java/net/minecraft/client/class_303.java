package net.minecraft.client;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.AbstractTexture;

@Environment(EnvType.CLIENT)
final class class_303 extends AbstractTexture {
    class_303(int var1) {
        this.field_861 = var1;
    }

    public boolean method_752(List var1) {
        return var1.size() > this.field_861;
    }

    @Override
    public String method_684() {
        return Integer.toString(this.field_861);
    }

    public class_287 method_753(List var1) {
        return (class_287)var1.get(this.field_861);
    }

    @Override
    public String toString() {
        return "an element at index [" + this.field_861 + "]";
    }
}

