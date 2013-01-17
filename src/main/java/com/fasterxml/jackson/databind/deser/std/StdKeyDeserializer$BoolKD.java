package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
final class StdKeyDeserializer$BoolKD extends StdKeyDeserializer {
    StdKeyDeserializer$BoolKD() {
        super(Boolean.class);
    }

    public Boolean _parse(String var1, DeserializationContext var2) {
        if ("true".equals(var1)) {
            return Boolean.TRUE;
        } else if ("false".equals(var1)) {
            return Boolean.FALSE;
        } else {
            throw var2.weirdKeyException(this._keyClass, var1, "value not 'true' or 'false'");
        }
    }
}

