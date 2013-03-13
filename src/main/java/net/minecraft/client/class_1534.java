package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;

@Environment(EnvType.CLIENT)
class class_1534 extends Thread {
    class_1534(class_1482 var1) {
        this.field_6033 = var1;
    }

    @Override
    public void run() {
        try {
            class_1506 var1 = new class_1506(class_1482.method_21773(this.field_6033).session);
            class_4529 var2 = var1.method_21788();
            if (var2.field_22356 != null) {
                class_1482.method_21775(this.field_6033, var2.field_22356);
                class_1482.method_21774(this.field_6033, var2.field_22357);
                class_1482.method_21778(this.field_6033)
                    .add(
                        new ButtonWidget(class_1482.method_21779(), this.field_6033.width / 2 - 100, 135, class_1482.method_21777(this.field_6033).field_22355)
                    );
            }
        } catch (class_1516 var3) {
        } catch (Exception var4) {
        }
    }
}

