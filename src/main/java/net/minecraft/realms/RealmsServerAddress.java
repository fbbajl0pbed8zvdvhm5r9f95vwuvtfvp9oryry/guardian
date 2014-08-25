package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ServerAddress;

@Environment(EnvType.CLIENT)
public class RealmsServerAddress {
    private final String host;
    private final int port;

    protected RealmsServerAddress(String var1, int var2) {
        this.host = var1;
        this.port = var2;
    }

    public String getHost() {
        return this.host;
    }

    public int getPort() {
        return this.port;
    }

    public static RealmsServerAddress parseString(String var0) {
        ServerAddress var1 = ServerAddress.parse(var0);
        return new RealmsServerAddress(var1.getAddress(), var1.getPort());
    }
}

