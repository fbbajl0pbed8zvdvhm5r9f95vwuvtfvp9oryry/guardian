package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5044;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
class class_5030 implements Runnable {
    class_5030(class_5029 var1) {
        this.field_22740 = var1;
    }

    @Override
    public void run() {
        try {
            class_5067 var1 = class_5029.method_22121(this.field_22740, class_5029.method_22118(this.field_22740));
            if (var1 != null) {
                Session var2 = class_5029.method_22126(this.field_22740).getSession();
                class_5058 var3 = new class_5058(var2.getSessionId(), var2.getUsername(), "1.7.6-pre2", MinecraftClient.getInstance().getNetworkProxy());
                class_5029.method_22151().method_22209(var1);
                class_5029.method_22133(this.field_22740).remove(var1);
                var3.method_22272(var1.field_22850);
                class_5029.method_22151().method_22209(var1);
                class_5029.method_22133(this.field_22740).remove(var1);
                class_5029.method_22139(this.field_22740);
            }
        } catch (class_5084 var4) {
            class_5029.method_22158().error("Couldn't configure world");
            class_5029.method_22144(this.field_22740).setScreen(new class_5044(var4, this.field_22740));
        }
    }
}

