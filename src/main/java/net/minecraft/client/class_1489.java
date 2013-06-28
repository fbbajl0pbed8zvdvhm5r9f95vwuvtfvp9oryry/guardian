package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;

@Environment(EnvType.CLIENT)
public abstract class class_1489 implements Runnable {
    protected class_1488 field_5800;

    public void method_4977(class_1488 var1) {
        this.field_5800 = var1;
    }

    public void method_4978(String var1) {
        this.field_5800.method_4970(var1);
    }

    public void method_4980(String var1) {
        this.field_5800.method_4971(var1);
    }

    public MinecraftClient method_4979() {
        return this.field_5800.method_4973();
    }

    public boolean method_4981() {
        return this.field_5800.method_4974();
    }

    public void method_4975() {
    }

    public void method_4976(ButtonWidget var1) {
    }

    public void method_4982() {
    }
}

