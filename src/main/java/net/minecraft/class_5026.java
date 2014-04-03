package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_5020;
import net.minecraft.client.class_5058;
import net.minecraft.client.class_5084;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
class class_5026 extends class_5020 {
    public class_5026(class_5025 var1) {
        this.field_22700 = var1;
    }

    @Override
    public void run() {
        Session var1 = class_5025.method_22090(this.field_22700).getSession();
        class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.6-pre1", MinecraftClient.getInstance().getNetworkProxy());
        String var3 = I18n.translate("mco.minigame.world.restore");
        this.method_22053(var3);

        try {
            boolean var4 = var2.method_22278(class_5025.method_22092(this.field_22700).field_22850);
            Thread.sleep(2000L);
            if (var4) {
                class_5025.method_22092(this.field_22700).field_22859 = false;
                class_5025.method_22092(this.field_22700).field_22853 = "";
                this.method_22055();
            }

            class_5025.method_22094(this.field_22700).setScreen(class_5025.method_22093(this.field_22700));
        } catch (class_5084 var5) {
            if (this.method_22054()) {
                return;
            }

            class_5025.method_22095().error("Couldn't start mini game!");
            this.method_22051(var5.toString());
        } catch (Exception var6) {
            if (this.method_22054()) {
                return;
            }

            class_5025.method_22095().error("Couldn't start mini game!");
            this.method_22051(var6.toString());
        }
    }
}

