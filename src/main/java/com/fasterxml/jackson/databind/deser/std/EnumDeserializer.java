package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import com.fasterxml.jackson.databind.util.ClassUtil;
import com.fasterxml.jackson.databind.util.EnumResolver;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class EnumDeserializer extends StdScalarDeserializer<Enum<?>> {
    protected final EnumResolver<?> _resolver;

    public EnumDeserializer(EnumResolver<?> var1) {
        super(Enum.class);
        this._resolver = var1;
    }

    public static JsonDeserializer<?> deserializerForCreator(DeserializationConfig var0, Class<?> var1, AnnotatedMethod var2) {
        Class<Integer> var3 = (Class<Integer>)var2.getRawParameterType(0);
        if (var3 == String.class) {
            var3 = null;
        } else if (var3 != int.class && var3 != Integer.class) {
            if (var3 != long.class && var3 != Long.class) {
                throw new IllegalArgumentException(
                    "Parameter #0 type for factory method (" + var2 + ") not suitable, must be java.lang.String or int/Integer/long/Long"
                );
            }

            var3 = Long.class;
        } else {
            var3 = Integer.class;
        }

        if (var0.canOverrideAccessModifiers()) {
            ClassUtil.checkAndFixAccess(var2.getMember());
        }

        return new EnumDeserializer$FactoryBasedDeserializer(var1, var2, var3);
    }

    @Override
    public boolean isCachable() {
        return true;
    }

    public Enum<?> deserialize(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_STRING || var3 == JsonToken.FIELD_NAME) {
            String var6 = var1.getText();
            Enum var7 = this._resolver.findEnum(var6);
            if (var7 == null && !var2.isEnabled(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL)) {
                throw var2.weirdStringException(this._resolver.getEnumClass(), "value not one of declared Enum instance names");
            } else {
                return var7;
            }
        } else if (var3 != JsonToken.VALUE_NUMBER_INT) {
            throw var2.mappingException(this._resolver.getEnumClass());
        } else if (var2.isEnabled(DeserializationFeature.FAIL_ON_NUMBERS_FOR_ENUMS)) {
            throw var2.mappingException(
                "Not allowed to deserialize Enum value out of JSON number (disable DeserializationConfig.DeserializationFeature.FAIL_ON_NUMBERS_FOR_ENUMS to allow)"
            );
        } else {
            int var4 = var1.getIntValue();
            Enum var5 = this._resolver.getEnum(var4);
            if (var5 == null && !var2.isEnabled(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL)) {
                throw var2.weirdNumberException(
                    this._resolver.getEnumClass(), "index value outside legal index range [0.." + this._resolver.lastValidIndex() + "]"
                );
            } else {
                return var5;
            }
        }
    }
}

