package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;

@Environment(EnvType.CLIENT)
public class RealmsSharedConstants {
    public static int NETWORK_PROTOCOL_VERSION = 331;
    public static int TICKS_PER_SECOND = 20;
    public static String VERSION_STRING = "1.12-pre4";
    public static char[] ILLEGAL_FILE_CHARACTERS = SharedConstants.INVALID_FILE_CHARS;
}

