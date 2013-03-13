package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_1499 extends Thread {
    class_1499(class_1498 var1) {
        this.field_5866 = var1;
    }

    @Override
    public void run() {
        class_1506 var1 = new class_1506(class_1498.method_5029(this.field_5866).session);

        try {
            class_1498.method_5030(this.field_5866, var1.method_5089());
        } catch (Exception var3) {
            class_1498.method_5030(this.field_5866, 0);
        }
    }
}

