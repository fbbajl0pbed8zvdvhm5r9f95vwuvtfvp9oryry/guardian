package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;

@Environment(EnvType.CLIENT)
public class RealmsSharedConstants {
    public static int NETWORK_PROTOCOL_VERSION = 324;
    public static int TICKS_PER_SECOND = 20;
    public static String VERSION_STRING = "17w17a";
    public static char[] ILLEGAL_FILE_CHARACTERS = SharedConstants.INVALID_FILE_CHARS;
}

