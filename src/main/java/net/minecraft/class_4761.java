package net.minecraft;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.ClientWorld;

@Environment(EnvType.CLIENT)
class class_4761 implements Callable {
    class_4761(ClientWorld var1) {
        this.field_1665 = var1;
    }

    public String call() {
        return ClientWorld.method_1254(this.field_1665).size() + " total; " + ClientWorld.method_1254(this.field_1665).toString();
    }
}

