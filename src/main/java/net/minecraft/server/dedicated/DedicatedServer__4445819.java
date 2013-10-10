package net.minecraft.server.dedicated;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class DedicatedServer__4445819 implements Callable {
    DedicatedServer__4445819(DedicatedServer var1) {
        this.f_8603226 = var1;
    }

    public String call() {
        String var1 = this.f_8603226.getServerModName();
        return !var1.equals("vanilla") ? "Definitely; Server brand changed to '" + var1 + "'" : "Unknown (can't tell)";
    }
}

