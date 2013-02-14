package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.KeyDeserializer;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import com.fasterxml.jackson.databind.deser.ContextualKeyDeserializer;
import com.fasterxml.jackson.databind.deser.ResolvableDeserializer;
import com.fasterxml.jackson.databind.deser.SettableBeanProperty;
import com.fasterxml.jackson.databind.deser.ValueInstantiator;
import com.fasterxml.jackson.databind.deser.impl.PropertyBasedCreator;
import com.fasterxml.jackson.databind.deser.impl.PropertyValueBuffer;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import com.fasterxml.jackson.databind.util.ArrayBuilders;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.HashSet;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public class MapDeserializer extends ContainerDeserializerBase<Map<Object, Object>> implements ContextualDeserializer, ResolvableDeserializer {
    protected final JavaType _mapType;
    protected final KeyDeserializer _keyDeserializer;
    protected boolean _standardStringKey;
    protected final JsonDeserializer<Object> _valueDeserializer;
    protected final TypeDeserializer _valueTypeDeserializer;
    protected final ValueInstantiator _valueInstantiator;
    protected final boolean _hasDefaultCreator;
    protected JsonDeserializer<Object> _delegateDeserializer;
    protected PropertyBasedCreator _propertyBasedCreator;
    protected HashSet<String> _ignorableProperties;

    public MapDeserializer(JavaType var1, ValueInstantiator var2, KeyDeserializer var3, JsonDeserializer<Object> var4, TypeDeserializer var5) {
        super(Map.class);
        this._mapType = var1;
        this._keyDeserializer = var3;
        this._valueDeserializer = var4;
        this._valueTypeDeserializer = var5;
        this._valueInstantiator = var2;
        this._hasDefaultCreator = var2.canCreateUsingDefault();
        this._delegateDeserializer = null;
        this._propertyBasedCreator = null;
        this._standardStringKey = this._isStdKeyDeser(var1, var3);
    }

    protected MapDeserializer(MapDeserializer var1) {
        super(var1._valueClass);
        this._mapType = var1._mapType;
        this._keyDeserializer = var1._keyDeserializer;
        this._valueDeserializer = var1._valueDeserializer;
        this._valueTypeDeserializer = var1._valueTypeDeserializer;
        this._valueInstantiator = var1._valueInstantiator;
        this._propertyBasedCreator = var1._propertyBasedCreator;
        this._delegateDeserializer = var1._delegateDeserializer;
        this._hasDefaultCreator = var1._hasDefaultCreator;
        this._ignorableProperties = var1._ignorableProperties;
        this._standardStringKey = var1._standardStringKey;
    }

    protected MapDeserializer(MapDeserializer var1, KeyDeserializer var2, JsonDeserializer<Object> var3, TypeDeserializer var4, HashSet<String> var5) {
        super(var1._valueClass);
        this._mapType = var1._mapType;
        this._keyDeserializer = var2;
        this._valueDeserializer = var3;
        this._valueTypeDeserializer = var4;
        this._valueInstantiator = var1._valueInstantiator;
        this._propertyBasedCreator = var1._propertyBasedCreator;
        this._delegateDeserializer = var1._delegateDeserializer;
        this._hasDefaultCreator = var1._hasDefaultCreator;
        this._ignorableProperties = var5;
        this._standardStringKey = this._isStdKeyDeser(this._mapType, var2);
    }

    protected MapDeserializer withResolved(KeyDeserializer var1, TypeDeserializer var2, JsonDeserializer<?> var3, HashSet<String> var4) {
        return this._keyDeserializer == var1 && this._valueDeserializer == var3 && this._valueTypeDeserializer == var2 && this._ignorableProperties == var4
            ? this
            : new MapDeserializer(this, var1, var3, var2, var4);
    }

    protected final boolean _isStdKeyDeser(JavaType var1, KeyDeserializer var2) {
        if (var2 == null) {
            return true;
        }

        JavaType var3 = var1.getKeyType();
        if (var3 == null) {
            return true;
        }

        Class var4 = var3.getRawClass();
        return (var4 == String.class || var4 == Object.class) && this.isDefaultKeyDeserializer(var2);
    }

    public void setIgnorableProperties(String[] var1) {
        this._ignorableProperties = var1 != null && var1.length != 0 ? ArrayBuilders.arrayToSet(var1) : null;
    }

    @Override
    public void resolve(DeserializationContext var1) {
        if (this._valueInstantiator.canCreateUsingDelegate()) {
            JavaType var2 = this._valueInstantiator.getDelegateType(var1.getConfig());
            if (var2 == null) {
                throw new IllegalArgumentException(
                    "Invalid delegate-creator definition for "
                        + this._mapType
                        + ": value instantiator ("
                        + this._valueInstantiator.getClass().getName()
                        + ") returned true for 'canCreateUsingDelegate()', but null for 'getDelegateType()'"
                );
            }

            this._delegateDeserializer = this.findDeserializer(var1, var2, null);
        }

        if (this._valueInstantiator.canCreateFromObjectWith()) {
            SettableBeanProperty[] var3 = this._valueInstantiator.getFromObjectArguments(var1.getConfig());
            this._propertyBasedCreator = PropertyBasedCreator.construct(var1, this._valueInstantiator, var3);
        }

        this._standardStringKey = this._isStdKeyDeser(this._mapType, this._keyDeserializer);
    }

    @Override
    public JsonDeserializer<?> createContextual(DeserializationContext var1, BeanProperty var2) {
        KeyDeserializer var3 = this._keyDeserializer;
        if (var3 == null) {
            var3 = var1.findKeyDeserializer(this._mapType.getKeyType(), var2);
        } else if (var3 instanceof ContextualKeyDeserializer) {
            var3 = ((ContextualKeyDeserializer)var3).createContextual(var1, var2);
        }

        JsonDeserializer var4 = this._valueDeserializer;
        if (var4 == null) {
            var4 = var1.findContextualValueDeserializer(this._mapType.getContentType(), var2);
        } else if (var4 instanceof ContextualDeserializer) {
            var4 = ((ContextualDeserializer)var4).createContextual(var1, var2);
        }

        TypeDeserializer var5 = this._valueTypeDeserializer;
        if (var5 != null) {
            var5 = var5.forProperty(var2);
        }

        HashSet var6 = this._ignorableProperties;
        AnnotationIntrospector var7 = var1.getAnnotationIntrospector();
        if (var7 != null && var2 != null) {
            String[] var8 = var7.findPropertiesToIgnore(var2.getMember());
            if (var8 != null) {
                var6 = var6 == null ? new HashSet() : new HashSet(var6);

                for (String var12 : var8) {
                    var6.add(var12);
                }
            }
        }

        return this.withResolved(var3, var5, var4, var6);
    }

    @Override
    public JavaType getContentType() {
        return this._mapType.getContentType();
    }

    @Override
    public JsonDeserializer<Object> getContentDeserializer() {
        return this._valueDeserializer;
    }

    public Map<Object, Object> deserialize(JsonParser var1, DeserializationContext var2) {
        if (this._propertyBasedCreator != null) {
            return this._deserializeUsingCreator(var1, var2);
        }

        if (this._delegateDeserializer != null) {
            return (Map<Object, Object>)this._valueInstantiator.createUsingDelegate(var2, this._delegateDeserializer.deserialize(var1, var2));
        }

        if (!this._hasDefaultCreator) {
            throw var2.instantiationException(this.getMapClass(), "No default constructor found");
        }

        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.START_OBJECT || var3 == JsonToken.FIELD_NAME || var3 == JsonToken.END_OBJECT) {
            Map var4 = (Map)this._valueInstantiator.createUsingDefault(var2);
            if (this._standardStringKey) {
                this._readAndBindStringMap(var1, var2, var4);
                return var4;
            } else {
                this._readAndBind(var1, var2, var4);
                return var4;
            }
        } else if (var3 == JsonToken.VALUE_STRING) {
            return (Map<Object, Object>)this._valueInstantiator.createFromString(var2, var1.getText());
        } else {
            throw var2.mappingException(this.getMapClass());
        }
    }

    public Map<Object, Object> deserialize(JsonParser var1, DeserializationContext var2, Map<Object, Object> var3) {
        JsonToken var4 = var1.getCurrentToken();
        if (var4 != JsonToken.START_OBJECT && var4 != JsonToken.FIELD_NAME) {
            throw var2.mappingException(this.getMapClass());
        } else if (this._standardStringKey) {
            this._readAndBindStringMap(var1, var2, var3);
            return var3;
        } else {
            this._readAndBind(var1, var2, var3);
            return var3;
        }
    }

    @Override
    public Object deserializeWithType(JsonParser var1, DeserializationContext var2, TypeDeserializer var3) {
        return var3.deserializeTypedFromObject(var1, var2);
    }

    public final Class<?> getMapClass() {
        return this._mapType.getRawClass();
    }

    @Override
    public JavaType getValueType() {
        return this._mapType;
    }

    protected final void _readAndBind(JsonParser var1, DeserializationContext var2, Map<Object, Object> var3) {
        JsonToken var4 = var1.getCurrentToken();
        if (var4 == JsonToken.START_OBJECT) {
            var4 = var1.nextToken();
        }

        KeyDeserializer var5 = this._keyDeserializer;
        JsonDeserializer var6 = this._valueDeserializer;
        TypeDeserializer var7 = this._valueTypeDeserializer;

        while (var4 == JsonToken.FIELD_NAME) {
            String var8 = var1.getCurrentName();
            Object var9 = var5.deserializeKey(var8, var2);
            var4 = var1.nextToken();
            if (this._ignorableProperties != null && this._ignorableProperties.contains(var8)) {
                var1.skipChildren();
            } else {
                Object var10;
                if (var4 == JsonToken.VALUE_NULL) {
                    var10 = null;
                } else if (var7 == null) {
                    var10 = var6.deserialize(var1, var2);
                } else {
                    var10 = var6.deserializeWithType(var1, var2, var7);
                }

                var3.put(var9, var10);
            }

            var4 = var1.nextToken();
        }
    }

    protected final void _readAndBindStringMap(JsonParser var1, DeserializationContext var2, Map<Object, Object> var3) {
        JsonToken var4 = var1.getCurrentToken();
        if (var4 == JsonToken.START_OBJECT) {
            var4 = var1.nextToken();
        }

        JsonDeserializer var5 = this._valueDeserializer;
        TypeDeserializer var6 = this._valueTypeDeserializer;

        while (var4 == JsonToken.FIELD_NAME) {
            String var7 = var1.getCurrentName();
            var4 = var1.nextToken();
            if (this._ignorableProperties != null && this._ignorableProperties.contains(var7)) {
                var1.skipChildren();
            } else {
                Object var8;
                if (var4 == JsonToken.VALUE_NULL) {
                    var8 = null;
                } else if (var6 == null) {
                    var8 = var5.deserialize(var1, var2);
                } else {
                    var8 = var5.deserializeWithType(var1, var2, var6);
                }

                var3.put(var7, var8);
            }

            var4 = var1.nextToken();
        }
    }

    public Map<Object, Object> _deserializeUsingCreator(JsonParser var1, DeserializationContext var2) {
        PropertyBasedCreator var3 = this._propertyBasedCreator;
        PropertyValueBuffer var4 = var3.startBuilding(var1, var2);
        JsonToken var5 = var1.getCurrentToken();
        if (var5 == JsonToken.START_OBJECT) {
            var5 = var1.nextToken();
        }

        JsonDeserializer var6 = this._valueDeserializer;
        TypeDeserializer var7 = this._valueTypeDeserializer;

        while (var5 == JsonToken.FIELD_NAME) {
            String var8 = var1.getCurrentName();
            var5 = var1.nextToken();
            if (this._ignorableProperties != null && this._ignorableProperties.contains(var8)) {
                var1.skipChildren();
            } else {
                SettableBeanProperty var9 = var3.findCreatorProperty(var8);
                if (var9 != null) {
                    Object var10 = var9.deserialize(var1, var2);
                    if (var4.assignParameter(var9.getPropertyIndex(), var10)) {
                        var1.nextToken();

                        Map var11;
                        try {
                            var11 = (Map)var3.build(var2, var4);
                        } catch (Exception var13) {
                            this.wrapAndThrow(var13, this._mapType.getRawClass());
                            return null;
                        }

                        this._readAndBind(var1, var2, var11);
                        return var11;
                    }
                } else {
                    String var16 = var1.getCurrentName();
                    Object var17 = this._keyDeserializer.deserializeKey(var16, var2);
                    Object var12;
                    if (var5 == JsonToken.VALUE_NULL) {
                        var12 = null;
                    } else if (var7 == null) {
                        var12 = var6.deserialize(var1, var2);
                    } else {
                        var12 = var6.deserializeWithType(var1, var2, var7);
                    }

                    var4.bufferMapProperty(var17, var12);
                }
            }

            var5 = var1.nextToken();
        }

        try {
            return (Map<Object, Object>)var3.build(var2, var4);
        } catch (Exception var14) {
            this.wrapAndThrow(var14, this._mapType.getRawClass());
            return null;
        }
    }

    protected void wrapAndThrow(Throwable var1, Object var2) {
        while (var1 instanceof InvocationTargetException && var1.getCause() != null) {
            var1 = var1.getCause();
        }

        if (var1 instanceof Error) {
            throw (Error)var1;
        } else if (var1 instanceof IOException && !(var1 instanceof JsonMappingException)) {
            throw (IOException)var1;
        } else {
            throw JsonMappingException.wrapWithPath(var1, var2, null);
        }
    }
}

