package net.minecraft.client;

import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import javax.crypto.SecretKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientLoginNetworkHandler;

@Environment(EnvType.CLIENT)
class class_1844 implements GenericFutureListener {
    class_1844(ClientLoginNetworkHandler var1, SecretKey var2) {
        this.field_7909 = var1;
        this.field_7908 = var2;
    }

    @Override
    public void operationComplete(Future var1) {
        ClientLoginNetworkHandler.method_6836(this.field_7909).setupEncryption(this.field_7908);
    }
}

