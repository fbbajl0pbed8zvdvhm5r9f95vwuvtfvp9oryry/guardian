package net.minecraft.client.realms.gui.screen;

import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.dto.RealmsServer;

@Environment(EnvType.CLIENT)
class RealmsMainScreen__SelectionList__19876515 extends Thread {
    RealmsMainScreen__SelectionList__19876515(RealmsMainScreen__SelectionList var1, String var2, RealmsServer var3) {
        super(var2);
        this.f_78789331 = var1;
        this.f_35541121 = var3;
    }

    @Override
    public void run() {
        try {
            if (!this.f_35541121.f_59827928) {
                this.f_35541121.f_59827928 = true;
                this.f_35541121.f_87219316 = -2L;
                this.f_35541121.serverName = "";
                RealmsMainScreen.m_22198530();
                long var1 = System.nanoTime();
                RealmsMainScreen.m_41819706(this.f_78789331.f_38363588, this.f_35541121);
                long var3 = System.nanoTime();
                this.f_35541121.f_87219316 = (var3 - var1) / 1000000L;
            } else if (this.f_35541121.f_31053852) {
                this.f_35541121.f_31053852 = false;
                RealmsMainScreen.m_41819706(this.f_78789331.f_38363588, this.f_35541121);
            }
        } catch (UnknownHostException var28) {
            this.f_35541121.f_87219316 = -1L;
        } catch (SocketTimeoutException var29) {
            this.f_35541121.f_87219316 = -1L;
        } catch (ConnectException var30) {
            this.f_35541121.f_87219316 = -1L;
        } catch (IOException var31) {
            this.f_35541121.f_87219316 = -1L;
        } catch (Exception var32) {
            this.f_35541121.f_87219316 = -1L;
        } finally {
            synchronized (RealmsMainScreen.m_96401847()) {
                RealmsMainScreen.m_25327352();
            }
        }
    }
}

