package net.minecraft.client;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.TitleScreen;

@Environment(EnvType.CLIENT)
class class_1534 extends Thread {
    class_1534(TitleScreen var1) {
        this.field_6033 = var1;
    }

    @Override
    public void run() {
        class_1506 var1 = new class_1506(TitleScreen.method_5996(this.field_6033).getSession());
        boolean var2 = false;

        for (int var3 = 0; var3 < 3; var3++) {
            try {
                Boolean var4 = var1.method_5086();
                if (var4) {
                    TitleScreen.method_5998(this.field_6033);
                }

                TitleScreen.method_5256(var4);
            } catch (class_1517 var6) {
                var2 = true;
            } catch (class_1516 var7) {
                TitleScreen.method_5999(this.field_6033).getLogManager().severe(var7.toString());
            } catch (IOException var8) {
                TitleScreen.method_6000(this.field_6033).getLogManager().warn("Realms: could not parse response");
            }

            if (!var2) {
                break;
            }

            try {
                Thread.sleep(10000L);
            } catch (InterruptedException var5) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

