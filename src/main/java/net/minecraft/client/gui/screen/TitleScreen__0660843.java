package net.minecraft.client.gui.screen;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.RetryOperationException;

@Environment(EnvType.CLIENT)
class TitleScreen__0660843 extends Thread {
    TitleScreen__0660843(TitleScreen var1) {
        this.f_5484985 = var1;
    }

    @Override
    public void run() {
        RealmsClient var1 = new RealmsClient(TitleScreen.m_7537322(this.f_5484985).getSession());
        boolean var2 = false;

        for (int var3 = 0; var3 < 3; var3++) {
            try {
                Boolean var4 = var1.mcoEnabled();
                if (var4) {
                    TitleScreen.m_7366561(this.f_5484985);
                }

                TitleScreen.setMcoEnabled(var4);
            } catch (RetryOperationException var6) {
                var2 = true;
            } catch (RealmsException var7) {
                TitleScreen.m_6592191(this.f_5484985).getLogger().severe(var7.toString());
            } catch (IOException var8) {
                TitleScreen.m_6733313(this.f_5484985).getLogger().warning("Realms: could not parse response");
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

