package com.fasterxml.jackson.databind.util;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializable;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JSONPObject implements JsonSerializable {
    protected final String _function;
    protected final Object _value;
    protected final JavaType _serializationType;

    public JSONPObject(String var1, Object var2) {
        this(var1, var2, (JavaType)null);
    }

    public JSONPObject(String var1, Object var2, JavaType var3) {
        this._function = var1;
        this._value = var2;
        this._serializationType = var3;
    }

    @Override
    public void serializeWithType(JsonGenerator var1, SerializerProvider var2, TypeSerializer var3) {
        this.serialize(var1, var2);
    }

    @Override
    public void serialize(JsonGenerator var1, SerializerProvider var2) {
        var1.writeRaw(this._function);
        var1.writeRaw('(');
        if (this._value == null) {
            var2.defaultSerializeNull(var1);
        } else if (this._serializationType != null) {
            var2.findTypedValueSerializer(this._serializationType, true, null).serialize(this._value, var1, var2);
        } else {
            Class var3 = this._value.getClass();
            var2.findTypedValueSerializer(var3, true, null).serialize(this._value, var1, var2);
        }

        var1.writeRaw(')');
    }

    public String getFunction() {
        return this._function;
    }

    public Object getValue() {
        return this._value;
    }

    public JavaType getSerializationType() {
        return this._serializationType;
    }
}

