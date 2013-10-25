package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
class class_5094 extends Thread {
    class_5094(class_5022 var1, String var2) {
        super(var2);
        this.field_22950 = var1;
    }

    @Override
    public void run() {
        Session var1 = class_5022.method_22073(this.field_22950).getSession();
        class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.2", MinecraftClient.getInstance().getNetworkProxy());

        try {
            class_5022.method_22076(this.field_22950, var2.method_22271().field_22903);
        } catch (class_5084 var4) {
            class_5022.method_22082().error("Couldn't fetch templates");
        }
    }
}

