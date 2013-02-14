package net.minecraft.server;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.ProgressListener;

public class MinecraftServer__80772377 implements ProgressListener {
    private long lastLogTime;

    public MinecraftServer__80772377(MinecraftServer var1) {
        this.f_94187397 = var1;
        this.lastLogTime = System.currentTimeMillis();
    }

    @Override
    public void progressStartNoAbort(String var1) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void progressStart(String var1) {
    }

    @Override
    public void progressStagePercentage(int var1) {
        if (System.currentTimeMillis() - this.lastLogTime >= 1000L) {
            this.lastLogTime = System.currentTimeMillis();
            this.f_94187397.getLogger().info("Converting... " + var1 + "%");
        }
    }

    @Override
    public void progressStage(String var1) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void progressDone() {
    }
}

