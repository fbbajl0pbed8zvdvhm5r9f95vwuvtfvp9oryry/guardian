package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import com.fasterxml.jackson.databind.util.ClassUtil;
import java.io.Serializable;
import java.lang.reflect.Method;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class EnumDeserializer$FactoryBasedDeserializer extends StdScalarDeserializer<Object> {
    protected final Class<?> _enumClass;
    protected final Class<?> _inputType;
    protected final Method _factory;

    public EnumDeserializer$FactoryBasedDeserializer(Class<?> var1, AnnotatedMethod var2, Class<?> var3) {
        super(Enum.class);
        this._enumClass = var1;
        this._factory = var2.getAnnotated();
        this._inputType = var3;
    }

    @Override
    public Object deserialize(JsonParser var1, DeserializationContext var2) {
        Serializable var3;
        if (this._inputType == null) {
            var3 = var1.getText();
        } else if (this._inputType == Integer.class) {
            var3 = var1.getValueAsInt();
        } else {
            if (this._inputType != Long.class) {
                throw var2.mappingException(this._enumClass);
            }

            var3 = var1.getValueAsLong();
        }

        try {
            return this._factory.invoke(this._enumClass, var3);
        } catch (Exception var5) {
            ClassUtil.unwrapAndThrowAsIAE(var5);
            return null;
        }
    }
}

