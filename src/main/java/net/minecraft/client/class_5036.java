package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
class class_5036 extends Thread {
    class_5036(class_5034 var1, String var2) {
        super(var2);
        this.field_22760 = var1;
    }

    @Override
    public void run() {
        try {
            Session var1 = class_5034.method_22190(this.field_22760).getSession();
            class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.2", MinecraftClient.getInstance().getNetworkProxy());
            var2.method_22266(((class_5074)class_5034.method_22192(this.field_22760).get(class_5034.method_22191(this.field_22760))).field_22879);
            class_5034.method_22193(this.field_22760);
        } catch (class_5084 var3) {
            class_5034.method_22195().error("Couldn't reject invite");
        }
    }
}

