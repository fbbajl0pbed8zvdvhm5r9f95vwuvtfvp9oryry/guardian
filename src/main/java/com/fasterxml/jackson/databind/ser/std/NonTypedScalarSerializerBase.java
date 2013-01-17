package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class NonTypedScalarSerializerBase extends StdScalarSerializer {
    protected NonTypedScalarSerializerBase(Class var1) {
        super(var1);
    }

    @Override
    public final void serializeWithType(Object var1, JsonGenerator var2, SerializerProvider var3, TypeSerializer var4) {
        this.serialize(var1, var2, var3);
    }
}

