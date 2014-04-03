package net.minecraft.client;

import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5043;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
class class_5042 implements Runnable {
    private class_5042(class_5039 var1) {
        this.field_22775 = var1;
    }

    @Override
    public void run() {
        if (class_5039.method_22205(this.field_22775)) {
            this.method_22223();
        }
    }

    private void method_22223() {
        try {
            Session var1 = MinecraftClient.getInstance().getSession();
            if (var1 != null) {
                class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.6-pre1", MinecraftClient.getInstance().getNetworkProxy());
                List var3 = var2.method_22256().field_22876;
                if (var3 != null) {
                    class_5039.method_22207(this.field_22775, var3);
                    class_5039.method_22213(this.field_22775, var3);
                    class_5039.method_22212(this.field_22775).put(class_5043.SERVER_LIST.toString(), true);
                }
            }
        } catch (class_5084 var4) {
            class_5039.method_22218().error("Couldn't get server list", var4);
        } catch (IOException var5) {
            class_5039.method_22218().error("Couldn't parse response from server getting list");
        }
    }
}

