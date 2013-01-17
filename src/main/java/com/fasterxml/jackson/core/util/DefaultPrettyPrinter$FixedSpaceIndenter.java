package com.fasterxml.jackson.core.util;

import com.fasterxml.jackson.core.JsonGenerator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DefaultPrettyPrinter$FixedSpaceIndenter implements DefaultPrettyPrinter$Indenter {
    @Override
    public void writeIndentation(JsonGenerator var1, int var2) {
        var1.writeRaw(' ');
    }

    @Override
    public boolean isInline() {
        return true;
    }
}

