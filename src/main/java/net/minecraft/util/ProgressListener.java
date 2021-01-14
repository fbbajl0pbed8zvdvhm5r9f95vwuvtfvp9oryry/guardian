package net.minecraft.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;

public interface ProgressListener {
    void progressStartNoAbort(Component component);

    @Environment(EnvType.CLIENT)
    void progressStart(Component component);

    void progressStage(Component component);

    /**
     * Updates the progress bar on the loading screen to the specified amount.
     */
    void progressStagePercentage(int progress);

    @Environment(EnvType.CLIENT)
    void stop();
}

