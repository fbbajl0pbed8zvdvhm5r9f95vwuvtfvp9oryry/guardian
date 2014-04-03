package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_5022;
import net.minecraft.client.class_5058;
import net.minecraft.client.class_5084;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
class class_5023 implements Runnable {
    class_5023(class_5022 var1, boolean var2) {
        this.field_22692 = var1;
        this.field_22691 = var2;
    }

    @Override
    public void run() {
        Session var1 = class_5022.method_22073(this.field_22692).getSession();
        class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.6-pre1", MinecraftClient.getInstance().getNetworkProxy());

        try {
            if (this.field_22691) {
                class_5022.method_22076(this.field_22692, var2.method_22274().field_22903);
            } else {
                class_5022.method_22076(this.field_22692, var2.method_22271().field_22903);
            }
        } catch (class_5084 var4) {
            class_5022.method_22082().error("Couldn't fetch templates");
        }
    }
}

