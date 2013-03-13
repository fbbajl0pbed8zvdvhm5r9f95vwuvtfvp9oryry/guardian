package net.minecraft.client;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.util.Language;

@Environment(EnvType.CLIENT)
class class_1535 extends Thread {
    class_1535(TitleScreen var1, Language var2, int var3, int var4) {
        this.titleScreen = var1;
        this.language = var2;
        this.field_6035 = var3;
        this.field_6036 = var4;
    }

    @Override
    public void run() {
        class_1506 var1 = new class_1506(TitleScreen.method_5272(this.titleScreen).session);
        boolean var2 = false;

        for (int var3 = 0; var3 < 3; var3++) {
            try {
                Boolean var4 = var1.method_5086();
                if (var4) {
                    TitleScreen.method_5253(this.titleScreen, this.language, this.field_6035, this.field_6036);
                }

                TitleScreen.method_5256(var4);
            } catch (class_1517 var6) {
                var2 = true;
            } catch (class_1516 var7) {
            } catch (IOException var8) {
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

