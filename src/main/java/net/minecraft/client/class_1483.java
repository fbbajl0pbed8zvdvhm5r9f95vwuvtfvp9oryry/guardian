package net.minecraft.client;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
class class_1483 extends class_1489 {
    private final String field_5761;
    private final String field_5762;
    private final String field_5764;
    private final class_1625 field_6336;

    public class_1483(class_1482 var1, String var2, String var3, String var4, class_1625 var5) {
        this.field_5760 = var1;
        this.field_5761 = var2;
        this.field_5762 = var3;
        this.field_5764 = var4;
        this.field_6336 = var5;
    }

    @Override
    public void run() {
        String var1 = I18n.method_5933("mco.create.world.wait");
        this.method_4980(var1);
        class_1506 var2 = new class_1506(class_1482.method_4963(this.field_5760).getSession());

        try {
            if (this.field_6336 != null) {
                var2.method_5085(this.field_5761, this.field_5762, this.field_5764, this.field_6336.field_6390);
            } else {
                var2.method_5085(this.field_5761, this.field_5762, this.field_5764, "-1");
            }

            class_1482.method_4965(this.field_5760).setScreen(class_1482.method_4964(this.field_5760));
        } catch (class_1516 var4) {
            class_1482.method_5615(this.field_5760).getLogManager().severe(var4.toString());
            this.method_4978(var4.toString());
        } catch (UnsupportedEncodingException var5) {
            class_1482.method_5616(this.field_5760).getLogManager().warn("Realms: " + var5.getLocalizedMessage());
            this.method_4978(var5.getLocalizedMessage());
        } catch (IOException var6) {
            class_1482.method_5617(this.field_5760).getLogManager().warn("Realms: could not parse response");
            this.method_4978(var6.getLocalizedMessage());
        } catch (Exception var7) {
            this.method_4978(var7.getLocalizedMessage());
        }
    }
}

