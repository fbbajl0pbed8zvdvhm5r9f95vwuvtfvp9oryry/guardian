package net.minecraft;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.ClientWorld;

@Environment(EnvType.CLIENT)
class class_4762 implements Callable {
    class_4762(ClientWorld var1) {
        this.field_1666 = var1;
    }

    public String call() {
        return ClientWorld.method_1256(this.field_1666).size() + " total; " + ClientWorld.method_1256(this.field_1666).toString();
    }
}

