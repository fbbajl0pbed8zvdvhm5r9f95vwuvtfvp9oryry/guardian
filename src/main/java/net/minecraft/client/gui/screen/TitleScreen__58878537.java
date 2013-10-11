package net.minecraft.client.gui.screen;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.RetryOperationException;

@Environment(EnvType.CLIENT)
class TitleScreen__58878537 extends Thread {
    TitleScreen__58878537(TitleScreen var1, String var2) {
        super(var2);
        this.f_82811544 = var1;
    }

    @Override
    public void run() {
        Session var1 = TitleScreen.m_41273793(this.f_82811544).getSession();
        RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "13w41b", Minecraft.getInstance().getNetworkProxy());
        boolean var3 = false;

        for (int var4 = 0; var4 < 3; var4++) {
            try {
                Boolean var5 = var2.mcoEnabled();
                if (var5) {
                    TitleScreen.m_40715113(this.f_82811544);
                }

                TitleScreen.setMcoEnabled(var5);
            } catch (RetryOperationException var7) {
                var3 = true;
            } catch (RealmsException var8) {
                TitleScreen.getLogger().error("Couldn't connect to Realms");
            } catch (IOException var9) {
                TitleScreen.getLogger().error("Couldn't parse response connecting to Realms");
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

