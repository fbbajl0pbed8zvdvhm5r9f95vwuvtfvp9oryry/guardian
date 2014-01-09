package net.minecraft.client.network;

import com.google.common.collect.Lists;
import java.net.InetAddress;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.integrated.LanServerPinger;

@Environment(EnvType.CLIENT)
public class LanServerQueryManager__LanServerList {
    private List servers = Lists.newArrayList();
    boolean dirty;

    public synchronized boolean needsUpdate() {
        return this.dirty;
    }

    public synchronized void markClean() {
        this.dirty = false;
    }

    public synchronized List getServers() {
        return Collections.unmodifiableList(this.servers);
    }

    public synchronized void addServer(String var1, InetAddress var2) {
        String var3 = LanServerPinger.parseMotd(var1);
        String var4 = LanServerPinger.parsePort(var1);
        if (var4 != null) {
            var4 = var2.getHostAddress() + ":" + var4;
            boolean var5 = false;

            for (LanServerQueryManager__LanServer var7 : this.servers) {
                if (var7.getPort().equals(var4)) {
                    var7.tick();
                    var5 = true;
                    break;
                }
            }

            if (!var5) {
                this.servers.add(new LanServerQueryManager__LanServer(var3, var4));
                this.dirty = true;
            }
        }
    }
}

