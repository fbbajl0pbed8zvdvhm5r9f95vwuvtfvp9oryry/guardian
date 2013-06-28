package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_1615 extends Thread {
    class_1615(class_1612 var1) {
        this.field_6364 = var1;
    }

    @Override
    public void run() {
        try {
            class_1506 var1 = new class_1506(class_1612.method_5662(this.field_6364).getSession());
            var1.method_5686(((class_1623)class_1612.method_5657(this.field_6364).get(class_1612.method_5656(this.field_6364))).field_6385);
            class_1612.method_5658(this.field_6364);
        } catch (class_1516 var2) {
            class_1612.method_5664(this.field_6364).getLogManager().severe(var2.toString());
        }
    }
}

