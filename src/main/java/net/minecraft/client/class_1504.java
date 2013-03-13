package net.minecraft.client;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Language;

@Environment(EnvType.CLIENT)
class class_1504 extends class_1489 {
    private final long field_5887;

    public class_1504(class_1503 var1, long var2) {
        this.field_5886 = var1;
        this.field_5887 = var2;
    }

    @Override
    public void run() {
        class_1506 var1 = new class_1506(this.method_4979().session);
        String var2 = Language.getInstance().translate("mco.reset.world.resetting.screen.title");
        this.method_4980(var2);

        try {
            var1.method_5091(this.field_5887);
            class_1503.method_5076(this.field_5886).openScreen(class_1503.method_5075(this.field_5886));
        } catch (class_1516 var4) {
            this.method_4978(var4.field_5924);
        } catch (IOException var5) {
        }
    }
}

