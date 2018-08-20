package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;

@Environment(EnvType.CLIENT)
public class RealmsSharedConstants {
    public static final int NETWORK_PROTOCOL_VERSION = 400;
    public static final int TICKS_PER_SECOND = 20;
    public static final String VERSION_STRING = "1.13.1-pre2";
    public static final char[] ILLEGAL_FILE_CHARACTERS = SharedConstants.INVALID_FILE_CHARS;
}

