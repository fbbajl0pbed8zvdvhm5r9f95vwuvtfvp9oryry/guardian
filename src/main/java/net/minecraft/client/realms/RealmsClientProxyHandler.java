package net.minecraft.client.realms;

import java.net.Proxy;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RealmsClientProxyHandler {
    private static Proxy proxy;

    public static Proxy getProxy() {
        return proxy;
    }

    public static void setProxyIfNull(Proxy var0) {
        if (proxy == null) {
            proxy = var0;
        }
    }
}

