package net.minecraft.client;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TimerTask;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_1493 extends TimerTask {
    class_1506 field_5827;

    private class_1493(class_1491 var1) {
        this.field_5828 = var1;
        this.field_5827 = new class_1506(class_1491.method_5001(this.field_5828));
    }

    @Override
    public void run() {
        if (!class_1491.method_5005(this.field_5828)) {
            this.method_5009();
        }
    }

    private void method_5009() {
        try {
            List var1 = this.field_5827.method_5079().field_5922;
            this.method_5010(var1);
            class_1491.method_5002(this.field_5828, var1);
        } catch (class_1516 var2) {
        } catch (IOException var3) {
            System.err.println(var3);
        }
    }

    private void method_5010(List var1) {
        ArrayList var2 = new ArrayList();
        ArrayList var3 = new ArrayList();

        for (class_1513 var5 : var1) {
            if (var5.field_5908.equals(class_1491.method_5001(this.field_5828).username)) {
                var2.add(var5);
            } else {
                var3.add(var5);
            }
        }

        Collections.sort(var2);
        Collections.sort(var3);
        var1.clear();
        var1.addAll(var2);
        var1.addAll(var3);
    }
}

