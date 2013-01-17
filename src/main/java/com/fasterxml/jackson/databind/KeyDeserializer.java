package com.fasterxml.jackson.databind;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class KeyDeserializer {
    public abstract Object deserializeKey(String string, DeserializationContext deserializationContext);
}

