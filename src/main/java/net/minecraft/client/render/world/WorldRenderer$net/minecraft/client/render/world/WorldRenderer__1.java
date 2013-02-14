package net.minecraft.client.render.world.WorldRenderer$net.minecraft.client.render.world;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.util.crash.CrashReportCategory;

@Environment(EnvType.CLIENT)
class WorldRenderer__1 implements Callable<String> {
    WorldRenderer__1(WorldRenderer var1, double var2, double var4, double var6) {
        this.f_0282940 = var1;
        this.f_8173000 = var2;
        this.f_6915605 = var4;
        this.f_1518796 = var6;
    }

    public String call() {
        return CrashReportCategory.formatPosition(this.f_8173000, this.f_6915605, this.f_1518796);
    }
}

