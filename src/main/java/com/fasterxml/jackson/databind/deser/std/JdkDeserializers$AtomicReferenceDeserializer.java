package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import java.util.concurrent.atomic.AtomicReference;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JdkDeserializers$AtomicReferenceDeserializer extends StdScalarDeserializer<AtomicReference<?>> implements ContextualDeserializer {
    protected final JavaType _referencedType;
    protected final JsonDeserializer<?> _valueDeserializer;

    public JdkDeserializers$AtomicReferenceDeserializer(JavaType var1) {
        this(var1, null);
    }

    public JdkDeserializers$AtomicReferenceDeserializer(JavaType var1, JsonDeserializer<?> var2) {
        super(AtomicReference.class);
        this._referencedType = var1;
        this._valueDeserializer = var2;
    }

    public AtomicReference<?> deserialize(JsonParser var1, DeserializationContext var2) {
        return new AtomicReference<>(this._valueDeserializer.deserialize(var1, var2));
    }

    @Override
    public JsonDeserializer<?> createContextual(DeserializationContext var1, BeanProperty var2) {
        JsonDeserializer var3 = this._valueDeserializer;
        return var3 != null
            ? this
            : new JdkDeserializers$AtomicReferenceDeserializer(this._referencedType, var1.findContextualValueDeserializer(this._referencedType, var2));
    }
}

