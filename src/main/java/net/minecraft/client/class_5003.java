package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
class class_5003 implements Runnable {
    class_5003(class_5002 var1) {
        this.field_22563 = var1;
    }

    @Override
    public void run() {
        Session var1 = class_5002.method_21957(this.field_22563).getSession();
        class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.6-pre2", MinecraftClient.getInstance().getNetworkProxy());

        try {
            class_5002.method_21961(this.field_22563, var2.method_22275(class_5002.method_21964(this.field_22563)).field_22848);
            class_5002.method_21966(this.field_22563);
        } catch (class_5084 var4) {
            class_5002.method_21970().error("Couldn't request backups", var4);
        }
    }
}

