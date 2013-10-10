package net.minecraft.server.network.handler;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.NetworkProtocol;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class LocalHandshakeNetworkHandler__40630631 {
    static {
        try {
            ALL[NetworkProtocol.LOGIN.ordinal()] = 1;
        } catch (NoSuchFieldError var2) {
        }

        try {
            ALL[NetworkProtocol.STATUS.ordinal()] = 2;
        } catch (NoSuchFieldError var1) {
        }
    }
}

