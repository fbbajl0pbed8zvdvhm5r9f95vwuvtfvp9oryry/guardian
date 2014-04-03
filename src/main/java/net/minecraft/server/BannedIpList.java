package net.minecraft.server;

import com.google.gson.JsonObject;
import java.io.File;
import java.net.SocketAddress;

public class BannedIpList extends ServerConfigList {
    public BannedIpList(File var1) {
        super(var1);
    }

    @Override
    protected ServerConfigEntry fromJson(JsonObject var1) {
        return new BannedIpEntry(var1);
    }

    public boolean isBanned(SocketAddress var1) {
        String var2 = this.stringifyAddress(var1);
        return this.contains(var2);
    }

    public BannedIpEntry get(SocketAddress var1) {
        String var2 = this.stringifyAddress(var1);
        return (BannedIpEntry)this.get(var2);
    }

    private String stringifyAddress(SocketAddress var1) {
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

