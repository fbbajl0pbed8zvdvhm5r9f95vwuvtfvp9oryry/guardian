package net.minecraft.util.crash.provider.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.util.crash.CrashReportSection;

@Environment(EnvType.CLIENT)
class ParticlePositionProvider implements Callable {
    ParticlePositionProvider(WorldRenderer var1, double var2, double var4, double var6) {
        this.worldRenderer = var1;
        this.x = var2;
        this.y = var4;
        this.z = var6;
    }

    public String call() {
        return CrashReportSection.createPositionString(this.x, this.y, this.z);
    }
}

