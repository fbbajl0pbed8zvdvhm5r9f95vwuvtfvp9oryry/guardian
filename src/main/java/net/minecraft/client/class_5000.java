package net.minecraft.client;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
class class_5000 extends Thread {
    class_5000(TitleScreen var1, String var2) {
        super(var2);
        this.field_22546 = var1;
    }

    @Override
    public void run() {
        Session var1 = this.field_22546.field_22534.getSession();
        class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.6", MinecraftClient.getInstance().getNetworkProxy());
        boolean var3 = false;

        for (int var4 = 0; var4 < 3; var4++) {
            try {
                Boolean var5 = var2.method_22264();
                if (var5) {
                    TitleScreen.method_21948(this.field_22546);
                }

                TitleScreen.method_21949(var5);
            } catch (class_5085 var7) {
                var3 = true;
            } catch (class_5084 var8) {
                TitleScreen.method_21950().error("Couldn't connect to Realms: " + var8.toString());
            } catch (IOException var9) {
                TitleScreen.method_21950().error("Couldn't parse response connecting to Realms");
            }

            if (!var3) {
                break;
            }

            try {
                Thread.sleep(10000L);
            } catch (InterruptedException var6) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

