package net.minecraft.util.crash.provider.server;

import java.util.concurrent.Callable;
import net.minecraft.server.MinecraftServer;

public class ServerVec3dPoolSizeProvider implements Callable {
    public ServerVec3dPoolSizeProvider(MinecraftServer var1) {
        this.field_8867 = var1;
    }

    public String call() {
        int var1 = this.field_8867.worlds[0].method_22399().method_22410();
        int var2 = 56 * var1;
        int var3 = var2 / 1024 / 1024;
        int var4 = this.field_8867.worlds[0].method_22399().method_22411();
        int var5 = 56 * var4;
        int var6 = var5 / 1024 / 1024;
        return var1 + " (" + var2 + " bytes; " + var3 + " MB) allocated, " + var4 + " (" + var5 + " bytes; " + var6 + " MB) used";
    }
}

