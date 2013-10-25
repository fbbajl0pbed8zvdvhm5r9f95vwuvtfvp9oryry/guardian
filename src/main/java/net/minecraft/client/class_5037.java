package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
class class_5037 extends Thread {
    class_5037(class_5034 var1, String var2) {
        super(var2);
        this.field_22761 = var1;
    }

    @Override
    public void run() {
        try {
            Session var1 = class_5034.method_22194(this.field_22761).getSession();
            class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.2", MinecraftClient.getInstance().getNetworkProxy());
            var2.method_22262(((class_5074)class_5034.method_22192(this.field_22761).get(class_5034.method_22191(this.field_22761))).field_22879);
            class_5034.method_22193(this.field_22761);
        } catch (class_5084 var3) {
            class_5034.method_22195().error("Couldn't accept invite");
        }
    }
}

