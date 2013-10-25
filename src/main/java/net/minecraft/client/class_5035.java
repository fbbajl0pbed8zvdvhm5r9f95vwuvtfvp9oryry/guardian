package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
class class_5035 extends Thread {
    class_5035(class_5034 var1, String var2) {
        super(var2);
        this.field_22759 = var1;
    }

    @Override
    public void run() {
        Session var1 = class_5034.method_22187(this.field_22759).getSession();
        class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.2", MinecraftClient.getInstance().getNetworkProxy());

        try {
            class_5034.method_22189(this.field_22759, var2.method_22280().field_22883);
        } catch (class_5084 var4) {
            class_5034.method_22195().error("Couldn't list invites");
        }
    }
}

