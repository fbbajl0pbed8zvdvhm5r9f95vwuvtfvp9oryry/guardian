package net.minecraft.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;

public interface ProgressListener {
    void progressStartNoAbort(Component var1);

    @Environment(EnvType.CLIENT)
    void progressStart(Component var1);

    void progressStage(Component var1);

    void progressStagePercentage(int var1);

    @Environment(EnvType.CLIENT)
    void stop();
}

