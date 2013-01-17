package com.fasterxml.jackson.core;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JsonParseException extends JsonProcessingException {
    static final long serialVersionUID = 123L;

    public JsonParseException(String var1, JsonLocation var2) {
        super(var1, var2);
    }

    public JsonParseException(String var1, JsonLocation var2, Throwable var3) {
        super(var1, var2, var3);
    }
}

