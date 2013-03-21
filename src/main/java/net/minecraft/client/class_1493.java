package net.minecraft.client;

import java.io.IOException;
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
        Collections.sort(var1, new class_1494(this, class_1491.method_5001(this.field_5828).username, null));
    }
}

