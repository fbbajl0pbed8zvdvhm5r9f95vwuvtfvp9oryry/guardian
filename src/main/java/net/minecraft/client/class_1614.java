package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_1614 extends Thread {
    class_1614(class_1612 var1) {
        this.field_6363 = var1;
    }

    @Override
    public void run() {
        try {
            class_1506 var1 = new class_1506(class_1612.method_5655(this.field_6363).getSession());
            var1.method_5687(((class_1623)class_1612.method_5657(this.field_6363).get(class_1612.method_5656(this.field_6363))).field_6385);
            class_1612.method_5658(this.field_6363);
        } catch (class_1516 var2) {
            class_1612.method_5660(this.field_6363).getLogManager().severe(var2.toString());
        }
    }
}

