package net.minecraft.client.render.world;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.crash.CrashReportCategory;

@Environment(EnvType.CLIENT)
class WorldRenderer__01582041 implements Callable<String> {
    WorldRenderer__01582041(WorldRenderer var1, double var2, double var4, double var6) {
        this.f_23015942 = var1;
        this.f_12361223 = var2;
        this.f_76257161 = var4;
        this.f_91846571 = var6;
    }

    public String call() {
        return CrashReportCategory.formatPosition(this.f_12361223, this.f_76257161, this.f_91846571);
    }
}

