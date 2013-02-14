package com.fasterxml.jackson.databind.deser;

import com.fasterxml.jackson.annotation.JsonTypeInfo$As;
import com.fasterxml.jackson.annotation.ObjectIdGenerator;
import com.fasterxml.jackson.annotation.ObjectIdGenerators$PropertyGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.BeanProperty$Std;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.deser.impl.BeanPropertyMap;
import com.fasterxml.jackson.databind.deser.impl.ExternalTypeHandler;
import com.fasterxml.jackson.databind.deser.impl.ExternalTypeHandler$Builder;
import com.fasterxml.jackson.databind.deser.impl.InnerClassProperty;
import com.fasterxml.jackson.databind.deser.impl.ManagedReferenceProperty;
import com.fasterxml.jackson.databind.deser.impl.ObjectIdReader;
import com.fasterxml.jackson.databind.deser.impl.ObjectIdValueProperty;
import com.fasterxml.jackson.databind.deser.impl.PropertyBasedCreator;
import com.fasterxml.jackson.databind.deser.impl.PropertyBasedObjectIdGenerator;
import com.fasterxml.jackson.databind.deser.impl.ReadableObjectId;
import com.fasterxml.jackson.databind.deser.impl.UnwrappedPropertyHandler;
import com.fasterxml.jackson.databind.deser.impl.ValueInjector;
import com.fasterxml.jackson.databind.deser.std.ContainerDeserializerBase;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.introspect.AnnotatedClass;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.introspect.AnnotatedWithParams;
import com.fasterxml.jackson.databind.introspect.ObjectIdInfo;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import com.fasterxml.jackson.databind.type.ClassKey;
import com.fasterxml.jackson.databind.util.Annotations;
import com.fasterxml.jackson.databind.util.ArrayBuilders;
import com.fasterxml.jackson.databind.util.ClassUtil;
import com.fasterxml.jackson.databind.util.NameTransformer;
import com.fasterxml.jackson.databind.util.TokenBuffer;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class BeanDeserializerBase extends StdDeserializer<Object> implements ContextualDeserializer, ResolvableDeserializer {
    protected final Annotations _classAnnotations;
    protected final JavaType _beanType;
    protected final ValueInstantiator _valueInstantiator;
    protected JsonDeserializer<Object> _delegateDeserializer;
    protected PropertyBasedCreator _propertyBasedCreator;
    protected boolean _nonStandardCreation;
    protected boolean _vanillaProcessing;
    protected final BeanPropertyMap _beanProperties;
    protected final ValueInjector[] _injectables;
    protected SettableAnyProperty _anySetter;
    protected final HashSet<String> _ignorableProps;
    protected final boolean _ignoreAllUnknown;
    protected final boolean _needViewProcesing;
    protected final Map<String, SettableBeanProperty> _backRefs;
    protected HashMap<ClassKey, JsonDeserializer<Object>> _subDeserializers;
    protected UnwrappedPropertyHandler _unwrappedPropertyHandler;
    protected ExternalTypeHandler _externalTypeIdHandler;
    protected final ObjectIdReader _objectIdReader;

    protected BeanDeserializerBase(
        BeanDeserializerBuilder var1,
        BeanDescription var2,
        BeanPropertyMap var3,
        Map<String, SettableBeanProperty> var4,
        HashSet<String> var5,
        boolean var6,
        boolean var7
    ) {
        super(var2.getType());
        AnnotatedClass var8 = var2.getClassInfo();
        this._classAnnotations = var8.getAnnotations();
        this._beanType = var2.getType();
        this._valueInstantiator = var1.getValueInstantiator();
        this._beanProperties = var3;
        this._backRefs = var4;
        this._ignorableProps = var5;
        this._ignoreAllUnknown = var6;
        this._anySetter = var1.getAnySetter();
        List var9 = var1.getInjectables();
        this._injectables = var9 != null && !var9.isEmpty() ? var9.toArray(new ValueInjector[var9.size()]) : null;
        this._objectIdReader = var1.getObjectIdReader();
        this._nonStandardCreation = this._unwrappedPropertyHandler != null
            || this._valueInstantiator.canCreateUsingDelegate()
            || this._valueInstantiator.canCreateFromObjectWith()
            || !this._valueInstantiator.canCreateUsingDefault();
        this._needViewProcesing = var7;
        this._vanillaProcessing = !this._nonStandardCreation && this._injectables == null && !this._needViewProcesing && this._objectIdReader != null;
    }

    protected BeanDeserializerBase(BeanDeserializerBase var1) {
        this(var1, var1._ignoreAllUnknown);
    }

    protected BeanDeserializerBase(BeanDeserializerBase var1, boolean var2) {
        super(var1._beanType);
        this._classAnnotations = var1._classAnnotations;
        this._beanType = var1._beanType;
        this._valueInstantiator = var1._valueInstantiator;
        this._delegateDeserializer = var1._delegateDeserializer;
        this._propertyBasedCreator = var1._propertyBasedCreator;
        this._beanProperties = var1._beanProperties;
        this._backRefs = var1._backRefs;
        this._ignorableProps = var1._ignorableProps;
        this._ignoreAllUnknown = var2;
        this._anySetter = var1._anySetter;
        this._injectables = var1._injectables;
        this._objectIdReader = var1._objectIdReader;
        this._nonStandardCreation = var1._nonStandardCreation;
        this._unwrappedPropertyHandler = var1._unwrappedPropertyHandler;
        this._needViewProcesing = var1._needViewProcesing;
        this._vanillaProcessing = var1._vanillaProcessing;
    }

    protected BeanDeserializerBase(BeanDeserializerBase var1, NameTransformer var2) {
        super(var1._beanType);
        this._classAnnotations = var1._classAnnotations;
        this._beanType = var1._beanType;
        this._valueInstantiator = var1._valueInstantiator;
        this._delegateDeserializer = var1._delegateDeserializer;
        this._propertyBasedCreator = var1._propertyBasedCreator;
        this._backRefs = var1._backRefs;
        this._ignorableProps = var1._ignorableProps;
        this._ignoreAllUnknown = var2 != null || var1._ignoreAllUnknown;
        this._anySetter = var1._anySetter;
        this._injectables = var1._injectables;
        this._objectIdReader = var1._objectIdReader;
        this._nonStandardCreation = var1._nonStandardCreation;
        this._unwrappedPropertyHandler = var1._unwrappedPropertyHandler;
        if (var2 != null) {
            if (this._unwrappedPropertyHandler != null) {
                this._unwrappedPropertyHandler.renameAll(var2);
            }

            this._beanProperties = var1._beanProperties.renameAll(var2);
        } else {
            this._beanProperties = var1._beanProperties;
        }

        this._needViewProcesing = var1._needViewProcesing;
        this._vanillaProcessing = false;
    }

    public BeanDeserializerBase(BeanDeserializerBase var1, ObjectIdReader var2) {
        super(var1._beanType);
        this._classAnnotations = var1._classAnnotations;
        this._beanType = var1._beanType;
        this._valueInstantiator = var1._valueInstantiator;
        this._delegateDeserializer = var1._delegateDeserializer;
        this._propertyBasedCreator = var1._propertyBasedCreator;
        this._backRefs = var1._backRefs;
        this._ignorableProps = var1._ignorableProps;
        this._ignoreAllUnknown = var1._ignoreAllUnknown;
        this._anySetter = var1._anySetter;
        this._injectables = var1._injectables;
        this._nonStandardCreation = var1._nonStandardCreation;
        this._unwrappedPropertyHandler = var1._unwrappedPropertyHandler;
        this._needViewProcesing = var1._needViewProcesing;
        this._vanillaProcessing = var1._vanillaProcessing;
        this._objectIdReader = var2;
        if (var2 == null) {
            this._beanProperties = var1._beanProperties;
        } else {
            this._beanProperties = var1._beanProperties.withProperty(new ObjectIdValueProperty(var2));
        }
    }

    public BeanDeserializerBase(BeanDeserializerBase var1, HashSet<String> var2) {
        super(var1._beanType);
        this._classAnnotations = var1._classAnnotations;
        this._beanType = var1._beanType;
        this._valueInstantiator = var1._valueInstantiator;
        this._delegateDeserializer = var1._delegateDeserializer;
        this._propertyBasedCreator = var1._propertyBasedCreator;
        this._backRefs = var1._backRefs;
        this._ignorableProps = var2;
        this._ignoreAllUnknown = var1._ignoreAllUnknown;
        this._anySetter = var1._anySetter;
        this._injectables = var1._injectables;
        this._nonStandardCreation = var1._nonStandardCreation;
        this._unwrappedPropertyHandler = var1._unwrappedPropertyHandler;
        this._needViewProcesing = var1._needViewProcesing;
        this._vanillaProcessing = var1._vanillaProcessing;
        this._objectIdReader = var1._objectIdReader;
        this._beanProperties = var1._beanProperties;
    }

    @Override
    public abstract JsonDeserializer<Object> unwrappingDeserializer(NameTransformer nameTransformer);

    public abstract BeanDeserializerBase withObjectIdReader(ObjectIdReader objectIdReader);

    public abstract BeanDeserializerBase withIgnorableProperties(HashSet<String> hashSet);

    @Override
    public void resolve(DeserializationContext var1) {
        ExternalTypeHandler$Builder var2 = null;
        if (this._valueInstantiator.canCreateFromObjectWith()) {
            SettableBeanProperty[] var3 = this._valueInstantiator.getFromObjectArguments(var1.getConfig());
            this._propertyBasedCreator = PropertyBasedCreator.construct(var1, this._valueInstantiator, var3);

            for (SettableBeanProperty var5 : this._propertyBasedCreator.properties()) {
                if (var5.hasValueTypeDeserializer()) {
                    TypeDeserializer var6 = var5.getValueTypeDeserializer();
                    if (var6.getTypeInclusion() == JsonTypeInfo$As.EXTERNAL_PROPERTY) {
                        if (var2 == null) {
                            var2 = new ExternalTypeHandler$Builder();
                        }

                        var2.addExternal(var5, var6.getPropertyName());
                    }
                }
            }
        }

        UnwrappedPropertyHandler var9 = null;

        for (SettableBeanProperty var12 : this._beanProperties) {
            SettableBeanProperty var14 = var12;
            if (!var14.hasValueDeserializer()) {
                var14 = var14.withValueDeserializer(this.findDeserializer(var1, var14.getType(), var14));
            } else {
                JsonDeserializer var7 = var14.getValueDeserializer();
                if (var7 instanceof ContextualDeserializer) {
                    JsonDeserializer var8 = ((ContextualDeserializer)var7).createContextual(var1, var14);
                    if (var8 != var7) {
                        var14 = var14.withValueDeserializer(var8);
                    }
                }
            }

            var14 = this._resolveManagedReferenceProperty(var1, var14);
            SettableBeanProperty var19 = this._resolveUnwrappedProperty(var1, var14);
            if (var19 != null) {
                var14 = var19;
                if (var9 == null) {
                    var9 = new UnwrappedPropertyHandler();
                }

                var9.addProperty(var14);
            } else {
                var14 = this._resolveInnerClassValuedProperty(var1, var14);
                if (var14 != var12) {
                    this._beanProperties.replace(var14);
                }

                if (var14.hasValueTypeDeserializer()) {
                    TypeDeserializer var20 = var14.getValueTypeDeserializer();
                    if (var20.getTypeInclusion() == JsonTypeInfo$As.EXTERNAL_PROPERTY) {
                        if (var2 == null) {
                            var2 = new ExternalTypeHandler$Builder();
                        }

                        var2.addExternal(var14, var20.getPropertyName());
                        this._beanProperties.remove(var14);
                    }
                }
            }
        }

        if (this._anySetter != null && !this._anySetter.hasValueDeserializer()) {
            this._anySetter = this._anySetter.withValueDeserializer(this.findDeserializer(var1, this._anySetter.getType(), this._anySetter.getProperty()));
        }

        if (this._valueInstantiator.canCreateUsingDelegate()) {
            JavaType var11 = this._valueInstantiator.getDelegateType(var1.getConfig());
            if (var11 == null) {
                throw new IllegalArgumentException(
                    "Invalid delegate-creator definition for "
                        + this._beanType
                        + ": value instantiator ("
                        + this._valueInstantiator.getClass().getName()
                        + ") returned true for 'canCreateUsingDelegate()', but null for 'getDelegateType()'"
                );
            }

            AnnotatedWithParams var13 = this._valueInstantiator.getDelegateCreator();
            BeanProperty$Std var18 = new BeanProperty$Std(null, var11, this._classAnnotations, var13);
            this._delegateDeserializer = this.findDeserializer(var1, var11, var18);
        }

        if (var2 != null) {
            this._externalTypeIdHandler = var2.build();
            this._nonStandardCreation = true;
        }

        this._unwrappedPropertyHandler = var9;
        if (var9 != null) {
            this._nonStandardCreation = true;
        }

        this._vanillaProcessing = this._vanillaProcessing && !this._nonStandardCreation;
    }

    @Override
    public JsonDeserializer<?> createContextual(DeserializationContext var1, BeanProperty var2) {
        ObjectIdReader var3 = this._objectIdReader;
        String[] var4 = null;
        AnnotationIntrospector var5 = var1.getAnnotationIntrospector();
        if (var2 != null && var5 != null) {
            AnnotatedMember var6 = var2.getMember();
            var4 = var5.findPropertiesToIgnore(var6);
            ObjectIdInfo var7 = var5.findObjectIdInfo(var6);
            if (var7 != null) {
                Class var8 = var7.getGeneratorType();
                JavaType var9;
                SettableBeanProperty var10;
                ObjectIdGenerator var11;
                if (var8 == ObjectIdGenerators$PropertyGenerator.class) {
                    String var12 = var7.getPropertyName();
                    var10 = this.findProperty(var12);
                    if (var10 == null) {
                        throw new IllegalArgumentException(
                            "Invalid Object Id definition for " + this.getBeanClass().getName() + ": can not find property with name '" + var12 + "'"
                        );
                    }

                    var9 = var10.getType();
                    var11 = new PropertyBasedObjectIdGenerator(var7.getScope());
                } else {
                    JavaType var15 = var1.constructType(var8);
                    var9 = var1.getTypeFactory().findTypeParameters(var15, ObjectIdGenerator.class)[0];
                    var10 = null;
                    var11 = var1.objectIdGeneratorInstance(var6, var7);
                }

                JsonDeserializer var16 = var1.findRootValueDeserializer(var9);
                var3 = ObjectIdReader.construct(var9, var7.getPropertyName(), var11, var16, var10);
            }
        }

        BeanDeserializerBase var13 = this;
        if (var3 != null && var3 != this._objectIdReader) {
            var13 = var13.withObjectIdReader(var3);
        }

        if (var4 != null && var4.length != 0) {
            HashSet var14 = ArrayBuilders.setAndArray(var13._ignorableProps, var4);
            var13 = var13.withIgnorableProperties(var14);
        }

        return var13;
    }

    protected SettableBeanProperty _resolveManagedReferenceProperty(DeserializationContext var1, SettableBeanProperty var2) {
        String var3 = var2.getManagedReferenceName();
        if (var3 == null) {
            return var2;
        }

        JsonDeserializer var4 = var2.getValueDeserializer();
        SettableBeanProperty var5 = null;
        boolean var6 = false;
        if (var4 instanceof BeanDeserializerBase) {
            var5 = ((BeanDeserializerBase)var4).findBackReference(var3);
        } else if (var4 instanceof ContainerDeserializerBase) {
            JsonDeserializer var7 = ((ContainerDeserializerBase)var4).getContentDeserializer();
            if (!(var7 instanceof BeanDeserializerBase)) {
                String var8 = var7 == null ? "NULL" : var7.getClass().getName();
                throw new IllegalArgumentException(
                    "Can not handle managed/back reference '"
                        + var3
                        + "': value deserializer is of type ContainerDeserializerBase, but content type is not handled by a BeanDeserializer "
                        + " (instead it's of type "
                        + var8
                        + ")"
                );
            }

            var5 = ((BeanDeserializerBase)var7).findBackReference(var3);
            var6 = true;
        } else {
            if (!(var4 instanceof AbstractDeserializer)) {
                throw new IllegalArgumentException(
                    "Can not handle managed/back reference '"
                        + var3
                        + "': type for value deserializer is not BeanDeserializer or ContainerDeserializerBase, but "
                        + var4.getClass().getName()
                );
            }

            var5 = ((AbstractDeserializer)var4).findBackReference(var3);
        }

        if (var5 == null) {
            throw new IllegalArgumentException(
                "Can not handle managed/back reference '" + var3 + "': no back reference property found from type " + var2.getType()
            );
        } else {
            JavaType var10 = this._beanType;
            JavaType var11 = var5.getType();
            if (!var11.getRawClass().isAssignableFrom(var10.getRawClass())) {
                throw new IllegalArgumentException(
                    "Can not handle managed/back reference '"
                        + var3
                        + "': back reference type ("
                        + var11.getRawClass().getName()
                        + ") not compatible with managed type ("
                        + var10.getRawClass().getName()
                        + ")"
                );
            } else {
                return new ManagedReferenceProperty(var2, var3, var5, this._classAnnotations, var6);
            }
        }
    }

    protected SettableBeanProperty _resolveUnwrappedProperty(DeserializationContext var1, SettableBeanProperty var2) {
        AnnotatedMember var3 = var2.getMember();
        if (var3 != null) {
            NameTransformer var4 = var1.getAnnotationIntrospector().findUnwrappingNameTransformer(var3);
            if (var4 != null) {
                JsonDeserializer var5 = var2.getValueDeserializer();
                JsonDeserializer var6 = var5.unwrappingDeserializer(var4);
                if (var6 != var5 && var6 != null) {
                    return var2.withValueDeserializer(var6);
                }
            }
        }

        return null;
    }

    protected SettableBeanProperty _resolveInnerClassValuedProperty(DeserializationContext var1, SettableBeanProperty var2) {
        JsonDeserializer var3 = var2.getValueDeserializer();
        if (var3 instanceof BeanDeserializerBase) {
            BeanDeserializerBase var4 = (BeanDeserializerBase)var3;
            ValueInstantiator var5 = var4.getValueInstantiator();
            if (!var5.canCreateUsingDefault()) {
                Class var6 = var2.getType().getRawClass();
                Class var7 = ClassUtil.getOuterClass(var6);
                if (var7 != null && var7 == this._beanType.getRawClass()) {
                    for (Constructor var11 : var6.getConstructors()) {
                        Class[] var12 = var11.getParameterTypes();
                        if (var12.length == 1 && var12[0] == var7) {
                            if (var1.getConfig().canOverrideAccessModifiers()) {
                                ClassUtil.checkAndFixAccess(var11);
                            }

                            return new InnerClassProperty(var2, var11);
                        }
                    }
                }
            }
        }

        return var2;
    }

    @Override
    public boolean isCachable() {
        return true;
    }

    @Override
    public ObjectIdReader getObjectIdReader() {
        return this._objectIdReader;
    }

    public boolean hasProperty(String var1) {
        return this._beanProperties.find(var1) != null;
    }

    public boolean hasViews() {
        return this._needViewProcesing;
    }

    public int getPropertyCount() {
        return this._beanProperties.size();
    }

    @Override
    public Collection<Object> getKnownPropertyNames() {
        ArrayList var1 = new ArrayList();

        for (SettableBeanProperty var3 : this._beanProperties) {
            var1.add(var3.getName());
        }

        return var1;
    }

    public final Class<?> getBeanClass() {
        return this._beanType.getRawClass();
    }

    @Override
    public JavaType getValueType() {
        return this._beanType;
    }

    public Iterator<SettableBeanProperty> properties() {
        if (this._beanProperties == null) {
            throw new IllegalStateException("Can only call after BeanDeserializer has been resolved");
        } else {
            return this._beanProperties.iterator();
        }
    }

    public Iterator<SettableBeanProperty> creatorProperties() {
        return this._propertyBasedCreator == null
            ? Collections.<SettableBeanProperty>emptyList().iterator()
            : this._propertyBasedCreator.properties().iterator();
    }

    public SettableBeanProperty findProperty(String var1) {
        SettableBeanProperty var2 = this._beanProperties == null ? null : this._beanProperties.find(var1);
        if (var2 == null && this._propertyBasedCreator != null) {
            var2 = this._propertyBasedCreator.findCreatorProperty(var1);
        }

        return var2;
    }

    public SettableBeanProperty findBackReference(String var1) {
        return this._backRefs == null ? null : this._backRefs.get(var1);
    }

    public ValueInstantiator getValueInstantiator() {
        return this._valueInstantiator;
    }

    @Override
    public final Object deserializeWithType(JsonParser var1, DeserializationContext var2, TypeDeserializer var3) {
        if (this._objectIdReader != null) {
            JsonToken var4 = var1.getCurrentToken();
            if (var4 != null && var4.isScalarValue()) {
                return this.deserializeFromObjectId(var1, var2);
            }
        }

        return var3.deserializeTypedFromObject(var1, var2);
    }

    protected Object deserializeFromObjectId(JsonParser var1, DeserializationContext var2) {
        Object var3 = this._objectIdReader.deserializer.deserialize(var1, var2);
        ReadableObjectId var4 = var2.findObjectId(var3, this._objectIdReader.generator);
        Object var5 = var4.item;
        if (var5 == null) {
            throw new IllegalStateException("Could not resolve Object Id [" + var3 + "] -- unresolved forward-reference?");
        } else {
            return var5;
        }
    }

    protected void injectValues(DeserializationContext var1, Object var2) {
        for (ValueInjector var6 : this._injectables) {
            var6.inject(var1, var2);
        }
    }

    @Override
    protected void handleUnknownProperty(JsonParser var1, DeserializationContext var2, Object var3, String var4) {
        if (!this._ignoreAllUnknown && (this._ignorableProps == null || !this._ignorableProps.contains(var4))) {
            super.handleUnknownProperty(var1, var2, var3, var4);
        } else {
            var1.skipChildren();
        }
    }

    protected Object handleUnknownProperties(DeserializationContext var1, Object var2, TokenBuffer var3) {
        var3.writeEndObject();
        JsonParser var4 = var3.asParser();

        while (var4.nextToken() != JsonToken.END_OBJECT) {
            String var5 = var4.getCurrentName();
            var4.nextToken();
            this.handleUnknownProperty(var4, var1, var2, var5);
        }

        return var2;
    }

    protected JsonDeserializer<Object> _findSubclassDeserializer(DeserializationContext var1, Object var2, TokenBuffer var3) {
        JsonDeserializer var4;
        synchronized (this) {
            var4 = this._subDeserializers == null ? null : this._subDeserializers.get(new ClassKey(var2.getClass()));
        }

        if (var4 != null) {
            return var4;
        }

        JavaType var5 = var1.constructType(var2.getClass());
        var4 = var1.findRootValueDeserializer(var5);
        if (var4 != null) {
            synchronized (this) {
                if (this._subDeserializers == null) {
                    this._subDeserializers = new HashMap<>();
                }

                this._subDeserializers.put(new ClassKey(var2.getClass()), var4);
            }
        }

        return var4;
    }

    public void wrapAndThrow(Throwable var1, Object var2, String var3, DeserializationContext var4) {
        while (var1 instanceof InvocationTargetException && var1.getCause() != null) {
            var1 = var1.getCause();
        }

        if (var1 instanceof Error) {
            throw (Error)var1;
        }

        boolean var5 = var4 == null || var4.isEnabled(DeserializationFeature.WRAP_EXCEPTIONS);
        if (var1 instanceof IOException) {
            if (!var5 || !(var1 instanceof JsonMappingException)) {
                throw (IOException)var1;
            }
        } else if (!var5 && var1 instanceof RuntimeException) {
            throw (RuntimeException)var1;
        }

        throw JsonMappingException.wrapWithPath(var1, var2, var3);
    }

    public void wrapAndThrow(Throwable var1, Object var2, int var3, DeserializationContext var4) {
        while (var1 instanceof InvocationTargetException && var1.getCause() != null) {
            var1 = var1.getCause();
        }

        if (var1 instanceof Error) {
            throw (Error)var1;
        }

        boolean var5 = var4 == null || var4.isEnabled(DeserializationFeature.WRAP_EXCEPTIONS);
        if (var1 instanceof IOException) {
            if (!var5 || !(var1 instanceof JsonMappingException)) {
                throw (IOException)var1;
            }
        } else if (!var5 && var1 instanceof RuntimeException) {
            throw (RuntimeException)var1;
        }

        throw JsonMappingException.wrapWithPath(var1, var2, var3);
    }

    protected void wrapInstantiationProblem(Throwable var1, DeserializationContext var2) {
        while (var1 instanceof InvocationTargetException && var1.getCause() != null) {
            var1 = var1.getCause();
        }

        if (var1 instanceof Error) {
            throw (Error)var1;
        } else {
            boolean var3 = var2 == null || var2.isEnabled(DeserializationFeature.WRAP_EXCEPTIONS);
            if (var1 instanceof IOException) {
                throw (IOException)var1;
            } else if (!var3 && var1 instanceof RuntimeException) {
                throw (RuntimeException)var1;
            } else {
                throw var2.instantiationException(this._beanType.getRawClass(), var1);
            }
        }
    }
}

