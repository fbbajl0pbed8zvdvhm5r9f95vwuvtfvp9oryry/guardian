package net.minecraft.client;

import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.util.Formatting;

@Environment(EnvType.CLIENT)
class class_378 extends Thread {
    class_378(class_377 var1, ServerInfo var2) {
        this.field_1202 = var1;
        this.field_1201 = var2;
    }

    @Override
    public void run() {
        try {
            this.field_1201.label = Formatting.DARK_GRAY + "Polling..";
            long var1 = System.nanoTime();
            MultiplayerScreen.method_1001(this.field_1201);
            long var3 = System.nanoTime();
            this.field_1201.ping = (var3 - var1) / 1000000L;
        } catch (UnknownHostException var28) {
            this.field_1201.ping = -1L;
            this.field_1201.label = Formatting.DARK_RED + "Can't resolve hostname";
        } catch (SocketTimeoutException var29) {
            this.field_1201.ping = -1L;
            this.field_1201.label = Formatting.DARK_RED + "Can't reach server";
        } catch (ConnectException var30) {
            this.field_1201.ping = -1L;
            this.field_1201.label = Formatting.DARK_RED + "Can't reach server";
        } catch (IOException var31) {
            this.field_1201.ping = -1L;
            this.field_1201.label = Formatting.DARK_RED + "Communication error";
        } catch (Exception var32) {
            this.field_1201.ping = -1L;
            this.field_1201.label = "ERROR: " + var32.getClass();
        } finally {
            synchronized (MultiplayerScreen.method_1014()) {
                MultiplayerScreen.method_1017();
            }
        }
    }
}

