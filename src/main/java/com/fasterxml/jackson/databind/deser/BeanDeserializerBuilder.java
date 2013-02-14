package com.fasterxml.jackson.databind.deser;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder$Value;
import com.fasterxml.jackson.databind.deser.impl.BeanPropertyMap;
import com.fasterxml.jackson.databind.deser.impl.ObjectIdReader;
import com.fasterxml.jackson.databind.deser.impl.ObjectIdValueProperty;
import com.fasterxml.jackson.databind.deser.impl.ValueInjector;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import com.fasterxml.jackson.databind.introspect.BeanPropertyDefinition;
import com.fasterxml.jackson.databind.util.Annotations;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BeanDeserializerBuilder {
    protected final BeanDescription _beanDesc;
    protected final boolean _defaultViewInclusion;
    protected final Map<String, SettableBeanProperty> _properties = new LinkedHashMap<>();
    protected List<ValueInjector> _injectables;
    protected HashMap<String, SettableBeanProperty> _backRefProperties;
    protected HashSet<String> _ignorableProps;
    protected ValueInstantiator _valueInstantiator;
    protected ObjectIdReader _objectIdReader;
    protected SettableAnyProperty _anySetter;
    protected boolean _ignoreAllUnknown;
    protected AnnotatedMethod _buildMethod;
    protected JsonPOJOBuilder$Value _builderConfig;

    public BeanDeserializerBuilder(BeanDescription var1, DeserializationConfig var2) {
        this._beanDesc = var1;
        this._defaultViewInclusion = var2.isEnabled(MapperFeature.DEFAULT_VIEW_INCLUSION);
    }

    protected BeanDeserializerBuilder(BeanDeserializerBuilder var1) {
        this._beanDesc = var1._beanDesc;
        this._anySetter = var1._anySetter;
        this._ignoreAllUnknown = var1._ignoreAllUnknown;
        this._properties.putAll(var1._properties);
        this._backRefProperties = _copy(var1._backRefProperties);
        this._ignorableProps = var1._ignorableProps;
        this._valueInstantiator = var1._valueInstantiator;
        this._defaultViewInclusion = var1._defaultViewInclusion;
    }

    private static HashMap<String, SettableBeanProperty> _copy(HashMap<String, SettableBeanProperty> var0) {
        return var0 == null ? null : new HashMap<>(var0);
    }

    public void addOrReplaceProperty(SettableBeanProperty var1, boolean var2) {
        this._properties.put(var1.getName(), var1);
    }

    public void addProperty(SettableBeanProperty var1) {
        SettableBeanProperty var2 = this._properties.put(var1.getName(), var1);
        if (var2 != null && var2 != var1) {
            throw new IllegalArgumentException("Duplicate property '" + var1.getName() + "' for " + this._beanDesc.getType());
        }
    }

    public void addBackReferenceProperty(String var1, SettableBeanProperty var2) {
        if (this._backRefProperties == null) {
            this._backRefProperties = new HashMap<>(4);
        }

        this._backRefProperties.put(var1, var2);
        if (this._properties != null) {
            this._properties.remove(var2.getName());
        }
    }

    public void addInjectable(String var1, JavaType var2, Annotations var3, AnnotatedMember var4, Object var5) {
        if (this._injectables == null) {
            this._injectables = new ArrayList<>();
        }

        this._injectables.add(new ValueInjector(var1, var2, var3, var4, var5));
    }

    public void addIgnorable(String var1) {
        if (this._ignorableProps == null) {
            this._ignorableProps = new HashSet<>();
        }

        this._ignorableProps.add(var1);
    }

    public void addCreatorProperty(BeanPropertyDefinition var1) {
    }

    public void setAnySetter(SettableAnyProperty var1) {
        if (this._anySetter != null && var1 != null) {
            throw new IllegalStateException("_anySetter already set to non-null");
        }

        this._anySetter = var1;
    }

    public void setIgnoreUnknownProperties(boolean var1) {
        this._ignoreAllUnknown = var1;
    }

    public void setValueInstantiator(ValueInstantiator var1) {
        this._valueInstantiator = var1;
    }

    public void setObjectIdReader(ObjectIdReader var1) {
        this._objectIdReader = var1;
    }

    public void setPOJOBuilder(AnnotatedMethod var1, JsonPOJOBuilder$Value var2) {
        this._buildMethod = var1;
        this._builderConfig = var2;
    }

    public Iterator<SettableBeanProperty> getProperties() {
        return this._properties.values().iterator();
    }

    public SettableBeanProperty findProperty(String var1) {
        return this._properties.get(var1);
    }

    public boolean hasProperty(String var1) {
        return this.findProperty(var1) != null;
    }

    public SettableBeanProperty removeProperty(String var1) {
        return this._properties.remove(var1);
    }

    public SettableAnyProperty getAnySetter() {
        return this._anySetter;
    }

    public ValueInstantiator getValueInstantiator() {
        return this._valueInstantiator;
    }

    public List<ValueInjector> getInjectables() {
        return this._injectables;
    }

    public ObjectIdReader getObjectIdReader() {
        return this._objectIdReader;
    }

    public AnnotatedMethod getBuildMethod() {
        return this._buildMethod;
    }

    public JsonPOJOBuilder$Value getBuilderConfig() {
        return this._builderConfig;
    }

    public BeanDeserializer build() {
        Collection var1 = this._properties.values();
        BeanPropertyMap var2 = new BeanPropertyMap(var1);
        var2.assignIndexes();
        boolean var3 = !this._defaultViewInclusion;
        if (!var3) {
            for (SettableBeanProperty var5 : var1) {
                if (var5.hasViews()) {
                    var3 = true;
                    break;
                }
            }
        }

        if (this._objectIdReader != null) {
            ObjectIdValueProperty var6 = new ObjectIdValueProperty(this._objectIdReader);
            var2 = var2.withProperty(var6);
        }

        return new BeanDeserializer(this, this._beanDesc, var2, this._backRefProperties, this._ignorableProps, this._ignoreAllUnknown, var3);
    }

    public AbstractDeserializer buildAbstract() {
        return new AbstractDeserializer(this, this._beanDesc, this._backRefProperties);
    }

    public JsonDeserializer<?> buildBuilderBased(JavaType var1, String var2) {
        if (this._buildMethod == null) {
            throw new IllegalArgumentException("Builder class " + this._beanDesc.getBeanClass().getName() + " does not have build method '" + var2 + "()'");
        }

        Class var3 = this._buildMethod.getRawReturnType();
        if (!var1.getRawClass().isAssignableFrom(var3)) {
            throw new IllegalArgumentException(
                "Build method '"
                    + this._buildMethod.getFullName()
                    + " has bad return type ("
                    + var3.getName()
                    + "), not compatible with POJO type ("
                    + var1.getRawClass().getName()
                    + ")"
            );
        }

        Collection var4 = this._properties.values();
        BeanPropertyMap var5 = new BeanPropertyMap(var4);
        var5.assignIndexes();
        boolean var6 = !this._defaultViewInclusion;
        if (!var6) {
            for (SettableBeanProperty var8 : var4) {
                if (var8.hasViews()) {
                    var6 = true;
                    break;
                }
            }
        }

        if (this._objectIdReader != null) {
            ObjectIdValueProperty var9 = new ObjectIdValueProperty(this._objectIdReader);
            var5 = var5.withProperty(var9);
        }

        return new BuilderBasedDeserializer(this, this._beanDesc, var5, this._backRefProperties, this._ignorableProps, this._ignoreAllUnknown, var6);
    }
}

