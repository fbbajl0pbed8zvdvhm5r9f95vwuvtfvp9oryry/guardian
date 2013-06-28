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
        try {
            class_1513 var1 = class_1498.method_5636(this.field_5866, class_1498.method_5635(this.field_5866));
            if (var1 != null) {
                class_1506 var2 = new class_1506(class_1498.method_5029(this.field_5866).getSession());
                class_1498.method_5646().method_5673(var1);
                class_1498.method_5043(this.field_5866).remove(var1);
                var2.method_5689(var1.field_5904);
                class_1498.method_5646().method_5673(var1);
                class_1498.method_5043(this.field_5866).remove(var1);
                class_1498.method_5642(this.field_5866);
            }
        } catch (class_1516 var3) {
            class_1498.method_5645(this.field_5866).getLogManager().severe(var3.toString());
        }
    }
}

