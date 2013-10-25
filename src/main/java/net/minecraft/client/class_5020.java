package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;

@Environment(EnvType.CLIENT)
public abstract class class_5020 implements Runnable {
    protected class_5019 field_22662;

    public void method_22050(class_5019 var1) {
        this.field_22662 = var1;
    }

    public void method_22051(String var1) {
        this.field_22662.method_22042(var1);
    }

    public void method_22053(String var1) {
        this.field_22662.method_22043(var1);
    }

    public MinecraftClient method_22052() {
        return this.field_22662.method_22045();
    }

    public boolean method_22054() {
        return this.field_22662.method_22046();
    }

    public void method_22048() {
    }

    public void method_22049(ButtonWidget var1) {
    }

    public void method_22055() {
    }
}

