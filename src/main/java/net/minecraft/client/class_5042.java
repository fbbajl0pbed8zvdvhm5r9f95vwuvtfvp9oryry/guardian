package net.minecraft.client;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.TimerTask;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_5042 extends TimerTask {
    private class_5058 field_22982;

    private class_5042(class_5039 var1) {
        this.field_22775 = var1;
    }

    @Override
    public void run() {
        if (!class_5039.method_22432(this.field_22775)) {
            this.method_22438();
            this.method_22223();
            this.method_22437();
        }
    }

    private void method_22223() {
        try {
            if (class_5039.method_22435(this.field_22775) != null) {
                this.field_22982 = new class_5058(
                    class_5039.method_22435(this.field_22775).getSessionId(),
                    class_5039.method_22435(this.field_22775).getUsername(),
                    "1.7.2",
                    MinecraftClient.getInstance().getNetworkProxy()
                );
                List var1 = this.field_22982.method_22256().field_22876;
                if (var1 != null) {
                    this.method_22436(var1);
                    class_5039.method_22213(this.field_22775, var1);
                }
            }
        } catch (class_5084 var2) {
            class_5039.method_22218().error("Couldn't get server list", var2);
        } catch (IOException var3) {
            class_5039.method_22218().error("Couldn't parse response from server getting list");
        }
    }

    private void method_22437() {
        try {
            if (class_5039.method_22435(this.field_22775) != null) {
                int var1 = this.field_22982.method_22277();
                class_5039.method_22433(this.field_22775, var1);
            }
        } catch (class_5084 var2) {
            class_5039.method_22218().error("Couldn't get pending invite count", var2);
        }
    }

    private void method_22438() {
        try {
            if (class_5039.method_22435(this.field_22775) != null) {
                class_5058 var1 = new class_5058(
                    class_5039.method_22435(this.field_22775).getSessionId(),
                    class_5039.method_22435(this.field_22775).getUsername(),
                    "1.7.2",
                    MinecraftClient.getInstance().getNetworkProxy()
                );
                class_5039.method_22414(this.field_22775, var1.method_22418());
            }
        } catch (class_5084 var2) {
            class_5039.method_22218().error("Couldn't get token count", var2);
            class_5039.method_22414(this.field_22775, 0);
        }
    }

    private void method_22436(List var1) {
        Collections.sort(var1, new class_5069(this, class_5039.method_22435(this.field_22775).getUsername(), null));
    }
}

