package net.minecraft.server;

import com.google.gson.JsonObject;
import java.io.File;
import java.net.SocketAddress;

public class IpBans extends StoredUserList<String, IpBanEntry> {
    public IpBans(File file) {
        super(file);
    }

    @Override
    protected StoredUserEntry<String> deserialize(JsonObject jsonObject) {
        return new IpBanEntry(jsonObject);
    }

    public boolean isBanned(SocketAddress socketAddress) {
        String string = this.getIp(socketAddress);
        return this.contains(string);
    }

    public boolean isBanned(String string) {
        return this.contains(string);
    }

    public IpBanEntry get(SocketAddress socketAddress) {
        String string = this.getIp(socketAddress);
        return this.get(string);
    }

    private String getIp(SocketAddress socketAddress) {
        String string = socketAddress.toString();
        if (string.contains("/")) {
            string = string.substring(string.indexOf(47) + 1);
        }

        if (string.contains(":")) {
            string = string.substring(0, string.indexOf(58));
        }

        return string;
    }
}

