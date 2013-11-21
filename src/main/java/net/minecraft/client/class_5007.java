package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_5007 implements Runnable {
    class_5007(class_5006 var1, class_5058 var2) {
        this.field_22573 = var1;
        this.field_22572 = var2;
    }

    @Override
    public void run() {
        try {
            class_5006.method_21988(this.field_22573, this.field_22572.method_22283());
        } catch (class_5084 var2) {
            class_5006.method_21990().error("Could not get stat");
        }
    }
}

