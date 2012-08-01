package net.minecraft.resource;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_281;
import net.minecraft.client.class_288;

@Environment(EnvType.CLIENT)
interface ResourceReloadListener {
    void method_701(class_288 var1);

    void method_700(class_281 var1);
}

