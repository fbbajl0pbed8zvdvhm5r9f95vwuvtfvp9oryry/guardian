package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.io.SerializedString;
import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializationConfig;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.util.EnumValues;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public class EnumSerializer extends StdScalarSerializer<Enum<?>> {
    protected final EnumValues _values;

    public EnumSerializer(EnumValues var1) {
        super(Enum.class, false);
        this._values = var1;
    }

    public static EnumSerializer construct(Class<Enum<?>> var0, SerializationConfig var1, BeanDescription var2) {
        AnnotationIntrospector var3 = var1.getAnnotationIntrospector();
        EnumValues var4 = var1.isEnabled(SerializationFeature.WRITE_ENUMS_USING_TO_STRING)
            ? EnumValues.constructFromToString(var0, var3)
            : EnumValues.constructFromName(var0, var3);
        return new EnumSerializer(var4);
    }

    public final void serialize(Enum<?> var1, JsonGenerator var2, SerializerProvider var3) {
        if (var3.isEnabled(SerializationFeature.WRITE_ENUMS_USING_INDEX)) {
            var2.writeNumber(var1.ordinal());
        } else {
            var2.writeString(this._values.serializedValueFor(var1));
        }
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        if (var1.isEnabled(SerializationFeature.WRITE_ENUMS_USING_INDEX)) {
            return this.createSchemaNode("integer", true);
        }

        ObjectNode var3 = this.createSchemaNode("string", true);
        if (var2 != null) {
            JavaType var4 = var1.constructType(var2);
            if (var4.isEnumType()) {
                ArrayNode var5 = var3.putArray("enum");

                for (SerializedString var7 : this._values.values()) {
                    var5.add(var7.getValue());
                }
            }
        }

        return var3;
    }

    public EnumValues getEnumValues() {
        return this._values;
    }
}

