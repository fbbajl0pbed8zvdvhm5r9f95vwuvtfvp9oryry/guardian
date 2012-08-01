package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class class_281 {
    private class_288 field_845;
    private class_288 field_846;

    private class_281() {
    }

    static class_281 method_692() {
        return new class_281();
    }

    class_281 method_693(class_288 var1) {
        this.field_845 = var1;
        return this;
    }

    class_281 method_695(class_288 var1) {
        this.field_846 = var1;
        return this;
    }

    class_312 method_694() {
        return (class_312)this.field_845.method_709();
    }

    class_287 method_696() {
        return this.field_846.method_709();
    }
}

