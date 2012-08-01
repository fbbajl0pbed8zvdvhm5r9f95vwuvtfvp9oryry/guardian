package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_627 extends Thread {
    class_627(class_626 var1) {
        this.field_2297 = var1;
    }

    @Override
    public void run() {
        try {
            if (class_626.method_1741(this.field_2297) != null) {
                class_626.method_1744(
                    this.field_2297,
                    class_626.method_1741(this.field_2297),
                    class_626.method_1752(this.field_2297),
                    class_626.method_1754(this.field_2297),
                    class_626.method_1756(this.field_2297)
                );
            } else if (class_626.method_1752(this.field_2297).exists()) {
                class_626.method_1743(
                    this.field_2297,
                    class_626.method_1742(
                        this.field_2297, class_626.method_1752(this.field_2297), class_626.method_1754(this.field_2297), class_626.method_1756(this.field_2297)
                    )
                );
            }
        } catch (Exception var5) {
            var5.printStackTrace();
        } finally {
            class_626.method_1745(this.field_2297, false);
        }
    }
}

