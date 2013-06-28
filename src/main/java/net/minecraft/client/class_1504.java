package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
class class_1504 extends class_1489 {
    private final long field_5887;
    private final String field_5888;
    private final class_1625 field_6374;

    public class_1504(class_1503 var1, long var2, String var4, class_1625 var5) {
        this.field_5886 = var1;
        this.field_5887 = var2;
        this.field_5888 = var4;
        this.field_6374 = var5;
    }

    @Override
    public void run() {
        class_1506 var1 = new class_1506(this.method_4979().getSession());
        String var2 = I18n.method_5933("mco.reset.world.resetting.screen.title");
        this.method_4980(var2);

        try {
            if (this.field_6374 != null) {
                var1.method_5693(this.field_5887, this.field_6374.field_6390);
            } else {
                var1.method_5091(this.field_5887, this.field_5888);
            }

            class_1503.method_5076(this.field_5886).setScreen(class_1503.method_5075(this.field_5886));
        } catch (class_1516 var4) {
            class_1503.method_5682(this.field_5886).getLogManager().severe(var4.toString());
            this.method_4978(var4.toString());
        } catch (Exception var5) {
            class_1503.method_5683(this.field_5886).getLogManager().warn("Realms: ");
            this.method_4978(var5.toString());
        }
    }
}

