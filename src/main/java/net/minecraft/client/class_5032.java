package net.minecraft.client;

import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_5032 implements Runnable {
    class_5032(class_5031 var1, class_5067 var2) {
        this.field_22743 = var1;
        this.field_22742 = var2;
    }

    @Override
    public void run() {
        try {
            class_5029.method_22162().method_22225(this.field_22742);
        } catch (UnknownHostException var2) {
            class_5029.method_22158().error("Pinger: Could not resolve host");
        }
    }
}

