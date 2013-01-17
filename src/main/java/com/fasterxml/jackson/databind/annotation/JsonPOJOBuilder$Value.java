package com.fasterxml.jackson.databind.annotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JsonPOJOBuilder$Value {
    public final String buildMethodName;
    public final String withPrefix;

    public JsonPOJOBuilder$Value(JsonPOJOBuilder var1) {
        this.buildMethodName = var1.buildMethodName();
        this.withPrefix = var1.withPrefix();
    }
}

