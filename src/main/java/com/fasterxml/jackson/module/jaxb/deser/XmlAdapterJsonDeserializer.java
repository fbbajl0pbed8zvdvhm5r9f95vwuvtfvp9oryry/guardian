package com.fasterxml.jackson.module.jaxb.deser;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import com.fasterxml.jackson.databind.type.TypeFactory;
import javax.xml.bind.annotation.adapters.XmlAdapter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class XmlAdapterJsonDeserializer extends StdDeserializer<Object> implements ContextualDeserializer {
    protected final XmlAdapter<Object, Object> _xmlAdapter;
    protected final JavaType _valueType;
    protected final JsonDeserializer<?> _deserializer;

    public XmlAdapterJsonDeserializer(XmlAdapter<?, ?> var1) {
        this(var1, null, null);
    }

    protected XmlAdapterJsonDeserializer(XmlAdapter<Object, Object> var1, JavaType var2, JsonDeserializer<?> var3) {
        super(Object.class);
        if (var1 == null) {
            throw new IllegalArgumentException("Null XmlAdapter passed");
        }

        this._xmlAdapter = var1;
        this._valueType = var2;
        this._deserializer = var3;
    }

    @Override
    public JsonDeserializer<Object> createContextual(DeserializationContext var1, BeanProperty var2) {
        TypeFactory var3 = var1.getTypeFactory();
        JavaType var4 = var3.constructType(this._xmlAdapter.getClass());
        JavaType[] var5 = var3.findTypeParameters(var4, XmlAdapter.class);
        JavaType var6 = var5 != null && var5.length != 0 ? var5[0] : TypeFactory.unknownType();
        JsonDeserializer var7 = var1.findContextualValueDeserializer(var6, var2);
        return new XmlAdapterJsonDeserializer(this._xmlAdapter, var6, var7);
    }

    @Override
    public Object deserialize(JsonParser var1, DeserializationContext var2) {
        JsonDeserializer var3 = this._deserializer;
        if (var3 == null) {
            throw new IllegalStateException(
                "No deserializer assigned for XmlAdapterJsonDeserializer (" + this._xmlAdapter.getClass().getName() + "): resolve() not called?"
            );
        }

        Object var4 = var3.deserialize(var1, var2);

        try {
            return this._xmlAdapter.unmarshal(var4);
        } catch (Exception var6) {
            throw new JsonMappingException("Unable to unmarshal (to type " + this._valueType + "): " + var6.getMessage(), var6);
        }
    }

    @Override
    public Object deserializeWithType(JsonParser var1, DeserializationContext var2, TypeDeserializer var3) {
        return var3.deserializeTypedFromAny(var1, var2);
    }
}

