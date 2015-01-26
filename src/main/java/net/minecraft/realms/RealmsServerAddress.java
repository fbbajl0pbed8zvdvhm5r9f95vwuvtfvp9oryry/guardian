package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ServerAddress;

@Environment(EnvType.CLIENT)
public class RealmsServerAddress {
    private final String address;
    private final int port;

    protected RealmsServerAddress(String string, int i) {
        this.address = string;
        this.port = i;
    }

    public String getAddress() {
        return this.address;
    }

    public int getPort() {
        return this.port;
    }

    public static RealmsServerAddress parse(String string) {
        ServerAddress serverAddress = ServerAddress.parse(string);
        return new RealmsServerAddress(serverAddress.getAddress(), serverAddress.getPort());
    }
}

