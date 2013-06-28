package net.minecraft.client;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.TimerTask;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_1618 extends TimerTask {
    private class_1506 field_6371;

    private class_1618(class_1491 var1) {
        this.field_6370 = var1;
    }

    @Override
    public void run() {
        if (!class_1491.method_5005(this.field_6370)) {
            this.method_5680();
            this.method_5677();
            this.method_5679();
        }
    }

    private void method_5677() {
        try {
            if (class_1491.method_5001(this.field_6370) != null) {
                this.field_6371 = new class_1506(class_1491.method_5001(this.field_6370));
                List var1 = this.field_6371.method_5079().field_5922;
                this.method_5678(var1);
                class_1491.method_5002(this.field_6370, var1);
            }
        } catch (class_1516 var2) {
            MinecraftClient.getInstance().getLogManager().severe(var2.toString());
        } catch (IOException var3) {
            MinecraftClient.getInstance().getLogManager().warn("Realms: could not parse response from server");
        }
    }

    private void method_5679() {
        try {
            if (class_1491.method_5001(this.field_6370) != null) {
                int var1 = this.field_6371.method_5694();
                class_1491.method_5672(this.field_6370, var1);
            }
        } catch (class_1516 var2) {
            MinecraftClient.getInstance().getLogManager().severe(var2.toString());
        }
    }

    private void method_5680() {
        try {
            if (class_1491.method_5001(this.field_6370) != null) {
                class_1506 var1 = new class_1506(class_1491.method_5001(this.field_6370));
                class_1491.method_5674(this.field_6370, var1.method_5089());
            }
        } catch (class_1516 var2) {
            MinecraftClient.getInstance().getLogManager().severe(var2.toString());
            class_1491.method_5674(this.field_6370, 0);
        }
    }

    private void method_5678(List var1) {
        Collections.sort(var1, new class_1494(this, class_1491.method_5001(this.field_6370).getUsername(), null));
    }
}

