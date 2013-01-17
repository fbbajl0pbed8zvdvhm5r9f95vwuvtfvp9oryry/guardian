package com.fasterxml.jackson.core.util;

import com.fasterxml.jackson.core.JsonGenerator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DefaultPrettyPrinter$NopIndenter implements DefaultPrettyPrinter$Indenter {
    @Override
    public void writeIndentation(JsonGenerator var1, int var2) {
    }

    @Override
    public boolean isInline() {
        return true;
    }
}

