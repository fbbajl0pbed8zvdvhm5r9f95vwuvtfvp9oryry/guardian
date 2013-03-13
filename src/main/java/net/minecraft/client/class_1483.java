package net.minecraft.client;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Language;

@Environment(EnvType.CLIENT)
class class_1483 extends class_1489 {
    private final String field_5761;
    private final String field_5762;
    private final String field_5763;

    public class_1483(class_1482 var1, String var2, String var3, String var4) {
        this.field_5760 = var1;
        this.field_5761 = var2;
        this.field_5762 = var3;
        this.field_5763 = var4;
    }

    @Override
    public void run() {
        String var1 = Language.getInstance().translate("mco.create.world.wait");
        this.method_4980(var1);
        class_1506 var2 = new class_1506(class_1482.method_4963(this.field_5760).session);

        try {
            var2.method_5085(this.field_5761, this.field_5762, this.field_5763);
            class_1482.method_4965(this.field_5760).openScreen(class_1482.method_4964(this.field_5760));
        } catch (class_1516 var4) {
            this.method_4978(var4.field_5924);
        } catch (UnsupportedEncodingException var5) {
        } catch (IOException var6) {
        } catch (Exception var7) {
            this.method_4978("Failed");
        }
    }
}

