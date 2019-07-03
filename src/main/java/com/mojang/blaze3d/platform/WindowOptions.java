package com.mojang.blaze3d.platform;

import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class WindowOptions {
    public final int windowWidth;
    public final int windowHeight;
    public final OptionalInt preferredVideoModeWidth;
    public final OptionalInt preferredVideoModeHeight;
    public final boolean fullscreen;

    public WindowOptions(int i, int j, OptionalInt optionalInt, OptionalInt optionalInt2, boolean bl) {
        this.windowWidth = i;
        this.windowHeight = j;
        this.preferredVideoModeWidth = optionalInt;
        this.preferredVideoModeHeight = optionalInt2;
        this.fullscreen = bl;
    }
}

