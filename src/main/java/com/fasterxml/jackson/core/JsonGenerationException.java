package com.fasterxml.jackson.core;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JsonGenerationException extends JsonProcessingException {
    private static final long serialVersionUID = 123L;

    public JsonGenerationException(Throwable var1) {
        super(var1);
    }

    public JsonGenerationException(String var1) {
        super(var1, (JsonLocation)null);
    }

    public JsonGenerationException(String var1, Throwable var2) {
        super(var1, (JsonLocation)null, var2);
    }
}

