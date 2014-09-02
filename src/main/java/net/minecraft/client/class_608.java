package net.minecraft.client;

import com.google.common.collect.Lists;
import java.net.InetAddress;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ServerEntry;
import net.minecraft.server.LanServerPinger;

@Environment(EnvType.CLIENT)
public class class_608 {
    private List field_11344 = Lists.newArrayList();
    boolean field_2224;

    public synchronized boolean method_1658() {
        return this.field_2224;
    }

    public synchronized void method_1660() {
        this.field_2224 = false;
    }

    public synchronized List method_1661() {
        return Collections.unmodifiableList(this.field_11344);
    }

    public synchronized void method_1659(String var1, InetAddress var2) {
        String var3 = LanServerPinger.parseAnnouncementMotd(var1);
        String var4 = LanServerPinger.parseAnnouncementAddressPort(var1);
        if (var4 != null) {
            var4 = var2.getHostAddress() + ":" + var4;
            boolean var5 = false;

            for (ServerEntry var7 : this.field_11344) {
                if (var7.getAddress().equals(var4)) {
                    var7.updateTime();
                    var5 = true;
                    break;
                }
            }

            if (!var5) {
                this.field_11344.add(new ServerEntry(var3, var4));
                this.field_2224 = true;
            }
        }
    }
}

