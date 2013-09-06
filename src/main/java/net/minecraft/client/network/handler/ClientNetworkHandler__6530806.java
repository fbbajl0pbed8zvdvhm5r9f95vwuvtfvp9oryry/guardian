package net.minecraft.client.network.handler;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
class ClientNetworkHandler__6530806 implements Callable {
    ClientNetworkHandler__6530806(ClientNetworkHandler var1, Text var2) {
        this.f_9198106 = var1;
        this.f_4088389 = var2;
    }

    public String call() {
        return String.valueOf(this.f_4088389);
    }
}

