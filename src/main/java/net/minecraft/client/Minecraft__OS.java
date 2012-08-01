package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum Minecraft__OS {
    LINUX,
    SOLARIS,
    WINDOWS,
    MACOS,
    UNKNOWN;
}

