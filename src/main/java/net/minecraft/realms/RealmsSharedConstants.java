package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;

@Environment(EnvType.CLIENT)
public class RealmsSharedConstants {
    public static final int NETWORK_PROTOCOL_VERSION = 402;
    public static final int TICKS_PER_SECOND = 20;
    public static final String VERSION_STRING = "1.13.2-pre1";
    public static final char[] ILLEGAL_FILE_CHARACTERS = SharedConstants.INVALID_FILE_CHARS;
}

