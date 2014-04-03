package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5044;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
class class_5005 extends class_5020 {
    private final class_5065 field_22566;

    private class_5005(class_5002 var1, class_5065 var2) {
        this.field_22565 = var1;
        this.field_22566 = var2;
    }

    @Override
    public void run() {
        this.method_22053(I18n.translate("mco.backup.restoring"));

        try {
            if (this.method_22054()) {
                return;
            }

            Session var1 = class_5002.method_21967(this.field_22565).getSession();
            class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.6-pre1", MinecraftClient.getInstance().getNetworkProxy());
            var2.method_22269(class_5002.method_21964(this.field_22565), this.field_22566.field_22842);

            try {
                Thread.sleep(1000L);
            } catch (InterruptedException var4) {
                Thread.currentThread().interrupt();
            }

            if (this.method_22054()) {
                return;
            }

            this.method_22052().setScreen(class_5002.method_21968(this.field_22565));
        } catch (class_5084 var5) {
            if (this.method_22054()) {
                return;
            }

            class_5002.method_21970().error("Couldn't restore backup");
            class_5002.method_21969(this.field_22565).setScreen(new class_5044(var5, class_5002.method_21968(this.field_22565)));
        } catch (Exception var6) {
            if (this.method_22054()) {
                return;
            }

            class_5002.method_21970().error("Couldn't restore backup");
            this.method_22051(var6.getLocalizedMessage());
        }
    }
}

