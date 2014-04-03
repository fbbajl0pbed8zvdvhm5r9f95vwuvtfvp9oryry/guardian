package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_5039;
import net.minecraft.client.class_5058;
import net.minecraft.client.class_5084;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
class class_5041 implements Runnable {
    private class_5041(class_5039 var1) {
        this.field_22774 = var1;
    }

    @Override
    public void run() {
        if (class_5039.method_22205(this.field_22774)) {
            this.method_22222();
        }
    }

    private void method_22222() {
        try {
            Session var1 = MinecraftClient.getInstance().getSession();
            if (var1 != null) {
                class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.6-pre1", MinecraftClient.getInstance().getNetworkProxy());
                class_5039.method_22206(this.field_22774, var2.method_22277());
                class_5039.method_22212(this.field_22774).put(class_5043.PENDING_INVITE.toString(), true);
            }
        } catch (class_5084 var3) {
            class_5039.method_22218().error("Couldn't get pending invite count", var3);
        }
    }
}

