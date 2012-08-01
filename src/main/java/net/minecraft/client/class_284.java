package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.ResourceReloadListener;

@Environment(EnvType.CLIENT)
class class_284 implements ResourceReloadListener {
    class_284(class_282 var1, class_309 var2) {
        this.field_852 = var1;
        this.field_851 = var2;
    }

    @Override
    public void method_701(class_288 var1) {
        throw new RuntimeException("Coding failure in Argo:  Attempt to add a node to an object.");
    }

    @Override
    public void method_700(class_281 var1) {
        this.field_851.method_757(var1);
    }
}

