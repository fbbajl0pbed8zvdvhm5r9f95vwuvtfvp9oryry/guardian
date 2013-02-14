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
import com.fasterxml.jackson.databind.introspect.AnnotatedWithParams;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public final class StringCollectionDeserializer extends ContainerDeserializerBase<Collection<String>> implements ContextualDeserializer {
    protected final JavaType _collectionType;
    protected final JsonDeserializer<String> _valueDeserializer;
    protected final ValueInstantiator _valueInstantiator;
    protected final JsonDeserializer<Object> _delegateDeserializer;

    public StringCollectionDeserializer(JavaType var1, JsonDeserializer<?> var2, ValueInstantiator var3) {
        this(var1, var3, null, var2);
    }

    protected StringCollectionDeserializer(JavaType var1, ValueInstantiator var2, JsonDeserializer<?> var3, JsonDeserializer<?> var4) {
        super(var1.getRawClass());
        this._collectionType = var1;
        this._valueDeserializer = var4;
        this._valueInstantiator = var2;
        this._delegateDeserializer = var3;
    }

    protected StringCollectionDeserializer withResolved(JsonDeserializer<?> var1, JsonDeserializer<?> var2) {
        return this._valueDeserializer == var2 && this._delegateDeserializer == var1
            ? this
            : new StringCollectionDeserializer(this._collectionType, this._valueInstantiator, var1, var2);
    }

    @Override
    public JsonDeserializer<?> createContextual(DeserializationContext var1, BeanProperty var2) {
        JsonDeserializer var3 = null;
        if (this._valueInstantiator != null) {
            AnnotatedWithParams var4 = this._valueInstantiator.getDelegateCreator();
            if (var4 != null) {
                JavaType var5 = this._valueInstantiator.getDelegateType(var1.getConfig());
                var3 = this.findDeserializer(var1, var5, var2);
            }
        }

        JsonDeserializer var6 = this._valueDeserializer;
        if (var6 == null) {
            JsonDeserializer var7 = var1.findContextualValueDeserializer(this._collectionType.getContentType(), var2);
            var6 = var7;
        } else if (var6 instanceof ContextualDeserializer) {
            var6 = ((ContextualDeserializer)var6).createContextual(var1, var2);
        }

        if (this.isDefaultDeserializer(var6)) {
            var6 = null;
        }

        return this.withResolved(var3, var6);
    }

    @Override
    public JavaType getContentType() {
        return this._collectionType.getContentType();
    }

    @Override
    public JsonDeserializer<Object> getContentDeserializer() {
        return this._valueDeserializer;
    }

    public Collection<String> deserialize(JsonParser var1, DeserializationContext var2) {
        if (this._delegateDeserializer != null) {
            return (Collection<String>)this._valueInstantiator.createUsingDelegate(var2, this._delegateDeserializer.deserialize(var1, var2));
        }

        Collection var3 = (Collection)this._valueInstantiator.createUsingDefault(var2);
        return this.deserialize(var1, var2, var3);
    }

    public Collection<String> deserialize(JsonParser var1, DeserializationContext var2, Collection<String> var3) {
        if (!var1.isExpectedStartArrayToken()) {
            return this.handleNonArray(var1, var2, var3);
        }

        if (this._valueDeserializer != null) {
            return this.deserializeUsingCustom(var1, var2, var3, this._valueDeserializer);
        }

        JsonToken var4;
        while ((var4 = var1.nextToken()) != JsonToken.END_ARRAY) {
            var3.add(var4 == JsonToken.VALUE_NULL ? null : var1.getText());
        }

        return var3;
    }

    private Collection<String> deserializeUsingCustom(JsonParser var1, DeserializationContext var2, Collection<String> var3, JsonDeserializer<String> var4) {
        JsonToken var5;
        while ((var5 = var1.nextToken()) != JsonToken.END_ARRAY) {
            String var6;
            if (var5 == JsonToken.VALUE_NULL) {
                var6 = null;
            } else {
                var6 = (String)var4.deserialize(var1, var2);
            }

            var3.add(var6);
        }

        return var3;
    }

    @Override
    public Object deserializeWithType(JsonParser var1, DeserializationContext var2, TypeDeserializer var3) {
        return var3.deserializeTypedFromArray(var1, var2);
    }

    private final Collection<String> handleNonArray(JsonParser var1, DeserializationContext var2, Collection<String> var3) {
        if (!var2.isEnabled(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY)) {
            throw var2.mappingException(this._collectionType.getRawClass());
        }

        JsonDeserializer var4 = this._valueDeserializer;
        JsonToken var5 = var1.getCurrentToken();
        String var6;
        if (var5 == JsonToken.VALUE_NULL) {
            var6 = null;
        } else {
            var6 = var4 == null ? var1.getText() : (String)var4.deserialize(var1, var2);
        }

        var3.add(var6);
        return var3;
    }
}

