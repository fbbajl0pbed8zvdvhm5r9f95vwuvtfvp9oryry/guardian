package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ServerAddress;

@Environment(EnvType.CLIENT)
public class RealmsServerAddress {
    private final String f_60644547;
    private final int f_55621891;

    protected RealmsServerAddress(String string, int i) {
        this.f_60644547 = string;
        this.f_55621891 = i;
    }

    public String m_05333426() {
        return this.f_60644547;
    }

    public int m_60302640() {
        return this.f_55621891;
    }

    public static RealmsServerAddress m_37671789(String string) {
        ServerAddress serverAddress = ServerAddress.parse(string);
        return new RealmsServerAddress(serverAddress.getAddress(), serverAddress.getPort());
    }
}

