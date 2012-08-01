package net.minecraft.client;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_628 extends Thread {
    class_628(class_626 var1, Map var2) {
        this.field_2299 = var1;
        this.field_2298 = var2;
    }

    @Override
    public void run() {
        try {
            class_626.method_1744(
                this.field_2299,
                this.field_2298,
                class_626.method_1758(this.field_2299),
                class_626.method_1759(this.field_2299),
                class_626.method_1760(this.field_2299)
            );
        } catch (Exception var5) {
            var5.printStackTrace();
        } finally {
            class_626.method_1745(this.field_2299, false);
        }
    }
}

