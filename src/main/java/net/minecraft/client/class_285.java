package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.ResourceReloadListener;

@Environment(EnvType.CLIENT)
class class_285 implements ResourceReloadListener {
    class_285(class_282 var1, class_281 var2) {
        this.field_854 = var1;
        this.field_853 = var2;
    }

    @Override
    public void method_701(class_288 var1) {
        this.field_853.method_695(var1);
    }

    @Override
    public void method_700(class_281 var1) {
        throw new RuntimeException("Coding failure in Argo:  Attempt to add a field to a field.");
    }
}

