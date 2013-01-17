package com.fasterxml.jackson.core.io;

import com.fasterxml.jackson.core.SerializableString;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class CharacterEscapes {
    public static final int ESCAPE_NONE = 0;
    public static final int ESCAPE_STANDARD = -1;
    public static final int ESCAPE_CUSTOM = -2;

    public abstract int[] getEscapeCodesForAscii();

    public abstract SerializableString getEscapeSequence(int i);

    public static int[] standardAsciiEscapesForJSON() {
        int[] var0 = CharTypes.get7BitOutputEscapes();
        int var1 = var0.length;
        int[] var2 = new int[var1];
        System.arraycopy(var0, 0, var2, 0, var0.length);
        return var2;
    }
}

