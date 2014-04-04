package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_5020;
import net.minecraft.client.class_5058;
import net.minecraft.client.class_5067;
import net.minecraft.client.class_5081;
import net.minecraft.client.class_5084;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
class class_5055 extends class_5020 {
    private final long field_22818;
    private final class_5081 field_22819;

    public class_5055(class_5054 var1, long var2, class_5081 var4) {
        this.field_22817 = var1;
        this.field_22818 = var2;
        this.field_22819 = var4;
    }

    @Override
    public void run() {
        Session var1 = class_5054.method_22238(this.field_22817).getSession();
        class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.6-pre2", MinecraftClient.getInstance().getNetworkProxy());
        String var3 = I18n.translate("mco.minigame.world.starting.screen.title");
        this.method_22053(var3);

        try {
            if (this.method_22054()) {
                return;
            }

            Boolean var4 = var2.method_22273(this.field_22818, this.field_22819.field_22898);
            Thread.sleep(2000L);
            if (var4) {
                class_5067 var5 = class_5054.method_22240(this.field_22817);
                var5.field_22859 = true;
                var5.field_22853 = this.field_22819.field_22898;
            }

            if (this.method_22054()) {
                return;
            }

            class_5054.method_22242(this.field_22817).setScreen(class_5054.method_22241(this.field_22817));
        } catch (class_5084 var6) {
            if (this.method_22054()) {
                return;
            }

            class_5054.method_22243().error("Couldn't start mini game!");
            this.method_22051(var6.toString());
        } catch (Exception var7) {
            if (this.method_22054()) {
                return;
            }

            class_5054.method_22243().error("Couldn't start mini game!");
            this.method_22051(var7.toString());
        }
    }
}

