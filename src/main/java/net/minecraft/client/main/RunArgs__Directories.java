package net.minecraft.client.main;

import java.io.File;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RunArgs__Directories {
    public final File gameDir;
    public final File resourcePacksDir;
    public final File assetsDir;
    public final String assetIndex;

    public RunArgs__Directories(File var1, File var2, File var3, String var4) {
        this.gameDir = var1;
        this.resourcePacksDir = var2;
        this.assetsDir = var3;
        this.assetIndex = var4;
    }
}

