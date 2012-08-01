package net.minecraft.util;

import java.io.File;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface DownloadCallback {
    void fileAvailable(File file);
}

