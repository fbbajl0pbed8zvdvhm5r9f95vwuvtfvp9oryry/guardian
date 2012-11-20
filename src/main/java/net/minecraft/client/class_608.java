package net.minecraft.client;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ServerEntry;
import net.minecraft.server.LanServerPinger;

@Environment(EnvType.CLIENT)
public class class_608 {
    private ArrayList field_2225 = new ArrayList();
    boolean field_2224;

    public synchronized boolean method_1658() {
        return this.field_2224;
    }

    public synchronized void method_1660() {
        this.field_2224 = false;
    }

    public synchronized List method_1661() {
        return Collections.unmodifiableList(this.field_2225);
    }

    public synchronized void method_1659(String var1, InetAddress var2) {
        String var3 = LanServerPinger.parseAnnouncementMotd(var1);
        String var4 = LanServerPinger.parseAnnouncementAddressPort(var1);
        if (var4 != null) {
            int var5 = var4.indexOf(58);
            if (var5 > 0) {
                var4 = var2.getHostAddress() + var4.substring(var5);
            }

            boolean var6 = false;

            for (ServerEntry var8 : this.field_2225) {
                if (var8.getAddress().equals(var4)) {
                    var8.updateTime();
                    var6 = true;
                    break;
                }
            }

            if (!var6) {
                this.field_2225.add(new ServerEntry(var3, var4));
                this.field_2224 = true;
            }
        }
    }
}

