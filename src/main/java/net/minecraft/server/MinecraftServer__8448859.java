package net.minecraft.server;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.ProgressListener;

public class MinecraftServer__8448859 implements ProgressListener {
    private long lastLogTime;

    public MinecraftServer__8448859(MinecraftServer var1) {
        this.f_6096116 = var1;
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
            this.f_6096116.getLogger().info("Converting... " + var1 + "%");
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

