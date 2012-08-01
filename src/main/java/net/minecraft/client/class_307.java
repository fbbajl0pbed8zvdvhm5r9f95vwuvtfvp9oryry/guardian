package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class class_307 implements class_288 {
    private final class_287 field_872;

    class_307(String var1) {
        this.field_872 = class_297.method_730(var1);
    }

    @Override
    public class_287 method_709() {
        return this.field_872;
    }
}

