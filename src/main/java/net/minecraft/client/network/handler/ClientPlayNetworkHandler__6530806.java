package net.minecraft.client.network.handler;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
class ClientPlayNetworkHandler__6530806 implements Callable {
    ClientPlayNetworkHandler__6530806(ClientPlayNetworkHandler var1, Text var2) {
        this.f_9198106 = var1;
        this.f_4088389 = var2;
    }

    public String call() {
        return String.valueOf(this.f_4088389);
    }
}

