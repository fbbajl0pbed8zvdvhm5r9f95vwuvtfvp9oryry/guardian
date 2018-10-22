package net.minecraft.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;

public interface ProgressListener {
    void method_21524(Text text);

    @Environment(EnvType.CLIENT)
    void method_21525(Text text);

    void method_21526(Text text);

    void setProgressPercentage(int percentage);

    @Environment(EnvType.CLIENT)
    void setDone();
}

