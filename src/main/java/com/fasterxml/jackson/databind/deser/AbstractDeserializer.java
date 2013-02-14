package com.fasterxml.jackson.databind.deser;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.impl.ObjectIdReader;
import com.fasterxml.jackson.databind.deser.impl.ReadableObjectId;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class AbstractDeserializer extends JsonDeserializer<Object> {
    protected final JavaType _baseType;
    protected final ObjectIdReader _objectIdReader;
    protected final Map<String, SettableBeanProperty> _backRefProperties;
    protected final boolean _acceptString;
    protected final boolean _acceptBoolean;
    protected final boolean _acceptInt;
    protected final boolean _acceptDouble;

    public AbstractDeserializer(BeanDeserializerBuilder var1, BeanDescription var2, Map<String, SettableBeanProperty> var3) {
        this._baseType = var2.getType();
        this._objectIdReader = var1.getObjectIdReader();
        this._backRefProperties = var3;
        Class var4 = this._baseType.getRawClass();
        this._acceptString = var4.isAssignableFrom(String.class);
        this._acceptBoolean = var4 == boolean.class || var4.isAssignableFrom(Boolean.class);
        this._acceptInt = var4 == int.class || var4.isAssignableFrom(Integer.class);
        this._acceptDouble = var4 == double.class || var4.isAssignableFrom(Double.class);
    }

    @Override
    public boolean isCachable() {
        return true;
    }

    @Override
    public ObjectIdReader getObjectIdReader() {
        return this._objectIdReader;
    }

    public SettableBeanProperty findBackReference(String var1) {
        return this._backRefProperties == null ? null : this._backRefProperties.get(var1);
    }

    @Override
    public Object deserializeWithType(JsonParser var1, DeserializationContext var2, TypeDeserializer var3) {
        if (this._objectIdReader != null) {
            JsonToken var4 = var1.getCurrentToken();
            if (var4 != null && var4.isScalarValue()) {
                return this._deserializeFromObjectId(var1, var2);
            }
        }

        Object var5 = this._deserializeIfNatural(var1, var2);
        return var5 != null ? var5 : var3.deserializeTypedFromObject(var1, var2);
    }

    @Override
    public Object deserialize(JsonParser var1, DeserializationContext var2) {
        throw var2.instantiationException(
            this._baseType.getRawClass(),
            "abstract types either need to be mapped to concrete types, have custom deserializer, or be instantiated with additional type information"
        );
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected Object _deserializeIfNatural(JsonParser var1, DeserializationContext var2) {
        switch (var1.getCurrentToken()) {
            case VALUE_STRING:
                if (this._acceptString) {
                    return var1.getText();
                }
                break;
            case VALUE_NUMBER_INT:
                if (this._acceptInt) {
                    return var1.getIntValue();
                }
                break;
            case VALUE_NUMBER_FLOAT:
                if (this._acceptDouble) {
                    return var1.getDoubleValue();
                }
                break;
            case VALUE_TRUE:
                if (this._acceptBoolean) {
                    return Boolean.TRUE;
                }
                break;
            case VALUE_FALSE:
                if (this._acceptBoolean) {
                    return Boolean.FALSE;
                }
        }

        return null;
    }

    protected Object _deserializeFromObjectId(JsonParser var1, DeserializationContext var2) {
        Object var3 = this._objectIdReader.deserializer.deserialize(var1, var2);
        ReadableObjectId var4 = var2.findObjectId(var3, this._objectIdReader.generator);
        Object var5 = var4.item;
        if (var5 == null) {
            throw new IllegalStateException("Could not resolve Object Id [" + var3 + "] -- unresolved forward-reference?");
        } else {
            return var5;
        }
    }
}

