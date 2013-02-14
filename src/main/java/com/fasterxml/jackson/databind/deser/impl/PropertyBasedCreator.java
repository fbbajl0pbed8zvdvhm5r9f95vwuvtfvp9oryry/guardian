package com.fasterxml.jackson.databind.deser.impl;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.SettableBeanProperty;
import com.fasterxml.jackson.databind.deser.ValueInstantiator;
import com.fasterxml.jackson.databind.util.ClassUtil;
import java.util.Collection;
import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class PropertyBasedCreator {
    protected final ValueInstantiator _valueInstantiator;
    protected final HashMap<String, SettableBeanProperty> _properties;
    protected final int _propertyCount;
    protected final Object[] _defaultValues;
    protected final SettableBeanProperty[] _propertiesWithInjectables;

    protected PropertyBasedCreator(ValueInstantiator var1, SettableBeanProperty[] var2, Object[] var3) {
        this._valueInstantiator = var1;
        this._properties = new HashMap<>();
        SettableBeanProperty[] var4 = null;
        int var5 = var2.length;
        this._propertyCount = var5;

        for (int var6 = 0; var6 < var5; var6++) {
            SettableBeanProperty var7 = var2[var6];
            this._properties.put(var7.getName(), var7);
            Object var8 = var7.getInjectableValueId();
            if (var8 != null) {
                if (var4 == null) {
                    var4 = new SettableBeanProperty[var5];
                }

                var4[var6] = var7;
            }
        }

        this._defaultValues = var3;
        this._propertiesWithInjectables = var4;
    }

    public static PropertyBasedCreator construct(DeserializationContext var0, ValueInstantiator var1, SettableBeanProperty[] var2) {
        int var3 = var2.length;
        SettableBeanProperty[] var4 = new SettableBeanProperty[var3];
        Object[] var5 = null;

        for (int var6 = 0; var6 < var3; var6++) {
            SettableBeanProperty var7 = var2[var6];
            if (!var7.hasValueDeserializer()) {
                var7 = var7.withValueDeserializer(var0.findContextualValueDeserializer(var7.getType(), var7));
            }

            var4[var6] = var7;
            JsonDeserializer var8 = var7.getValueDeserializer();
            Object var9 = var8 == null ? null : var8.getNullValue();
            if (var9 == null && var7.getType().isPrimitive()) {
                var9 = ClassUtil.defaultValue(var7.getType().getRawClass());
            }

            if (var9 != null) {
                if (var5 == null) {
                    var5 = new Object[var3];
                }

                var5[var6] = var9;
            }
        }

        return new PropertyBasedCreator(var1, var4, var5);
    }

    public void assignDeserializer(SettableBeanProperty var1, JsonDeserializer<Object> var2) {
        var1 = var1.withValueDeserializer(var2);
        this._properties.put(var1.getName(), var1);
    }

    public Collection<SettableBeanProperty> properties() {
        return this._properties.values();
    }

    public SettableBeanProperty findCreatorProperty(String var1) {
        return this._properties.get(var1);
    }

    public PropertyValueBuffer startBuilding(JsonParser var1, DeserializationContext var2) {
        PropertyValueBuffer var3 = new PropertyValueBuffer(var1, var2, this._propertyCount);
        if (this._propertiesWithInjectables != null) {
            var3.inject(this._propertiesWithInjectables);
        }

        return var3;
    }

    public Object build(DeserializationContext var1, PropertyValueBuffer var2) {
        Object var3 = this._valueInstantiator.createFromObjectWith(var1, var2.getParameters(this._defaultValues));

        for (PropertyValue var4 = var2.buffered(); var4 != null; var4 = var4.next) {
            var4.assign(var3);
        }

        return var3;
    }
}

