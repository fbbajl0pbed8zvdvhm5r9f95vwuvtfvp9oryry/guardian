package com.fasterxml.jackson.databind;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RuntimeJsonMappingException extends RuntimeException {
    public RuntimeJsonMappingException(JsonMappingException var1) {
        super(var1);
    }

    public RuntimeJsonMappingException(String var1) {
        super(var1);
    }

    public RuntimeJsonMappingException(String var1, JsonMappingException var2) {
        super(var1, var2);
    }
}

