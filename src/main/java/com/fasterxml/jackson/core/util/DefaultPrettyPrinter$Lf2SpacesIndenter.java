package com.fasterxml.jackson.core.util;

import com.fasterxml.jackson.core.JsonGenerator;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DefaultPrettyPrinter$Lf2SpacesIndenter implements DefaultPrettyPrinter$Indenter {
    static final String SYSTEM_LINE_SEPARATOR;
    static final int SPACE_COUNT = 64;
    static final char[] SPACES;

    @Override
    public boolean isInline() {
        return false;
    }

    @Override
    public void writeIndentation(JsonGenerator var1, int var2) {
        var1.writeRaw(SYSTEM_LINE_SEPARATOR);

        for (var2 += var2; var2 > 64; var2 -= SPACES.length) {
            var1.writeRaw(SPACES, 0, 64);
        }

        var1.writeRaw(SPACES, 0, var2);
    }

    static {
        String var0 = null;

        try {
            var0 = System.getProperty("line.separator");
        } catch (Throwable var2) {
        }

        SYSTEM_LINE_SEPARATOR = var0 == null ? "\n" : var0;
        SPACES = new char[64];
        Arrays.fill(SPACES, ' ');
    }
}

