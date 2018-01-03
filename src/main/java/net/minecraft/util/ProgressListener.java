package net.minecraft.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;

public interface ProgressListener {
    void progressStartNoAbort(Text text);

    @Environment(EnvType.CLIENT)
    void updateTitle(Text text);

    void progressStage(Text text);

    void progressStagePercentage(int i);

    @Environment(EnvType.CLIENT)
    void setDone();
}

