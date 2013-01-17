package com.fasterxml.jackson.core.util;

import com.fasterxml.jackson.core.JsonGenerator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface DefaultPrettyPrinter$Indenter {
    void writeIndentation(JsonGenerator jsonGenerator, int i);

    boolean isInline();
}

