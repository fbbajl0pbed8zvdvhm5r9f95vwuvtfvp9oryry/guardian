package net.minecraft.util;

public interface ProgressListener {
    void progressStartNoAbort(String string);

    void progressStage(String string);

    void progressStagePercentage(int i);
}

