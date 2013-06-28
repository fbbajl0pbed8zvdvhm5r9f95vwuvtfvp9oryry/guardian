package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_1604 extends Thread {
    class_1604(class_1603 var1) {
        this.field_6328 = var1;
    }

    @Override
    public void run() {
        class_1506 var1 = new class_1506(class_1603.method_5597(this.field_6328).getSession());

        try {
            class_1603.method_5599(this.field_6328, var1.method_5691(class_1603.method_5600(this.field_6328)).field_6382);
        } catch (class_1516 var3) {
            class_1603.method_5601(this.field_6328).getLogManager().severe(var3.toString());
        }
    }
}

