package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
class class_1606 extends class_1489 {
    private final class_1621 field_6331;

    private class_1606(class_1603 var1, class_1621 var2) {
        this.field_6330 = var1;
        this.field_6331 = var2;
    }

    @Override
    public void run() {
        this.method_4980(I18n.method_5933("mco.backup.restoring"));

        try {
            class_1506 var1 = new class_1506(this.method_4979().getSession());
            var1.method_5690(class_1603.method_5600(this.field_6330), this.field_6331.field_6379);

            try {
                Thread.sleep(1000L);
            } catch (InterruptedException var3) {
                Thread.currentThread().interrupt();
            }

            this.method_4979().setScreen(class_1603.method_5602(this.field_6330));
        } catch (class_1516 var4) {
            class_1603.method_5603(this.field_6330).getLogManager().severe(var4.toString());
            this.method_4978(var4.toString());
        } catch (Exception var5) {
            this.method_4978(var5.getLocalizedMessage());
        }
    }
}

