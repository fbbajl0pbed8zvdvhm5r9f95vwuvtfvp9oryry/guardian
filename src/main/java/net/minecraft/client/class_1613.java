package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_1613 extends Thread {
    class_1613(class_1612 var1) {
        this.field_6362 = var1;
    }

    @Override
    public void run() {
        class_1506 var1 = new class_1506(class_1612.method_5651(this.field_6362).getSession());

        try {
            class_1612.method_5653(this.field_6362, var1.method_5695().field_6388);
        } catch (class_1516 var3) {
            class_1612.method_5654(this.field_6362).getLogManager().severe(var3.toString());
        }
    }
}

