package net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen__ServerListWidget$net.minecraft.client.gui.screen.multiplayer;

import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen__ServerListWidget;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.text.Formatting;

@Environment(EnvType.CLIENT)
class MultiplayerScreen__ServerListWidget__1 extends Thread {
    MultiplayerScreen__ServerListWidget__1(MultiplayerScreen__ServerListWidget var1, ServerListEntry var2) {
        this.f_7499062 = var1;
        this.f_6610468 = var2;
    }

    @Override
    public void run() {
        try {
            this.f_6610468.motd = Formatting.DARK_GRAY + "Polling..";
            long var1 = System.nanoTime();
            MultiplayerScreen.m_6966555(this.f_6610468);
            long var3 = System.nanoTime();
            this.f_6610468.ping = (var3 - var1) / 1000000L;
        } catch (UnknownHostException var28) {
            this.f_6610468.ping = -1L;
            this.f_6610468.motd = Formatting.DARK_RED + "Can't resolve hostname";
        } catch (SocketTimeoutException var29) {
            this.f_6610468.ping = -1L;
            this.f_6610468.motd = Formatting.DARK_RED + "Can't reach server";
        } catch (ConnectException var30) {
            this.f_6610468.ping = -1L;
            this.f_6610468.motd = Formatting.DARK_RED + "Can't reach server";
        } catch (IOException var31) {
            this.f_6610468.ping = -1L;
            this.f_6610468.motd = Formatting.DARK_RED + "Communication error";
        } catch (Exception var32) {
            this.f_6610468.ping = -1L;
            this.f_6610468.motd = "ERROR: " + var32.getClass();
        } finally {
            synchronized (MultiplayerScreen.m_3202345()) {
                MultiplayerScreen.m_8478299();
            }
        }
    }
}

