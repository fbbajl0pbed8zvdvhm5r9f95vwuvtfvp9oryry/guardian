package com.fasterxml.jackson.databind.deser;

import com.fasterxml.jackson.annotation.ObjectIdGenerator;
import com.fasterxml.jackson.annotation.ObjectIdGenerators$PropertyGenerator;
import com.fasterxml.jackson.databind.AbstractTypeResolver;
import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.AnnotationIntrospector$ReferenceProperty;
import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.BeanProperty$Std;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder$Value;
import com.fasterxml.jackson.databind.cfg.DeserializerFactoryConfig;
import com.fasterxml.jackson.databind.deser.impl.FieldProperty;
import com.fasterxml.jackson.databind.deser.impl.MethodProperty;
import com.fasterxml.jackson.databind.deser.impl.ObjectIdReader;
import com.fasterxml.jackson.databind.deser.impl.PropertyBasedObjectIdGenerator;
import com.fasterxml.jackson.databind.deser.impl.SetterlessProperty;
import com.fasterxml.jackson.databind.deser.std.JdkDeserializers$AtomicReferenceDeserializer;
import com.fasterxml.jackson.databind.deser.std.ThrowableDeserializer;
import com.fasterxml.jackson.databind.introspect.AnnotatedField;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import com.fasterxml.jackson.databind.introspect.BeanPropertyDefinition;
import com.fasterxml.jackson.databind.introspect.ObjectIdInfo;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import com.fasterxml.jackson.databind.type.ClassKey;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.fasterxml.jackson.databind.util.ArrayBuilders;
import com.fasterxml.jackson.databind.util.ClassUtil;
import com.fasterxml.jackson.databind.util.SimpleBeanPropertyDefinition;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicReference;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BeanDeserializerFactory extends BasicDeserializerFactory {
    private static final Class<?>[] INIT_CAUSE_PARAMS = new Class[]{Throwable.class};
    private static final Class<?>[] NO_VIEWS = new Class[0];
    public static final BeanDeserializerFactory instance = new BeanDeserializerFactory(new DeserializerFactoryConfig());

    public BeanDeserializerFactory(DeserializerFactoryConfig var1) {
        super(var1);
    }

    @Override
    public DeserializerFactory withConfig(DeserializerFactoryConfig var1) {
        if (this._factoryConfig == var1) {
            return this;
        } else if (this.getClass() != BeanDeserializerFactory.class) {
            throw new IllegalStateException(
                "Subtype of BeanDeserializerFactory ("
                    + this.getClass().getName()
                    + ") has not properly overridden method 'withAdditionalDeserializers': can not instantiate subtype with "
                    + "additional deserializer definitions"
            );
        } else {
            return new BeanDeserializerFactory(var1);
        }
    }

    protected JsonDeserializer<Object> _findCustomBeanDeserializer(JavaType var1, DeserializationConfig var2, BeanDescription var3) {
        for (Deserializers var5 : this._factoryConfig.deserializers()) {
            JsonDeserializer var6 = var5.findBeanDeserializer(var1, var2, var3);
            if (var6 != null) {
                return var6;
            }
        }

        return null;
    }

    @Override
    public JsonDeserializer<Object> createBeanDeserializer(DeserializationContext var1, JavaType var2, BeanDescription var3) {
        DeserializationConfig var4 = var1.getConfig();
        JsonDeserializer var5 = this._findCustomBeanDeserializer(var2, var4, var3);
        if (var5 != null) {
            return var5;
        }

        if (var2.isThrowable()) {
            return this.buildThrowableDeserializer(var1, var2, var3);
        }

        if (var2.isAbstract()) {
            JavaType var6 = this.materializeAbstractType(var4, var3);
            if (var6 != null) {
                var3 = var4.introspect(var6);
                return this.buildBeanDeserializer(var1, var6, var3);
            }
        }

        JsonDeserializer var8 = this.findStdDeserializer(var4, var2);
        if (var8 != null) {
            return var8;
        } else {
            return !this.isPotentialBeanType(var2.getRawClass()) ? null : this.buildBeanDeserializer(var1, var2, var3);
        }
    }

    @Override
    public JsonDeserializer<Object> createBuilderBasedDeserializer(DeserializationContext var1, JavaType var2, BeanDescription var3, Class<?> var4) {
        JavaType var5 = var1.constructType(var4);
        BeanDescription var6 = var1.getConfig().introspectForBuilder(var5);
        return this.buildBuilderBasedDeserializer(var1, var2, var6);
    }

    protected JsonDeserializer<Object> findStdDeserializer(DeserializationConfig var1, JavaType var2) {
        Class var3 = var2.getRawClass();
        JsonDeserializer var4 = _simpleDeserializers.get(new ClassKey(var3));
        if (var4 != null) {
            return var4;
        }

        if (!AtomicReference.class.isAssignableFrom(var3)) {
            JsonDeserializer var9 = this.optionalHandlers.findDeserializer(var2, var1);
            return var9 != null ? var9 : null;
        }

        TypeFactory var5 = var1.getTypeFactory();
        JavaType[] var6 = var5.findTypeParameters(var2, AtomicReference.class);
        JavaType var7;
        if (var6 != null && var6.length >= 1) {
            var7 = var6[0];
        } else {
            var7 = TypeFactory.unknownType();
        }

        return new JdkDeserializers$AtomicReferenceDeserializer(var7);
    }

    protected JavaType materializeAbstractType(DeserializationConfig var1, BeanDescription var2) {
        JavaType var3 = var2.getType();

        for (AbstractTypeResolver var5 : this._factoryConfig.abstractTypeResolvers()) {
            JavaType var6 = var5.resolveAbstractType(var1, var3);
            if (var6 != null) {
                return var6;
            }
        }

        return null;
    }

    public JsonDeserializer<Object> buildBeanDeserializer(DeserializationContext var1, JavaType var2, BeanDescription var3) {
        ValueInstantiator var4 = this.findValueInstantiator(var1, var3);
        BeanDeserializerBuilder var5 = this.constructBeanDeserializerBuilder(var1, var3);
        var5.setValueInstantiator(var4);
        this.addBeanProps(var1, var3, var5);
        this.addObjectIdReader(var1, var3, var5);
        this.addReferenceProperties(var1, var3, var5);
        this.addInjectables(var1, var3, var5);
        DeserializationConfig var6 = var1.getConfig();
        if (this._factoryConfig.hasDeserializerModifiers()) {
            for (BeanDeserializerModifier var8 : this._factoryConfig.deserializerModifiers()) {
                var5 = var8.updateBuilder(var6, var3, var5);
            }
        }

        JsonDeserializer var10;
        if (var2.isAbstract() && !var4.canInstantiate()) {
            var10 = var5.buildAbstract();
        } else {
            var10 = var5.build();
        }

        if (this._factoryConfig.hasDeserializerModifiers()) {
            for (BeanDeserializerModifier var9 : this._factoryConfig.deserializerModifiers()) {
                var10 = var9.modifyDeserializer(var6, var3, var10);
            }
        }

        return var10;
    }

    protected JsonDeserializer<Object> buildBuilderBasedDeserializer(DeserializationContext var1, JavaType var2, BeanDescription var3) {
        ValueInstantiator var4 = this.findValueInstantiator(var1, var3);
        DeserializationConfig var5 = var1.getConfig();
        BeanDeserializerBuilder var6 = this.constructBeanDeserializerBuilder(var1, var3);
        var6.setValueInstantiator(var4);
        this.addBeanProps(var1, var3, var6);
        this.addObjectIdReader(var1, var3, var6);
        this.addReferenceProperties(var1, var3, var6);
        this.addInjectables(var1, var3, var6);
        JsonPOJOBuilder$Value var7 = var3.findPOJOBuilderConfig();
        String var8 = var7 == null ? "build" : var7.buildMethodName;
        AnnotatedMethod var9 = var3.findMethod(var8, null);
        if (var9 != null && var5.canOverrideAccessModifiers()) {
            ClassUtil.checkAndFixAccess(var9.getMember());
        }

        var6.setPOJOBuilder(var9, var7);
        if (this._factoryConfig.hasDeserializerModifiers()) {
            for (BeanDeserializerModifier var11 : this._factoryConfig.deserializerModifiers()) {
                var6 = var11.updateBuilder(var5, var3, var6);
            }
        }

        JsonDeserializer var13 = var6.buildBuilderBased(var2, var8);
        if (this._factoryConfig.hasDeserializerModifiers()) {
            for (BeanDeserializerModifier var12 : this._factoryConfig.deserializerModifiers()) {
                var13 = var12.modifyDeserializer(var5, var3, var13);
            }
        }

        return var13;
    }

    protected void addObjectIdReader(DeserializationContext var1, BeanDescription var2, BeanDeserializerBuilder var3) {
        ObjectIdInfo var4 = var2.getObjectIdInfo();
        if (var4 != null) {
            Class var5 = var4.getGeneratorType();
            JavaType var6;
            SettableBeanProperty var7;
            ObjectIdGenerator var8;
            if (var5 == ObjectIdGenerators$PropertyGenerator.class) {
                String var9 = var4.getPropertyName();
                var7 = var3.findProperty(var9);
                if (var7 == null) {
                    throw new IllegalArgumentException(
                        "Invalid Object Id definition for " + var2.getBeanClass().getName() + ": can not find property with name '" + var9 + "'"
                    );
                }

                var6 = var7.getType();
                var8 = new PropertyBasedObjectIdGenerator(var4.getScope());
            } else {
                JavaType var10 = var1.constructType(var5);
                var6 = var1.getTypeFactory().findTypeParameters(var10, ObjectIdGenerator.class)[0];
                var7 = null;
                var8 = var1.objectIdGeneratorInstance(var2.getClassInfo(), var4);
            }

            JsonDeserializer var11 = var1.findRootValueDeserializer(var6);
            var3.setObjectIdReader(ObjectIdReader.construct(var6, var4.getPropertyName(), var8, var11, var7));
        }
    }

    public JsonDeserializer<Object> buildThrowableDeserializer(DeserializationContext var1, JavaType var2, BeanDescription var3) {
        DeserializationConfig var4 = var1.getConfig();
        BeanDeserializerBuilder var5 = this.constructBeanDeserializerBuilder(var1, var3);
        var5.setValueInstantiator(this.findValueInstantiator(var1, var3));
        this.addBeanProps(var1, var3, var5);
        AnnotatedMethod var6 = var3.findMethod("initCause", INIT_CAUSE_PARAMS);
        if (var6 != null) {
            SimpleBeanPropertyDefinition var7 = new SimpleBeanPropertyDefinition(var6, "cause");
            SettableBeanProperty var8 = this.constructSettableProperty(var1, var3, var7, var6.getGenericParameterType(0));
            if (var8 != null) {
                var5.addOrReplaceProperty(var8, true);
            }
        }

        var5.addIgnorable("localizedMessage");
        var5.addIgnorable("suppressed");
        var5.addIgnorable("message");
        if (this._factoryConfig.hasDeserializerModifiers()) {
            for (BeanDeserializerModifier var12 : this._factoryConfig.deserializerModifiers()) {
                var5 = var12.updateBuilder(var4, var3, var5);
            }
        }

        JsonDeserializer var11 = var5.build();
        if (var11 instanceof BeanDeserializer) {
            var11 = new ThrowableDeserializer((BeanDeserializer)var11);
        }

        if (this._factoryConfig.hasDeserializerModifiers()) {
            for (BeanDeserializerModifier var9 : this._factoryConfig.deserializerModifiers()) {
                var11 = var9.modifyDeserializer(var4, var3, var11);
            }
        }

        return var11;
    }

    protected BeanDeserializerBuilder constructBeanDeserializerBuilder(DeserializationContext var1, BeanDescription var2) {
        return new BeanDeserializerBuilder(var2, var1.getConfig());
    }

    protected void addBeanProps(DeserializationContext var1, BeanDescription var2, BeanDeserializerBuilder var3) {
        AnnotationIntrospector var4 = var1.getAnnotationIntrospector();
        boolean var5 = false;
        Boolean var6 = var4.findIgnoreUnknownProperties(var2.getClassInfo());
        if (var6 != null) {
            var5 = var6;
            var3.setIgnoreUnknownProperties(var5);
        }

        HashSet var16 = ArrayBuilders.arrayToSet(var4.findPropertiesToIgnore(var2.getClassInfo()));

        for (String var8 : var16) {
            var3.addIgnorable(var8);
        }

        AnnotatedMethod var17 = var2.findAnySetter();
        if (var17 != null) {
            var3.setAnySetter(this.constructAnySetter(var1, var2, var17));
        }

        if (var17 == null) {
            Set var18 = var2.getIgnoredPropertyNames();
            if (var18 != null) {
                for (String var10 : var18) {
                    var3.addIgnorable(var10);
                }
            }
        }

        boolean var19 = var1.isEnabled(MapperFeature.USE_GETTERS_AS_SETTERS) && var1.isEnabled(MapperFeature.AUTO_DETECT_GETTERS);
        List var20 = this.filterBeanProps(var1, var2, var3, var2.findProperties(), var16);
        if (this._factoryConfig.hasDeserializerModifiers()) {
            for (BeanDeserializerModifier var11 : this._factoryConfig.deserializerModifiers()) {
                var20 = var11.updateProperties(var1.getConfig(), var2, var20);
            }
        }

        for (BeanPropertyDefinition var23 : var20) {
            if (var23.hasConstructorParameter()) {
                var3.addCreatorProperty(var23);
            } else {
                SettableBeanProperty var12 = null;
                if (var23.hasSetter()) {
                    Type var13 = var23.getSetter().getGenericParameterType(0);
                    var12 = this.constructSettableProperty(var1, var2, var23, var13);
                } else if (var23.hasField()) {
                    Type var24 = var23.getField().getGenericType();
                    var12 = this.constructSettableProperty(var1, var2, var23, var24);
                } else if (var19 && var23.hasGetter()) {
                    AnnotatedMethod var25 = var23.getGetter();
                    Class var14 = var25.getRawType();
                    if (Collection.class.isAssignableFrom(var14) || Map.class.isAssignableFrom(var14)) {
                        var12 = this.constructSetterlessProperty(var1, var2, var23);
                    }
                }

                if (var12 != null) {
                    Class[] var26 = var23.findViews();
                    if (var26 == null && !var1.isEnabled(MapperFeature.DEFAULT_VIEW_INCLUSION)) {
                        var26 = NO_VIEWS;
                    }

                    var12.setViews(var26);
                    var3.addProperty(var12);
                }
            }
        }
    }

    protected List<BeanPropertyDefinition> filterBeanProps(
        DeserializationContext var1, BeanDescription var2, BeanDeserializerBuilder var3, List<BeanPropertyDefinition> var4, Set<String> var5
    ) {
        ArrayList var6 = new ArrayList(Math.max(4, var4.size()));
        HashMap var7 = new HashMap();

        for (BeanPropertyDefinition var9 : var4) {
            String var10 = var9.getName();
            if (!var5.contains(var10)) {
                if (!var9.hasConstructorParameter()) {
                    Class var11 = null;
                    if (var9.hasSetter()) {
                        var11 = var9.getSetter().getRawParameterType(0);
                    } else if (var9.hasField()) {
                        var11 = var9.getField().getRawType();
                    }

                    if (var11 != null && this.isIgnorableType(var1.getConfig(), var2, var11, var7)) {
                        var3.addIgnorable(var10);
                        continue;
                    }
                }

                var6.add(var9);
            }
        }

        return var6;
    }

    protected void addReferenceProperties(DeserializationContext var1, BeanDescription var2, BeanDeserializerBuilder var3) {
        Map var4 = var2.findBackReferenceProperties();
        if (var4 != null) {
            for (Entry var6 : var4.entrySet()) {
                String var7 = (String)var6.getKey();
                AnnotatedMember var8 = (AnnotatedMember)var6.getValue();
                Type var9;
                if (var8 instanceof AnnotatedMethod) {
                    var9 = ((AnnotatedMethod)var8).getGenericParameterType(0);
                } else {
                    var9 = var8.getRawType();
                }

                SimpleBeanPropertyDefinition var10 = new SimpleBeanPropertyDefinition(var8);
                var3.addBackReferenceProperty(var7, this.constructSettableProperty(var1, var2, var10, var9));
            }
        }
    }

    protected void addInjectables(DeserializationContext var1, BeanDescription var2, BeanDeserializerBuilder var3) {
        Map var4 = var2.findInjectables();
        if (var4 != null) {
            boolean var5 = var1.canOverrideAccessModifiers();

            for (Entry var7 : var4.entrySet()) {
                AnnotatedMember var8 = (AnnotatedMember)var7.getValue();
                if (var5) {
                    var8.fixAccess();
                }

                var3.addInjectable(var8.getName(), var2.resolveType(var8.getGenericType()), var2.getClassAnnotations(), var8, var7.getKey());
            }
        }
    }

    protected SettableAnyProperty constructAnySetter(DeserializationContext var1, BeanDescription var2, AnnotatedMethod var3) {
        if (var1.canOverrideAccessModifiers()) {
            var3.fixAccess();
        }

        JavaType var4 = var2.bindingsForBeanType().resolveType(var3.getGenericParameterType(1));
        BeanProperty$Std var5 = new BeanProperty$Std(var3.getName(), var4, var2.getClassAnnotations(), var3);
        var4 = this.resolveType(var1, var2, var4, var3);
        JsonDeserializer var6 = this.findDeserializerFromAnnotation(var1, var3);
        if (var6 != null) {
            return new SettableAnyProperty(var5, var3, var4, var6);
        }

        var4 = this.modifyTypeByAnnotation(var1, var3, var4);
        return new SettableAnyProperty(var5, var3, var4, null);
    }

    protected SettableBeanProperty constructSettableProperty(DeserializationContext var1, BeanDescription var2, BeanPropertyDefinition var3, Type var4) {
        AnnotatedMember var5 = var3.getMutator();
        if (var1.canOverrideAccessModifiers()) {
            var5.fixAccess();
        }

        JavaType var6 = var2.resolveType(var4);
        BeanProperty$Std var7 = new BeanProperty$Std(var3.getName(), var6, var2.getClassAnnotations(), var5);
        JavaType var8 = this.resolveType(var1, var2, var6, var5);
        if (var8 != var6) {
            var7 = var7.withType(var8);
        }

        JsonDeserializer var9 = this.findDeserializerFromAnnotation(var1, var5);
        var8 = this.modifyTypeByAnnotation(var1, var5, var8);
        TypeDeserializer var10 = var8.getTypeHandler();
        SettableBeanProperty var11;
        if (var5 instanceof AnnotatedMethod) {
            var11 = new MethodProperty(var3, var8, var10, var2.getClassAnnotations(), (AnnotatedMethod)var5);
        } else {
            var11 = new FieldProperty(var3, var8, var10, var2.getClassAnnotations(), (AnnotatedField)var5);
        }

        if (var9 != null) {
            var11 = var11.withValueDeserializer(var9);
        }

        AnnotationIntrospector$ReferenceProperty var12 = var3.findReferenceType();
        if (var12 != null && var12.isManagedReference()) {
            var11.setManagedReferenceName(var12.getName());
        }

        return var11;
    }

    protected SettableBeanProperty constructSetterlessProperty(DeserializationContext var1, BeanDescription var2, BeanPropertyDefinition var3) {
        AnnotatedMethod var4 = var3.getGetter();
        if (var1.canOverrideAccessModifiers()) {
            var4.fixAccess();
        }

        JavaType var5 = var4.getType(var2.bindingsForBeanType());
        JsonDeserializer var6 = this.findDeserializerFromAnnotation(var1, var4);
        var5 = this.modifyTypeByAnnotation(var1, var4, var5);
        TypeDeserializer var7 = var5.getTypeHandler();
        SettableBeanProperty var8 = new SetterlessProperty(var3, var5, var7, var2.getClassAnnotations(), var4);
        if (var6 != null) {
            var8 = var8.withValueDeserializer(var6);
        }

        return var8;
    }

    protected boolean isPotentialBeanType(Class<?> var1) {
        String var2 = ClassUtil.canBeABeanType(var1);
        if (var2 != null) {
            throw new IllegalArgumentException("Can not deserialize Class " + var1.getName() + " (of type " + var2 + ") as a Bean");
        } else if (ClassUtil.isProxyType(var1)) {
            throw new IllegalArgumentException("Can not deserialize Proxy class " + var1.getName() + " as a Bean");
        } else {
            var2 = ClassUtil.isLocalType(var1, true);
            if (var2 != null) {
                throw new IllegalArgumentException("Can not deserialize Class " + var1.getName() + " (of type " + var2 + ") as a Bean");
            } else {
                return true;
            }
        }
    }

    protected boolean isIgnorableType(DeserializationConfig var1, BeanDescription var2, Class<?> var3, Map<Class<?>, Boolean> var4) {
        Boolean var5 = (Boolean)var4.get(var3);
        if (var5 == null) {
            BeanDescription var6 = var1.introspectClassAnnotations(var3);
            var5 = var1.getAnnotationIntrospector().isIgnorableType(var6.getClassInfo());
            if (var5 == null) {
                var5 = Boolean.FALSE;
            }
        }

        return var5;
    }
}

