package net.minecraft.client;

import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ServerEntry;
import net.minecraft.util.Formatting;

@Environment(EnvType.CLIENT)
class class_1826 implements Runnable {
    class_1826(ServerEntry var1) {
        this.field_7839 = var1;
    }

    @Override
    public void run() {
        try {
            ServerEntry.method_6790(this.field_7839).getServerListPinger().add(ServerEntry.method_6788(this.field_7839));
        } catch (UnknownHostException var2) {
            ServerEntry.method_6788(this.field_7839).ping = -1L;
            ServerEntry.method_6788(this.field_7839).label = Formatting.DARK_RED + "Can't resolve hostname";
        } catch (Exception var3) {
            ServerEntry.method_6788(this.field_7839).ping = -1L;
            ServerEntry.method_6788(this.field_7839).label = Formatting.DARK_RED + "Can't connect to server.";
        }
    }
}

