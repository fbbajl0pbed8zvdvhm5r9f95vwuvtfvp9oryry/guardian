package com.fasterxml.jackson.databind.deser;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class DeserializationProblemHandler {
    public boolean handleUnknownProperty(DeserializationContext var1, JsonParser var2, JsonDeserializer<?> var3, Object var4, String var5) {
        return false;
    }
}

