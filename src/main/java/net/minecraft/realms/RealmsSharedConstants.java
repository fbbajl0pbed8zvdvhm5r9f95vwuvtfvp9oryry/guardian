package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RealmsSharedConstants {
    public static int NETWORK_PROTOCOL_VERSION = 5;
    public static int TICKS_PER_SECOND = 20;
    public static String VERSION_STRING = "1.7.10-pre4";
}

