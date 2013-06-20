package net.minecraft.client.gui.screen;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.RetryOperationException;

@Environment(EnvType.CLIENT)
class TitleScreen__58878537 extends Thread {
    TitleScreen__58878537(TitleScreen var1) {
        this.f_82811544 = var1;
    }

    @Override
    public void run() {
        RealmsClient var1 = new RealmsClient(TitleScreen.m_41273793(this.f_82811544).getSession());
        boolean var2 = false;

        for (int var3 = 0; var3 < 3; var3++) {
            try {
                Boolean var4 = var1.mcoEnabled();
                if (var4) {
                    TitleScreen.m_40715113(this.f_82811544);
                }

                TitleScreen.setMcoEnabled(var4);
            } catch (RetryOperationException var6) {
                var2 = true;
            } catch (RealmsException var7) {
                TitleScreen.m_53839390(this.f_82811544).getLogger().severe(var7.toString());
            } catch (IOException var8) {
                TitleScreen.m_00896427(this.f_82811544).getLogger().warning("Realms: could not parse response");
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

