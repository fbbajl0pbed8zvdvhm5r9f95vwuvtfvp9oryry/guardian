package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import com.fasterxml.jackson.databind.util.ClassUtil;
import com.fasterxml.jackson.databind.util.EnumResolver;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
final class StdKeyDeserializer$EnumKD extends StdKeyDeserializer {
    protected final EnumResolver<?> _resolver;
    protected final AnnotatedMethod _factory;

    protected StdKeyDeserializer$EnumKD(EnumResolver<?> var1, AnnotatedMethod var2) {
        super(var1.getEnumClass());
        this._resolver = var1;
        this._factory = var2;
    }

    @Override
    public Object _parse(String var1, DeserializationContext var2) {
        if (this._factory != null) {
            try {
                return this._factory.call1(var1);
            } catch (Exception var4) {
                ClassUtil.unwrapAndThrowAsIAE(var4);
            }
        }

        Enum var3 = this._resolver.findEnum(var1);
        if (var3 == null && !var2.getConfig().isEnabled(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL)) {
            throw var2.weirdKeyException(this._keyClass, var1, "not one of values for Enum class");
        } else {
            return var3;
        }
    }
}

