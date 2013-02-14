package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import com.fasterxml.jackson.databind.deser.ValueInstantiator;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public class CollectionDeserializer extends ContainerDeserializerBase<Collection<Object>> implements ContextualDeserializer {
    protected final JavaType _collectionType;
    protected final JsonDeserializer<Object> _valueDeserializer;
    protected final TypeDeserializer _valueTypeDeserializer;
    protected final ValueInstantiator _valueInstantiator;
    protected final JsonDeserializer<Object> _delegateDeserializer;

    public CollectionDeserializer(JavaType var1, JsonDeserializer<Object> var2, TypeDeserializer var3, ValueInstantiator var4) {
        this(var1, var2, var3, var4, null);
    }

    protected CollectionDeserializer(JavaType var1, JsonDeserializer<Object> var2, TypeDeserializer var3, ValueInstantiator var4, JsonDeserializer<Object> var5) {
        super(var1.getRawClass());
        this._collectionType = var1;
        this._valueDeserializer = var2;
        this._valueTypeDeserializer = var3;
        this._valueInstantiator = var4;
        this._delegateDeserializer = var5;
    }

    protected CollectionDeserializer(CollectionDeserializer var1) {
        super(var1._valueClass);
        this._collectionType = var1._collectionType;
        this._valueDeserializer = var1._valueDeserializer;
        this._valueTypeDeserializer = var1._valueTypeDeserializer;
        this._valueInstantiator = var1._valueInstantiator;
        this._delegateDeserializer = var1._delegateDeserializer;
    }

    protected CollectionDeserializer withResolved(JsonDeserializer<?> var1, JsonDeserializer<?> var2, TypeDeserializer var3) {
        return var1 == this._delegateDeserializer && var2 == this._valueDeserializer && var3 == this._valueTypeDeserializer
            ? this
            : new CollectionDeserializer(this._collectionType, var2, var3, this._valueInstantiator, var1);
    }

    public CollectionDeserializer createContextual(DeserializationContext var1, BeanProperty var2) {
        JsonDeserializer var3 = null;
        if (this._valueInstantiator != null && this._valueInstantiator.canCreateUsingDelegate()) {
            JavaType var4 = this._valueInstantiator.getDelegateType(var1.getConfig());
            if (var4 == null) {
                throw new IllegalArgumentException(
                    "Invalid delegate-creator definition for "
                        + this._collectionType
                        + ": value instantiator ("
                        + this._valueInstantiator.getClass().getName()
                        + ") returned true for 'canCreateUsingDelegate()', but null for 'getDelegateType()'"
                );
            }

            var3 = this.findDeserializer(var1, var4, var2);
        }

        JsonDeserializer var6 = this._valueDeserializer;
        if (var6 == null) {
            var6 = var1.findContextualValueDeserializer(this._collectionType.getContentType(), var2);
        } else if (var6 instanceof ContextualDeserializer) {
            var6 = ((ContextualDeserializer)var6).createContextual(var1, var2);
        }

        TypeDeserializer var5 = this._valueTypeDeserializer;
        if (var5 != null) {
            var5 = var5.forProperty(var2);
        }

        return this.withResolved(var3, var6, var5);
    }

    @Override
    public JavaType getContentType() {
        return this._collectionType.getContentType();
    }

    @Override
    public JsonDeserializer<Object> getContentDeserializer() {
        return this._valueDeserializer;
    }

    public Collection<Object> deserialize(JsonParser var1, DeserializationContext var2) {
        if (this._delegateDeserializer != null) {
            return (Collection<Object>)this._valueInstantiator.createUsingDelegate(var2, this._delegateDeserializer.deserialize(var1, var2));
        }

        if (var1.getCurrentToken() == JsonToken.VALUE_STRING) {
            String var3 = var1.getText();
            if (var3.length() == 0) {
                return (Collection<Object>)this._valueInstantiator.createFromString(var2, var3);
            }
        }

        return this.deserialize(var1, var2, (Collection<Object>)this._valueInstantiator.createUsingDefault(var2));
    }

    public Collection<Object> deserialize(JsonParser var1, DeserializationContext var2, Collection<Object> var3) {
        if (!var1.isExpectedStartArrayToken()) {
            return this.handleNonArray(var1, var2, var3);
        }

        JsonDeserializer var4 = this._valueDeserializer;
        TypeDeserializer var6 = this._valueTypeDeserializer;

        JsonToken var5;
        while ((var5 = var1.nextToken()) != JsonToken.END_ARRAY) {
            Object var7;
            if (var5 == JsonToken.VALUE_NULL) {
                var7 = null;
            } else if (var6 == null) {
                var7 = var4.deserialize(var1, var2);
            } else {
                var7 = var4.deserializeWithType(var1, var2, var6);
            }

            var3.add(var7);
        }

        return var3;
    }

    @Override
    public Object deserializeWithType(JsonParser var1, DeserializationContext var2, TypeDeserializer var3) {
        return var3.deserializeTypedFromArray(var1, var2);
    }

    private final Collection<Object> handleNonArray(JsonParser var1, DeserializationContext var2, Collection<Object> var3) {
        if (!var2.isEnabled(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY)) {
            throw var2.mappingException(this._collectionType.getRawClass());
        }

        JsonDeserializer var4 = this._valueDeserializer;
        TypeDeserializer var5 = this._valueTypeDeserializer;
        JsonToken var6 = var1.getCurrentToken();
        Object var7;
        if (var6 == JsonToken.VALUE_NULL) {
            var7 = null;
        } else if (var5 == null) {
            var7 = var4.deserialize(var1, var2);
        } else {
            var7 = var4.deserializeWithType(var1, var2, var5);
        }

        var3.add(var7);
        return var3;
    }
}

