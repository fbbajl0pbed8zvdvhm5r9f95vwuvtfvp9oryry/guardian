package net.minecraft.util.crash.provider.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
class ClientVec3dPoolSizeProvider implements Callable {
    ClientVec3dPoolSizeProvider(MinecraftClient var1) {
        this.client = var1;
    }

    public String call() {
        int var1 = this.client.world.getVectorPool().size();
        int var2 = 56 * var1;
        int var3 = var2 / 1024 / 1024;
        int var4 = this.client.world.getVectorPool().getIndex();
        int var5 = 56 * var4;
        int var6 = var5 / 1024 / 1024;
        return var1 + " (" + var2 + " bytes; " + var3 + " MB) allocated, " + var4 + " (" + var5 + " bytes; " + var6 + " MB) used";
    }
}

