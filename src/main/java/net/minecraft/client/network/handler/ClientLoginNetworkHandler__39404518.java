package net.minecraft.client.network.handler;

import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import javax.crypto.SecretKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class ClientLoginNetworkHandler__39404518 implements GenericFutureListener {
    ClientLoginNetworkHandler__39404518(ClientLoginNetworkHandler var1, SecretKey var2) {
        this.serverConnector = var1;
        this.secretKey = var2;
    }

    @Override
    public void operationComplete(Future var1) {
        ClientLoginNetworkHandler.getConnection(this.serverConnector).setupEncryption(this.secretKey);
    }
}

