package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
class class_5052 extends class_5020 {
    private final long field_22806;
    private final String field_22807;
    private final class_5081 field_22808;

    public class_5052(class_5051 var1, long var2, String var4, class_5081 var5) {
        this.field_22805 = var1;
        this.field_22806 = var2;
        this.field_22807 = var4;
        this.field_22808 = var5;
    }

    @Override
    public void run() {
        Session var1 = class_5051.method_22231(this.field_22805).getSession();
        class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.6-pre2", MinecraftClient.getInstance().getNetworkProxy());
        String var3 = I18n.translate("mco.reset.world.resetting.screen.title");
        this.method_22053(var3);

        try {
            if (this.method_22054()) {
                return;
            }

            if (this.field_22808 != null) {
                var2.method_22285(this.field_22806, this.field_22808.field_22898);
            } else {
                var2.method_22282(this.field_22806, this.field_22807);
            }

            if (this.method_22054()) {
                return;
            }

            class_5051.method_22234(this.field_22805).setScreen(class_5051.method_22233(this.field_22805));
        } catch (class_5084 var5) {
            if (this.method_22054()) {
                return;
            }

            class_5051.method_22235().error("Couldn't reset world");
            this.method_22051(var5.toString());
        } catch (Exception var6) {
            if (this.method_22054()) {
                return;
            }

            class_5051.method_22235().error("Couldn't reset world");
            this.method_22051(var6.toString());
        }
    }
}

