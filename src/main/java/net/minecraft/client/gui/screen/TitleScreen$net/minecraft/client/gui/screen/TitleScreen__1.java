package net.minecraft.client.gui.screen.TitleScreen$net.minecraft.client.gui.screen;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.RetryOperationException;
import net.minecraft.locale.Language;

@Environment(EnvType.CLIENT)
class TitleScreen__1 extends Thread {
    TitleScreen__1(TitleScreen var1, Language var2, int var3, int var4) {
        this.f_5484985 = var1;
        this.f_0312439 = var2;
        this.f_4333516 = var3;
        this.f_4895642 = var4;
    }

    @Override
    public void run() {
        RealmsClient var1 = new RealmsClient(TitleScreen.m_7537322(this.f_5484985).session.id);
        boolean var2 = false;

        for (int var3 = 0; var3 < 3; var3++) {
            try {
                Boolean var4 = var1.mcoEnabled();
                if (var4) {
                    TitleScreen.m_1079763(this.f_5484985, this.f_0312439, this.f_4333516, this.f_4895642);
                }

                TitleScreen.setMcoEnabled(var4);
            } catch (RetryOperationException var6) {
                var2 = true;
            } catch (RealmsException var7) {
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

