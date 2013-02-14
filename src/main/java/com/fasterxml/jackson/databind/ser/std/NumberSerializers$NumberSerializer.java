package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.BigInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public final class NumberSerializers$NumberSerializer extends StdScalarSerializer<Number> {
    public static final NumberSerializers$NumberSerializer instance = new NumberSerializers$NumberSerializer();

    public NumberSerializers$NumberSerializer() {
        super(Number.class);
    }

    public void serialize(Number var1, JsonGenerator var2, SerializerProvider var3) {
        if (var1 instanceof BigDecimal) {
            var2.writeNumber((BigDecimal)var1);
        } else if (var1 instanceof BigInteger) {
            var2.writeNumber((BigInteger)var1);
        } else if (var1 instanceof Integer) {
            var2.writeNumber(var1.intValue());
        } else if (var1 instanceof Long) {
            var2.writeNumber(var1.longValue());
        } else if (var1 instanceof Double) {
            var2.writeNumber(var1.doubleValue());
        } else if (var1 instanceof Float) {
            var2.writeNumber(var1.floatValue());
        } else if (!(var1 instanceof Byte) && !(var1 instanceof Short)) {
            var2.writeNumber(var1.toString());
        } else {
            var2.writeNumber(var1.intValue());
        }
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        return this.createSchemaNode("number", true);
    }
}

