package net.minecraft.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface ProgressListener {
    void setTitle(String title);

    @Environment(EnvType.CLIENT)
    void setTitleAndTask(String title);

    void setTask(String task);

    void setProgressPercentage(int percentage);

    @Environment(EnvType.CLIENT)
    void setFinished();
}

