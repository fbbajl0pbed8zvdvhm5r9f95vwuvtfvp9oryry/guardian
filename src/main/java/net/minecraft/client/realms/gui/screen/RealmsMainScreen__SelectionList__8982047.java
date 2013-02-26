package net.minecraft.client.realms.gui.screen;

import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.dto.RealmsServer;

@Environment(EnvType.CLIENT)
class RealmsMainScreen__SelectionList__8982047 extends Thread {
    RealmsMainScreen__SelectionList__8982047(RealmsMainScreen__SelectionList var1, RealmsServer var2) {
        this.f_6230815 = var1;
        this.f_3727164 = var2;
    }

    @Override
    public void run() {
        try {
            long var1 = System.nanoTime();
            RealmsMainScreen.m_8737461(this.f_6230815.f_8503798, this.f_3727164);
            long var3 = System.nanoTime();
            this.f_3727164.f_8809800 = (var3 - var1) / 1000000L;
        } catch (UnknownHostException var28) {
            this.f_3727164.f_8809800 = -1L;
        } catch (SocketTimeoutException var29) {
            this.f_3727164.f_8809800 = -1L;
        } catch (ConnectException var30) {
            this.f_3727164.f_8809800 = -1L;
        } catch (IOException var31) {
            this.f_3727164.f_8809800 = -1L;
        } catch (Exception var32) {
            this.f_3727164.f_8809800 = -1L;
        } finally {
            synchronized (RealmsMainScreen.m_8056579()) {
                RealmsMainScreen.m_2885057();
            }
        }
    }
}

