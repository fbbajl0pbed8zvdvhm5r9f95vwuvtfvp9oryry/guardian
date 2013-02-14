package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.util.ClassUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public class ClassDeserializer extends StdScalarDeserializer<Class<?>> {
    public ClassDeserializer() {
        super(Class.class);
    }

    public Class<?> deserialize(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_STRING) {
            String var4 = var1.getText().trim();

            try {
                return var2.findClass(var4);
            } catch (Exception var6) {
                throw var2.instantiationException(this._valueClass, ClassUtil.getRootCause(var6));
            }
        } else {
            throw var2.mappingException(this._valueClass, var3);
        }
    }
}

