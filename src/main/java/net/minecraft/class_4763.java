package net.minecraft;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.ClientWorld;

@Environment(EnvType.CLIENT)
class class_4763 implements Callable {
    class_4763(ClientWorld var1) {
        this.field_6435 = var1;
    }

    public String call() {
        return ClientWorld.method_5708(this.field_6435).player.getServerBrand();
    }
}

