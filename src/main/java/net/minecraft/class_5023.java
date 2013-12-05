package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_5039;
import net.minecraft.client.class_5058;
import net.minecraft.client.class_5084;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
class class_5023 implements Runnable {
    private class_5023(class_5039 var1) {
        this.field_22692 = var1;
    }

    @Override
    public void run() {
        if (class_5039.method_22205(this.field_22692)) {
            this.method_22416();
        }
    }

    private void method_22416() {
        try {
            Session var1 = MinecraftClient.getInstance().getSession();
            if (var1 != null) {
                class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "13w49a", MinecraftClient.getInstance().getNetworkProxy());
                class_5039.method_22414(this.field_22692, var2.method_22418());
                class_5039.method_22212(this.field_22692).put(class_5043.UNUSED_TOKENS.toString(), true);
            }
        } catch (class_5084 var3) {
            class_5039.method_22218().error("Couldn't get token count", var3);
            class_5039.method_22414(this.field_22692, 0);
        }
    }
}

