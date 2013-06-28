package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_1610 extends Thread {
    class_1610(class_1609 var1) {
        this.field_6354 = var1;
    }

    @Override
    public void run() {
        class_1506 var1 = new class_1506(class_1609.method_5618(this.field_6354).getSession());

        try {
            class_1609.method_5621(this.field_6354, var1.method_5692().field_6394);
        } catch (class_1516 var3) {
            class_1609.method_5622(this.field_6354).getLogManager().severe(var3.toString());
        }
    }
}

