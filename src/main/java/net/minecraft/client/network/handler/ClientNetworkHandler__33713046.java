package net.minecraft.client.network.handler;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
class ClientNetworkHandler__33713046 implements Callable {
    ClientNetworkHandler__33713046(ClientNetworkHandler var1, Text var2) {
        this.f_42321991 = var1;
        this.f_79682518 = var2;
    }

    public String call() {
        return String.valueOf(this.f_79682518);
    }
}

