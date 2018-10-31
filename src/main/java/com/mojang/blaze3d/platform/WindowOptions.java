package com.mojang.blaze3d.platform;

import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class WindowOptions {
    public final int windowWidth;
    public final int windowHeight;
    public final Optional<Integer> preferredVideoModeWidth;
    public final Optional<Integer> preferredVideoModeHeight;
    public final boolean fullscreen;

    public WindowOptions(int i, int j, Optional<Integer> optional, Optional<Integer> optional2, boolean bl) {
        this.windowWidth = i;
        this.windowHeight = j;
        this.preferredVideoModeWidth = optional;
        this.preferredVideoModeHeight = optional2;
        this.fullscreen = bl;
    }
}

