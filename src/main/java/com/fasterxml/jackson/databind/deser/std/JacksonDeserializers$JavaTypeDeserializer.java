package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JacksonDeserializers$JavaTypeDeserializer extends StdScalarDeserializer {
    public JacksonDeserializers$JavaTypeDeserializer() {
        super(JavaType.class);
    }

    public JavaType deserialize(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_STRING) {
            String var4 = var1.getText().trim();
            return var4.length() == 0 ? (JavaType)this.getEmptyValue() : var2.getTypeFactory().constructFromCanonical(var4);
        } else if (var3 == JsonToken.VALUE_EMBEDDED_OBJECT) {
            return (JavaType)var1.getEmbeddedObject();
        } else {
            throw var2.mappingException(this._valueClass);
        }
    }
}

