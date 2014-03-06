package net.minecraft.server;

import com.google.gson.JsonObject;
import java.io.File;
import java.net.SocketAddress;

public class IpBans extends StoredUserList {
    public IpBans(File var1) {
        super(var1);
    }

    @Override
    protected StoredUserEntry deserialize(JsonObject var1) {
        return new IpBanEntry(var1);
    }

    public boolean isBanned(SocketAddress var1) {
        String var2 = this.getIp(var1);
        return this.contains(var2);
    }

    public IpBanEntry get(SocketAddress var1) {
        String var2 = this.getIp(var1);
        return (IpBanEntry)this.get(var2);
    }

    private String getIp(SocketAddress var1) {
        String var2 = var1.toString();
        if (var2.contains("/")) {
            var2 = var2.substring(var2.indexOf(47) + 1);
        }

        if (var2.contains(":")) {
            var2 = var2.substring(0, var2.indexOf(58));
        }

        return var2;
    }
}

