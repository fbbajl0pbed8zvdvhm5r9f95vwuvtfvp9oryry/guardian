package net.minecraft.client.gui.widget;

import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Formatting;

@Environment(EnvType.CLIENT)
class ServerListEntryWidget__23781818 implements Runnable {
    ServerListEntryWidget__23781818(ServerListEntryWidget var1) {
        this.server = var1;
    }

    @Override
    public void run() {
        try {
            ServerListEntryWidget.getServerListEntryWidgetScreen(this.server)
                .getServerListPinger()
                .add(ServerListEntryWidget.getServerListEntryWidgetServerData(this.server));
        } catch (UnknownHostException var2) {
            ServerListEntryWidget.getServerListEntryWidgetServerData(this.server).ping = -1L;
            ServerListEntryWidget.getServerListEntryWidgetServerData(this.server).motd = Formatting.DARK_RED + "Can't resolve hostname";
        } catch (Exception var3) {
            ServerListEntryWidget.getServerListEntryWidgetServerData(this.server).ping = -1L;
            ServerListEntryWidget.getServerListEntryWidgetServerData(this.server).motd = Formatting.DARK_RED + "Can't connect to server.";
        }
    }
}

