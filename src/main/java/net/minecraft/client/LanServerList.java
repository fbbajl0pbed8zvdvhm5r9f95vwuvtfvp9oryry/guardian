package net.minecraft.client;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.integrated.LanServerPinger;

@Environment(EnvType.CLIENT)
public class LanServerList {
    private ArrayList servers = new ArrayList();
    boolean hasServers;

    public synchronized boolean hasServers() {
        return this.hasServers;
    }

    public synchronized void refresh() {
        this.hasServers = false;
    }

    public synchronized List getServers() {
        return Collections.unmodifiableList(this.servers);
    }

    public synchronized void add(String var1, InetAddress var2) {
        String var3 = LanServerPinger.parseMotd(var1);
        String var4 = LanServerPinger.parsePort(var1);
        if (var4 != null) {
            var4 = var2.getHostAddress() + ":" + var4;
            boolean var5 = false;

            for (LanServer var7 : this.servers) {
                if (var7.getPort().equals(var4)) {
                    var7.ping();
                    var5 = true;
                    break;
                }
            }

            if (!var5) {
                this.servers.add(new LanServer(var3, var4));
                this.hasServers = true;
            }
        }
    }
}

