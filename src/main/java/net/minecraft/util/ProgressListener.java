package net.minecraft.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface ProgressListener {
    void progressStartNoAbort(String string);

    @Environment(EnvType.CLIENT)
    void progressStart(String string);

    void progressStage(String string);

    void progressStagePercentage(int i);

    @Environment(EnvType.CLIENT)
    void progressDone();
}

