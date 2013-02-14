package com.fasterxml.jackson.databind.deser;

import com.fasterxml.jackson.databind.AbstractTypeResolver;
import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.BeanProperty$Std;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.KeyDeserializer;
import com.fasterxml.jackson.databind.annotation.NoClass;
import com.fasterxml.jackson.databind.cfg.DeserializerFactoryConfig;
import com.fasterxml.jackson.databind.cfg.HandlerInstantiator;
import com.fasterxml.jackson.databind.deser.impl.CreatorCollector;
import com.fasterxml.jackson.databind.deser.std.CollectionDeserializer;
import com.fasterxml.jackson.databind.deser.std.DateDeserializers;
import com.fasterxml.jackson.databind.deser.std.EnumDeserializer;
import com.fasterxml.jackson.databind.deser.std.EnumMapDeserializer;
import com.fasterxml.jackson.databind.deser.std.EnumSetDeserializer;
import com.fasterxml.jackson.databind.deser.std.JacksonDeserializers;
import com.fasterxml.jackson.databind.deser.std.JdkDeserializers;
import com.fasterxml.jackson.databind.deser.std.JsonNodeDeserializer;
import com.fasterxml.jackson.databind.deser.std.MapDeserializer;
import com.fasterxml.jackson.databind.deser.std.NumberDeserializers;
import com.fasterxml.jackson.databind.deser.std.ObjectArrayDeserializer;
import com.fasterxml.jackson.databind.deser.std.PrimitiveArrayDeserializers;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.deser.std.StdKeyDeserializers;
import com.fasterxml.jackson.databind.deser.std.StringCollectionDeserializer;
import com.fasterxml.jackson.databind.deser.std.StringDeserializer;
import com.fasterxml.jackson.databind.deser.std.UntypedObjectDeserializer;
import com.fasterxml.jackson.databind.ext.OptionalHandlerFactory;
import com.fasterxml.jackson.databind.introspect.Annotated;
import com.fasterxml.jackson.databind.introspect.AnnotatedClass;
import com.fasterxml.jackson.databind.introspect.AnnotatedConstructor;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import com.fasterxml.jackson.databind.introspect.AnnotatedParameter;
import com.fasterxml.jackson.databind.introspect.VisibilityChecker;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import com.fasterxml.jackson.databind.jsontype.TypeResolverBuilder;
import com.fasterxml.jackson.databind.type.ArrayType;
import com.fasterxml.jackson.databind.type.ClassKey;
import com.fasterxml.jackson.databind.type.CollectionLikeType;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.databind.type.MapLikeType;
import com.fasterxml.jackson.databind.type.MapType;
import com.fasterxml.jackson.databind.util.ClassUtil;
import com.fasterxml.jackson.databind.util.EnumResolver;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class BasicDeserializerFactory extends DeserializerFactory {
    protected static final HashMap<ClassKey, JsonDeserializer<Object>> _simpleDeserializers = new HashMap<>();
    protected static final HashMap<JavaType, JsonDeserializer<Object>> _arrayDeserializers = PrimitiveArrayDeserializers.getAll();
    protected static final HashMap<JavaType, KeyDeserializer> _keyDeserializers = StdKeyDeserializers.constructAll();
    static final HashMap<String, Class<? extends Map>> _mapFallbacks = new HashMap<>();
    static final HashMap<String, Class<? extends Collection>> _collectionFallbacks;
    protected OptionalHandlerFactory optionalHandlers = OptionalHandlerFactory.instance;
    protected final DeserializerFactoryConfig _factoryConfig;

    private static void _add(Map<ClassKey, JsonDeserializer<Object>> var0, StdDeserializer<?>[] var1) {
        for (StdDeserializer var5 : var1) {
            _add(var0, var5.getValueClass(), var5);
        }
    }

    private static void _add(Map<ClassKey, JsonDeserializer<Object>> var0, Class<?> var1, StdDeserializer<?> var2) {
        StdDeserializer var3 = var2;
        var0.put(new ClassKey(var1), var3);
    }

    protected BasicDeserializerFactory(DeserializerFactoryConfig var1) {
        this._factoryConfig = var1;
    }

    protected abstract DeserializerFactory withConfig(DeserializerFactoryConfig deserializerFactoryConfig);

    @Override
    public final DeserializerFactory withAdditionalDeserializers(Deserializers var1) {
        return this.withConfig(this._factoryConfig.withAdditionalDeserializers(var1));
    }

    @Override
    public final DeserializerFactory withAdditionalKeyDeserializers(KeyDeserializers var1) {
        return this.withConfig(this._factoryConfig.withAdditionalKeyDeserializers(var1));
    }

    @Override
    public final DeserializerFactory withDeserializerModifier(BeanDeserializerModifier var1) {
        return this.withConfig(this._factoryConfig.withDeserializerModifier(var1));
    }

    @Override
    public final DeserializerFactory withAbstractTypeResolver(AbstractTypeResolver var1) {
        return this.withConfig(this._factoryConfig.withAbstractTypeResolver(var1));
    }

    @Override
    public final DeserializerFactory withValueInstantiators(ValueInstantiators var1) {
        return this.withConfig(this._factoryConfig.withValueInstantiators(var1));
    }

    @Override
    public JavaType mapAbstractType(DeserializationConfig var1, JavaType var2) {
        while (true) {
            JavaType var3 = this._mapAbstractType2(var1, var2);
            if (var3 == null) {
                return var2;
            }

            Class var4 = var2.getRawClass();
            Class var5 = var3.getRawClass();
            if (var4 == var5 || !var4.isAssignableFrom(var5)) {
                throw new IllegalArgumentException("Invalid abstract type resolution from " + var2 + " to " + var3 + ": latter is not a subtype of former");
            }

            var2 = var3;
        }
    }

    private JavaType _mapAbstractType2(DeserializationConfig var1, JavaType var2) {
        Class var3 = var2.getRawClass();
        if (this._factoryConfig.hasAbstractTypeResolvers()) {
            for (AbstractTypeResolver var5 : this._factoryConfig.abstractTypeResolvers()) {
                JavaType var6 = var5.findTypeMapping(var1, var2);
                if (var6 != null && var6.getRawClass() != var3) {
                    return var6;
                }
            }
        }

        return null;
    }

    @Override
    public ValueInstantiator findValueInstantiator(DeserializationContext var1, BeanDescription var2) {
        DeserializationConfig var3 = var1.getConfig();
        ValueInstantiator var4 = null;
        AnnotatedClass var5 = var2.getClassInfo();
        Object var6 = var1.getAnnotationIntrospector().findValueInstantiator(var5);
        if (var6 != null) {
            var4 = this._valueInstantiatorInstance(var3, var5, var6);
        }

        if (var4 == null) {
            var4 = this._findStdValueInstantiator(var3, var2);
            if (var4 == null) {
                var4 = this._constructDefaultValueInstantiator(var1, var2);
            }
        }

        if (this._factoryConfig.hasValueInstantiators()) {
            for (ValueInstantiators var8 : this._factoryConfig.valueInstantiators()) {
                var4 = var8.findValueInstantiator(var3, var2, var4);
                if (var4 == null) {
                    throw new JsonMappingException(
                        "Broken registered ValueInstantiators (of type " + var8.getClass().getName() + "): returned null ValueInstantiator"
                    );
                }
            }
        }

        return var4;
    }

    private ValueInstantiator _findStdValueInstantiator(DeserializationConfig var1, BeanDescription var2) {
        return JacksonDeserializers.findValueInstantiator(var1, var2);
    }

    protected ValueInstantiator _constructDefaultValueInstantiator(DeserializationContext var1, BeanDescription var2) {
        boolean var3 = var1.canOverrideAccessModifiers();
        CreatorCollector var4 = new CreatorCollector(var2, var3);
        AnnotationIntrospector var5 = var1.getAnnotationIntrospector();
        if (var2.getType().isConcrete()) {
            AnnotatedConstructor var6 = var2.findDefaultConstructor();
            if (var6 != null) {
                if (var3) {
                    ClassUtil.checkAndFixAccess(var6.getAnnotated());
                }

                var4.setDefaultConstructor(var6);
            }
        }

        DeserializationConfig var8 = var1.getConfig();
        VisibilityChecker var7 = var8.getDefaultVisibilityChecker();
        var7 = var8.getAnnotationIntrospector().findAutoDetectVisibility(var2.getClassInfo(), var7);
        this._addDeserializerFactoryMethods(var1, var2, var7, var5, var4);
        this._addDeserializerConstructors(var1, var2, var7, var5, var4);
        return var4.constructValueInstantiator(var8);
    }

    public ValueInstantiator _valueInstantiatorInstance(DeserializationConfig var1, Annotated var2, Object var3) {
        if (var3 == null) {
            return null;
        }

        ValueInstantiator var4;
        if (var3 instanceof ValueInstantiator) {
            var4 = (ValueInstantiator)var3;
        } else {
            if (!(var3 instanceof Class)) {
                throw new IllegalStateException(
                    "AnnotationIntrospector returned key deserializer definition of type "
                        + var3.getClass().getName()
                        + "; expected type KeyDeserializer or Class<KeyDeserializer> instead"
                );
            }

            Class var5 = (Class)var3;
            if (var5 == NoClass.class) {
                return null;
            }

            if (!ValueInstantiator.class.isAssignableFrom(var5)) {
                throw new IllegalStateException("AnnotationIntrospector returned Class " + var5.getName() + "; expected Class<ValueInstantiator>");
            }

            HandlerInstantiator var6 = var1.getHandlerInstantiator();
            if (var6 != null) {
                var4 = var6.valueInstantiatorInstance(var1, var2, var5);
            } else {
                var4 = ClassUtil.createInstance(var5, var1.canOverrideAccessModifiers());
            }
        }

        return var4;
    }

    protected void _addDeserializerConstructors(
        DeserializationContext var1, BeanDescription var2, VisibilityChecker<?> var3, AnnotationIntrospector var4, CreatorCollector var5
    ) {
        for (AnnotatedConstructor var7 : var2.getConstructors()) {
            int var8 = var7.getParameterCount();
            if (var8 >= 1) {
                boolean var9 = var4.hasCreatorAnnotation(var7);
                boolean var10 = var3.isCreatorVisible(var7);
                if (var8 == 1) {
                    this._handleSingleArgumentConstructor(var1, var2, var3, var4, var5, var7, var9, var10);
                } else if (var9 || var10) {
                    AnnotatedParameter var11 = null;
                    int var12 = 0;
                    int var13 = 0;
                    CreatorProperty[] var14 = new CreatorProperty[var8];

                    for (int var15 = 0; var15 < var8; var15++) {
                        AnnotatedParameter var16 = var7.getParameter(var15);
                        String var17 = var16 == null ? null : var4.findDeserializationName(var16);
                        Object var18 = var4.findInjectableValueId(var16);
                        if (var17 != null && var17.length() > 0) {
                            var12++;
                            var14[var15] = this.constructCreatorProperty(var1, var2, var17, var15, var16, var18);
                        } else if (var18 != null) {
                            var13++;
                            var14[var15] = this.constructCreatorProperty(var1, var2, var17, var15, var16, var18);
                        } else if (var11 == null) {
                            var11 = var16;
                        }
                    }

                    if (var9 || var12 > 0 || var13 > 0) {
                        if (var12 + var13 != var8) {
                            if (var12 != 0 || var13 + 1 != var8) {
                                throw new IllegalArgumentException(
                                    "Argument #"
                                        + var11.getIndex()
                                        + " of constructor "
                                        + var7
                                        + " has no property name annotation; must have name when multiple-paramater constructor annotated as Creator"
                                );
                            }

                            var5.addDelegatingCreator(var7, var14);
                        } else {
                            var5.addPropertyCreator(var7, var14);
                        }
                    }
                }
            }
        }
    }

    protected boolean _handleSingleArgumentConstructor(
        DeserializationContext var1,
        BeanDescription var2,
        VisibilityChecker<?> var3,
        AnnotationIntrospector var4,
        CreatorCollector var5,
        AnnotatedConstructor var6,
        boolean var7,
        boolean var8
    ) {
        AnnotatedParameter var9 = var6.getParameter(0);
        String var10 = var4.findDeserializationName(var9);
        Object var11 = var4.findInjectableValueId(var9);
        if (var11 == null && (var10 == null || var10.length() <= 0)) {
            Class var13 = var6.getRawParameterType(0);
            if (var13 == String.class) {
                if (var7 || var8) {
                    var5.addStringCreator(var6);
                }

                return true;
            } else if (var13 != int.class && var13 != Integer.class) {
                if (var13 != long.class && var13 != Long.class) {
                    if (var13 != double.class && var13 != Double.class) {
                        if (var7) {
                            var5.addDelegatingCreator(var6, null);
                            return true;
                        } else {
                            return false;
                        }
                    } else {
                        if (var7 || var8) {
                            var5.addDoubleCreator(var6);
                        }

                        return true;
                    }
                } else {
                    if (var7 || var8) {
                        var5.addLongCreator(var6);
                    }

                    return true;
                }
            } else {
                if (var7 || var8) {
                    var5.addIntCreator(var6);
                }

                return true;
            }
        } else {
            CreatorProperty[] var12 = new CreatorProperty[]{this.constructCreatorProperty(var1, var2, var10, 0, var9, var11)};
            var5.addPropertyCreator(var6, var12);
            return true;
        }
    }

    protected void _addDeserializerFactoryMethods(
        DeserializationContext var1, BeanDescription var2, VisibilityChecker<?> var3, AnnotationIntrospector var4, CreatorCollector var5
    ) {
        DeserializationConfig var6 = var1.getConfig();
        Iterator var7 = var2.getFactoryMethods().iterator();

        while (true) {
            AnnotatedMethod var8;
            int var9;
            boolean var10;
            while (true) {
                if (!var7.hasNext()) {
                    return;
                }

                var8 = (AnnotatedMethod)var7.next();
                var9 = var8.getParameterCount();
                if (var9 >= 1) {
                    var10 = var4.hasCreatorAnnotation(var8);
                    if (var9 == 1) {
                        AnnotatedParameter var11 = var8.getParameter(0);
                        String var12 = var4.findDeserializationName(var11);
                        Object var13 = var4.findInjectableValueId(var11);
                        if (var13 != null || var12 != null && var12.length() != 0) {
                            break;
                        }

                        this._handleSingleArgumentFactory(var6, var2, var3, var4, var5, var8, var10);
                    } else {
                        if (!var4.hasCreatorAnnotation(var8)) {
                            continue;
                        }
                        break;
                    }
                }
            }

            AnnotatedParameter var19 = null;
            CreatorProperty[] var20 = new CreatorProperty[var9];
            int var21 = 0;
            int var14 = 0;

            for (int var15 = 0; var15 < var9; var15++) {
                AnnotatedParameter var16 = var8.getParameter(var15);
                String var17 = var4.findDeserializationName(var16);
                Object var18 = var4.findInjectableValueId(var16);
                if (var17 != null && var17.length() > 0) {
                    var21++;
                    var20[var15] = this.constructCreatorProperty(var1, var2, var17, var15, var16, var18);
                } else if (var18 != null) {
                    var14++;
                    var20[var15] = this.constructCreatorProperty(var1, var2, var17, var15, var16, var18);
                } else if (var19 == null) {
                    var19 = var16;
                }
            }

            if (var10 || var21 > 0 || var14 > 0) {
                if (var21 + var14 != var9) {
                    if (var21 != 0 || var14 + 1 != var9) {
                        throw new IllegalArgumentException(
                            "Argument #"
                                + var19.getIndex()
                                + " of factory method "
                                + var8
                                + " has no property name annotation; must have name when multiple-paramater constructor annotated as Creator"
                        );
                    }

                    var5.addDelegatingCreator(var8, var20);
                } else {
                    var5.addPropertyCreator(var8, var20);
                }
            }
        }
    }

    protected boolean _handleSingleArgumentFactory(
        DeserializationConfig var1,
        BeanDescription var2,
        VisibilityChecker<?> var3,
        AnnotationIntrospector var4,
        CreatorCollector var5,
        AnnotatedMethod var6,
        boolean var7
    ) {
        Class var8 = var6.getRawParameterType(0);
        if (var8 == String.class) {
            if (var7 || var3.isCreatorVisible(var6)) {
                var5.addStringCreator(var6);
            }

            return true;
        } else if (var8 != int.class && var8 != Integer.class) {
            if (var8 != long.class && var8 != Long.class) {
                if (var8 != double.class && var8 != Double.class) {
                    if (var8 != boolean.class && var8 != Boolean.class) {
                        if (var4.hasCreatorAnnotation(var6)) {
                            var5.addDelegatingCreator(var6, null);
                            return true;
                        } else {
                            return false;
                        }
                    } else {
                        if (var7 || var3.isCreatorVisible(var6)) {
                            var5.addBooleanCreator(var6);
                        }

                        return true;
                    }
                } else {
                    if (var7 || var3.isCreatorVisible(var6)) {
                        var5.addDoubleCreator(var6);
                    }

                    return true;
                }
            } else {
                if (var7 || var3.isCreatorVisible(var6)) {
                    var5.addLongCreator(var6);
                }

                return true;
            }
        } else {
            if (var7 || var3.isCreatorVisible(var6)) {
                var5.addIntCreator(var6);
            }

            return true;
        }
    }

    protected CreatorProperty constructCreatorProperty(
        DeserializationContext var1, BeanDescription var2, String var3, int var4, AnnotatedParameter var5, Object var6
    ) {
        DeserializationConfig var7 = var1.getConfig();
        JavaType var8 = var7.getTypeFactory().constructType(var5.getParameterType(), var2.bindingsForBeanType());
        BeanProperty$Std var9 = new BeanProperty$Std(var3, var8, var2.getClassAnnotations(), var5);
        JavaType var10 = this.resolveType(var1, var2, var8, var5);
        if (var10 != var8) {
            var9 = var9.withType(var10);
        }

        JsonDeserializer var11 = this.findDeserializerFromAnnotation(var1, var5);
        var10 = this.modifyTypeByAnnotation(var1, var5, var10);
        TypeDeserializer var12 = var10.getTypeHandler();
        if (var12 == null) {
            var12 = this.findTypeDeserializer(var7, var10);
        }

        CreatorProperty var13 = new CreatorProperty(var3, var10, var12, var2.getClassAnnotations(), var5, var4, var6);
        if (var11 != null) {
            var13 = var13.withValueDeserializer(var11);
        }

        return var13;
    }

    @Override
    public JsonDeserializer<?> createArrayDeserializer(DeserializationContext var1, ArrayType var2, BeanDescription var3) {
        JavaType var4 = var2.getContentType();
        JsonDeserializer var5 = var4.getValueHandler();
        if (var5 == null) {
            JsonDeserializer var6 = _arrayDeserializers.get(var4);
            if (var6 != null) {
                JsonDeserializer var9 = this._findCustomArrayDeserializer(var2, var1.getConfig(), var3, null, var5);
                if (var9 != null) {
                    return var9;
                }

                return var6;
            }

            if (var4.isPrimitive()) {
                throw new IllegalArgumentException("Internal error: primitive type (" + var2 + ") passed, no array deserializer found");
            }
        }

        TypeDeserializer var8 = var4.getTypeHandler();
        if (var8 == null) {
            var8 = this.findTypeDeserializer(var1.getConfig(), var4);
        }

        JsonDeserializer var7 = this._findCustomArrayDeserializer(var2, var1.getConfig(), var3, var8, var5);
        return var7 != null ? var7 : new ObjectArrayDeserializer(var2, var5, var8);
    }

    protected JsonDeserializer<?> _findCustomArrayDeserializer(
        ArrayType var1, DeserializationConfig var2, BeanDescription var3, TypeDeserializer var4, JsonDeserializer<?> var5
    ) {
        for (Deserializers var7 : this._factoryConfig.deserializers()) {
            JsonDeserializer var8 = var7.findArrayDeserializer(var1, var2, var3, var4, var5);
            if (var8 != null) {
                return var8;
            }
        }

        return null;
    }

    @Override
    public JsonDeserializer<?> createCollectionDeserializer(DeserializationContext var1, CollectionType var2, BeanDescription var3) {
        JavaType var4 = var2.getContentType();
        JsonDeserializer var5 = var4.getValueHandler();
        TypeDeserializer var6 = var4.getTypeHandler();
        if (var6 == null) {
            var6 = this.findTypeDeserializer(var1.getConfig(), var4);
        }

        JsonDeserializer var7 = this._findCustomCollectionDeserializer(var2, var1.getConfig(), var3, var6, var5);
        if (var7 != null) {
            return var7;
        }

        Class var8 = var2.getRawClass();
        if (var5 == null && EnumSet.class.isAssignableFrom(var8)) {
            return new EnumSetDeserializer(var4, null);
        }

        if (var2.isInterface() || var2.isAbstract()) {
            Class var9 = _collectionFallbacks.get(var8.getName());
            if (var9 == null) {
                throw new IllegalArgumentException("Can not find a deserializer for non-concrete Collection type " + var2);
            }

            var8 = var9;
            var2 = (CollectionType)var1.getConfig().constructSpecializedType(var2, var8);
            var3 = var1.getConfig().introspectForCreation(var2);
        }

        ValueInstantiator var11 = this.findValueInstantiator(var1, var3);
        return var4.getRawClass() == String.class ? new StringCollectionDeserializer(var2, var5, var11) : new CollectionDeserializer(var2, var5, var6, var11);
    }

    @Override
    public JsonDeserializer<?> createCollectionLikeDeserializer(DeserializationContext var1, CollectionLikeType var2, BeanDescription var3) {
        JavaType var4 = var2.getContentType();
        JsonDeserializer var5 = var4.getValueHandler();
        TypeDeserializer var6 = var4.getTypeHandler();
        if (var6 == null) {
            var6 = this.findTypeDeserializer(var1.getConfig(), var4);
        }

        return this._findCustomCollectionLikeDeserializer(var2, var1.getConfig(), var3, var6, var5);
    }

    protected JsonDeserializer<?> _findCustomCollectionDeserializer(
        CollectionType var1, DeserializationConfig var2, BeanDescription var3, TypeDeserializer var4, JsonDeserializer<?> var5
    ) {
        for (Deserializers var7 : this._factoryConfig.deserializers()) {
            JsonDeserializer var8 = var7.findCollectionDeserializer(var1, var2, var3, var4, var5);
            if (var8 != null) {
                return var8;
            }
        }

        return null;
    }

    protected JsonDeserializer<?> _findCustomCollectionLikeDeserializer(
        CollectionLikeType var1, DeserializationConfig var2, BeanDescription var3, TypeDeserializer var4, JsonDeserializer<?> var5
    ) {
        for (Deserializers var7 : this._factoryConfig.deserializers()) {
            JsonDeserializer var8 = var7.findCollectionLikeDeserializer(var1, var2, var3, var4, var5);
            if (var8 != null) {
                return var8;
            }
        }

        return null;
    }

    @Override
    public JsonDeserializer<?> createMapDeserializer(DeserializationContext var1, MapType var2, BeanDescription var3) {
        DeserializationConfig var4 = var1.getConfig();
        JavaType var5 = var2.getKeyType();
        JavaType var6 = var2.getContentType();
        JsonDeserializer var7 = var6.getValueHandler();
        KeyDeserializer var8 = var5.getValueHandler();
        TypeDeserializer var9 = var6.getTypeHandler();
        if (var9 == null) {
            var9 = this.findTypeDeserializer(var4, var6);
        }

        JsonDeserializer var10 = this._findCustomMapDeserializer(var2, var4, var3, var8, var9, var7);
        if (var10 != null) {
            return var10;
        }

        Class var11 = var2.getRawClass();
        if (EnumMap.class.isAssignableFrom(var11)) {
            Class var16 = var5.getRawClass();
            if (var16 != null && var16.isEnum()) {
                return new EnumMapDeserializer(var2, null, var7);
            } else {
                throw new IllegalArgumentException("Can not construct EnumMap; generic (key) type not available");
            }
        } else {
            if (var2.isInterface() || var2.isAbstract()) {
                Class var12 = _mapFallbacks.get(var11.getName());
                if (var12 == null) {
                    throw new IllegalArgumentException("Can not find a deserializer for non-concrete Map type " + var2);
                }

                var11 = var12;
                var2 = (MapType)var4.constructSpecializedType(var2, var11);
                var3 = var4.introspectForCreation(var2);
            }

            ValueInstantiator var15 = this.findValueInstantiator(var1, var3);
            MapDeserializer var13 = new MapDeserializer(var2, var15, var8, var7, var9);
            var13.setIgnorableProperties(var4.getAnnotationIntrospector().findPropertiesToIgnore(var3.getClassInfo()));
            return var13;
        }
    }

    @Override
    public JsonDeserializer<?> createMapLikeDeserializer(DeserializationContext var1, MapLikeType var2, BeanDescription var3) {
        JavaType var4 = var2.getKeyType();
        JavaType var5 = var2.getContentType();
        JsonDeserializer var6 = var5.getValueHandler();
        KeyDeserializer var7 = var4.getValueHandler();
        TypeDeserializer var8 = var5.getTypeHandler();
        if (var8 == null) {
            var8 = this.findTypeDeserializer(var1.getConfig(), var5);
        }

        return this._findCustomMapLikeDeserializer(var2, var1.getConfig(), var3, var7, var8, var6);
    }

    protected JsonDeserializer<?> _findCustomMapDeserializer(
        MapType var1, DeserializationConfig var2, BeanDescription var3, KeyDeserializer var4, TypeDeserializer var5, JsonDeserializer<?> var6
    ) {
        for (Deserializers var8 : this._factoryConfig.deserializers()) {
            JsonDeserializer var9 = var8.findMapDeserializer(var1, var2, var3, var4, var5, var6);
            if (var9 != null) {
                return var9;
            }
        }

        return null;
    }

    protected JsonDeserializer<?> _findCustomMapLikeDeserializer(
        MapLikeType var1, DeserializationConfig var2, BeanDescription var3, KeyDeserializer var4, TypeDeserializer var5, JsonDeserializer<?> var6
    ) {
        for (Deserializers var8 : this._factoryConfig.deserializers()) {
            JsonDeserializer var9 = var8.findMapLikeDeserializer(var1, var2, var3, var4, var5, var6);
            if (var9 != null) {
                return var9;
            }
        }

        return null;
    }

    @Override
    public JsonDeserializer<?> createEnumDeserializer(DeserializationContext var1, JavaType var2, BeanDescription var3) {
        Class var4 = var2.getRawClass();
        JsonDeserializer var5 = this._findCustomEnumDeserializer(var4, var1.getConfig(), var3);
        if (var5 != null) {
            return var5;
        }

        for (AnnotatedMethod var7 : var3.getFactoryMethods()) {
            if (var1.getAnnotationIntrospector().hasCreatorAnnotation(var7)) {
                int var8 = var7.getParameterCount();
                if (var8 == 1) {
                    Class var9 = var7.getRawReturnType();
                    if (var9.isAssignableFrom(var4)) {
                        return EnumDeserializer.deserializerForCreator(var1.getConfig(), var4, var7);
                    }
                }

                throw new IllegalArgumentException("Unsuitable method (" + var7 + ") decorated with @JsonCreator (for Enum type " + var4.getName() + ")");
            }
        }

        return new EnumDeserializer(this.constructEnumResolver(var4, var1.getConfig(), var3.findJsonValueMethod()));
    }

    protected JsonDeserializer<?> _findCustomEnumDeserializer(Class<?> var1, DeserializationConfig var2, BeanDescription var3) {
        for (Deserializers var5 : this._factoryConfig.deserializers()) {
            JsonDeserializer var6 = var5.findEnumDeserializer(var1, var2, var3);
            if (var6 != null) {
                return var6;
            }
        }

        return null;
    }

    @Override
    public JsonDeserializer<?> createTreeDeserializer(DeserializationConfig var1, JavaType var2, BeanDescription var3) {
        Class var4 = var2.getRawClass();
        JsonDeserializer var5 = this._findCustomTreeNodeDeserializer(var4, var1, var3);
        return var5 != null ? var5 : JsonNodeDeserializer.getDeserializer(var4);
    }

    protected JsonDeserializer<?> _findCustomTreeNodeDeserializer(Class<? extends JsonNode> var1, DeserializationConfig var2, BeanDescription var3) {
        for (Deserializers var5 : this._factoryConfig.deserializers()) {
            JsonDeserializer var6 = var5.findTreeNodeDeserializer(var1, var2, var3);
            if (var6 != null) {
                return var6;
            }
        }

        return null;
    }

    @Override
    public TypeDeserializer findTypeDeserializer(DeserializationConfig var1, JavaType var2) {
        Class var3 = var2.getRawClass();
        BeanDescription var4 = var1.introspectClassAnnotations(var3);
        AnnotatedClass var5 = var4.getClassInfo();
        AnnotationIntrospector var6 = var1.getAnnotationIntrospector();
        TypeResolverBuilder var7 = var6.findTypeResolver(var1, var5, var2);
        Collection var8 = null;
        if (var7 == null) {
            var7 = var1.getDefaultTyper(var2);
            if (var7 == null) {
                return null;
            }
        } else {
            var8 = var1.getSubtypeResolver().collectAndResolveSubtypes(var5, var1, var6);
        }

        if (var7.getDefaultImpl() == null && var2.isAbstract()) {
            JavaType var9 = this.mapAbstractType(var1, var2);
            if (var9 != null && var9.getRawClass() != var2.getRawClass()) {
                var7 = var7.defaultImpl(var9.getRawClass());
            }
        }

        return var7.buildTypeDeserializer(var1, var2, var8);
    }

    @Override
    public KeyDeserializer createKeyDeserializer(DeserializationContext var1, JavaType var2) {
        DeserializationConfig var3 = var1.getConfig();
        if (this._factoryConfig.hasKeyDeserializers()) {
            BeanDescription var4 = var3.introspectClassAnnotations(var2.getRawClass());

            for (KeyDeserializers var6 : this._factoryConfig.keyDeserializers()) {
                KeyDeserializer var7 = var6.findKeyDeserializer(var2, var3, var4);
                if (var7 != null) {
                    return var7;
                }
            }
        }

        Class var8 = var2.getRawClass();
        if (var8 != String.class && var8 != Object.class) {
            KeyDeserializer var9 = _keyDeserializers.get(var2);
            if (var9 != null) {
                return var9;
            } else {
                return var2.isEnumType() ? this._createEnumKeyDeserializer(var1, var2) : StdKeyDeserializers.findStringBasedKeyDeserializer(var3, var2);
            }
        } else {
            return StdKeyDeserializers.constructStringKeyDeserializer(var3, var2);
        }
    }

    private KeyDeserializer _createEnumKeyDeserializer(DeserializationContext var1, JavaType var2) {
        DeserializationConfig var3 = var1.getConfig();
        BeanDescription var4 = var3.introspect(var2);
        JsonDeserializer var5 = this.findDeserializerFromAnnotation(var1, var4.getClassInfo());
        if (var5 != null) {
            return StdKeyDeserializers.constructDelegatingKeyDeserializer(var3, var2, var5);
        }

        Class var6 = var2.getRawClass();
        JsonDeserializer var7 = this._findCustomEnumDeserializer(var6, var3, var4);
        if (var7 != null) {
            return StdKeyDeserializers.constructDelegatingKeyDeserializer(var3, var2, var5);
        }

        EnumResolver var8 = this.constructEnumResolver(var6, var3, var4.findJsonValueMethod());

        for (AnnotatedMethod var10 : var4.getFactoryMethods()) {
            if (var3.getAnnotationIntrospector().hasCreatorAnnotation(var10)) {
                int var11 = var10.getParameterCount();
                if (var11 == 1) {
                    Class var12 = var10.getRawReturnType();
                    if (var12.isAssignableFrom(var6)) {
                        if (var10.getGenericParameterType(0) != String.class) {
                            throw new IllegalArgumentException("Parameter #0 type for factory method (" + var10 + ") not suitable, must be java.lang.String");
                        }

                        if (var3.canOverrideAccessModifiers()) {
                            ClassUtil.checkAndFixAccess(var10.getMember());
                        }

                        return StdKeyDeserializers.constructEnumKeyDeserializer(var8, var10);
                    }
                }

                throw new IllegalArgumentException("Unsuitable method (" + var10 + ") decorated with @JsonCreator (for Enum type " + var6.getName() + ")");
            }
        }

        return StdKeyDeserializers.constructEnumKeyDeserializer(var8);
    }

    public TypeDeserializer findPropertyTypeDeserializer(DeserializationConfig var1, JavaType var2, AnnotatedMember var3) {
        AnnotationIntrospector var4 = var1.getAnnotationIntrospector();
        TypeResolverBuilder var5 = var4.findPropertyTypeResolver(var1, var3, var2);
        if (var5 == null) {
            return this.findTypeDeserializer(var1, var2);
        }

        Collection var6 = var1.getSubtypeResolver().collectAndResolveSubtypes(var3, var1, var4);
        return var5.buildTypeDeserializer(var1, var2, var6);
    }

    public TypeDeserializer findPropertyContentTypeDeserializer(DeserializationConfig var1, JavaType var2, AnnotatedMember var3) {
        AnnotationIntrospector var4 = var1.getAnnotationIntrospector();
        TypeResolverBuilder var5 = var4.findPropertyContentTypeResolver(var1, var3, var2);
        JavaType var6 = var2.getContentType();
        if (var5 == null) {
            return this.findTypeDeserializer(var1, var6);
        }

        Collection var7 = var1.getSubtypeResolver().collectAndResolveSubtypes(var3, var1, var4);
        return var5.buildTypeDeserializer(var1, var6, var7);
    }

    protected JsonDeserializer<Object> findDeserializerFromAnnotation(DeserializationContext var1, Annotated var2) {
        Object var3 = var1.getAnnotationIntrospector().findDeserializer(var2);
        return var3 == null ? null : var1.deserializerInstance(var2, var3);
    }

    protected <T extends JavaType> T modifyTypeByAnnotation(DeserializationContext var1, Annotated var2, T var3) {
        AnnotationIntrospector var4 = var1.getAnnotationIntrospector();
        Class var5 = var4.findDeserializationType(var2, var3);
        if (var5 != null) {
            try {
                var3 = var3.narrowBy(var5);
            } catch (IllegalArgumentException var14) {
                throw new JsonMappingException(
                    "Failed to narrow type "
                        + var3
                        + " with concrete-type annotation (value "
                        + var5.getName()
                        + "), method '"
                        + var2.getName()
                        + "': "
                        + var14.getMessage(),
                    null,
                    var14
                );
            }
        }

        if (var3.isContainerType()) {
            Class var6 = var4.findDeserializationKeyType(var2, var3.getKeyType());
            if (var6 != null) {
                if (!(var3 instanceof MapLikeType)) {
                    throw new JsonMappingException("Illegal key-type annotation: type " + var3 + " is not a Map(-like) type");
                }

                try {
                    var3 = ((MapLikeType)var3).narrowKey(var6);
                } catch (IllegalArgumentException var13) {
                    throw new JsonMappingException(
                        "Failed to narrow key type " + var3 + " with key-type annotation (" + var6.getName() + "): " + var13.getMessage(), null, var13
                    );
                }
            }

            JavaType var7 = var3.getKeyType();
            if (var7 != null && var7.getValueHandler() == null) {
                Object var8 = var4.findKeyDeserializer(var2);
                KeyDeserializer var9 = var1.keyDeserializerInstance(var2, var8);
                if (var9 != null) {
                    var3 = ((MapLikeType)var3).withKeyValueHandler(var9);
                    var7 = var3.getKeyType();
                }
            }

            Class var16 = var4.findDeserializationContentType(var2, var3.getContentType());
            if (var16 != null) {
                try {
                    var3 = var3.narrowContentsBy(var16);
                } catch (IllegalArgumentException var12) {
                    throw new JsonMappingException(
                        "Failed to narrow content type " + var3 + " with content-type annotation (" + var16.getName() + "): " + var12.getMessage(), null, var12
                    );
                }
            }

            JavaType var17 = var3.getContentType();
            if (var17.getValueHandler() == null) {
                Object var10 = var4.findContentDeserializer(var2);
                JsonDeserializer var11 = var1.deserializerInstance(var2, var10);
                if (var11 != null) {
                    var3 = var3.withContentValueHandler(var11);
                }
            }
        }

        return (T)var3;
    }

    protected JavaType resolveType(DeserializationContext var1, BeanDescription var2, JavaType var3, AnnotatedMember var4) {
        if (var3.isContainerType()) {
            AnnotationIntrospector var5 = var1.getAnnotationIntrospector();
            JavaType var6 = var3.getKeyType();
            if (var6 != null) {
                Object var7 = var5.findKeyDeserializer(var4);
                KeyDeserializer var8 = var1.keyDeserializerInstance(var4, var7);
                if (var8 != null) {
                    var3 = ((MapLikeType)var3).withKeyValueHandler(var8);
                    var6 = var3.getKeyType();
                }
            }

            Object var12 = var5.findContentDeserializer(var4);
            JsonDeserializer var13 = var1.deserializerInstance(var4, var12);
            if (var13 != null) {
                var3 = var3.withContentValueHandler(var13);
            }

            if (var4 instanceof AnnotatedMember) {
                TypeDeserializer var9 = this.findPropertyContentTypeDeserializer(var1.getConfig(), var3, var4);
                if (var9 != null) {
                    var3 = var3.withContentTypeHandler(var9);
                }
            }
        }

        TypeDeserializer var10;
        if (var4 instanceof AnnotatedMember) {
            var10 = this.findPropertyTypeDeserializer(var1.getConfig(), var3, var4);
        } else {
            var10 = this.findTypeDeserializer(var1.getConfig(), var3);
        }

        if (var10 != null) {
            var3 = var3.withTypeHandler(var10);
        }

        return var3;
    }

    protected EnumResolver<?> constructEnumResolver(Class<?> var1, DeserializationConfig var2, AnnotatedMethod var3) {
        if (var3 != null) {
            Method var4 = var3.getAnnotated();
            if (var2.canOverrideAccessModifiers()) {
                ClassUtil.checkAndFixAccess(var4);
            }

            return EnumResolver.constructUnsafeUsingMethod(var1, var4);
        } else {
            return var2.isEnabled(DeserializationFeature.READ_ENUMS_USING_TO_STRING)
                ? EnumResolver.constructUnsafeUsingToString(var1)
                : EnumResolver.constructUnsafe(var1, var2.getAnnotationIntrospector());
        }
    }

    protected AnnotatedMethod _findJsonValueFor(DeserializationConfig var1, JavaType var2) {
        if (var2 == null) {
            return null;
        }

        BeanDescription var3 = var1.introspect(var2);
        return var3.findJsonValueMethod();
    }

    static {
        _add(_simpleDeserializers, Object.class, new UntypedObjectDeserializer());
        StringDeserializer var0 = new StringDeserializer();
        _add(_simpleDeserializers, String.class, var0);
        _add(_simpleDeserializers, CharSequence.class, var0);
        _add(_simpleDeserializers, NumberDeserializers.all());
        _add(_simpleDeserializers, DateDeserializers.all());
        _add(_simpleDeserializers, JdkDeserializers.all());
        _add(_simpleDeserializers, JacksonDeserializers.all());
        _mapFallbacks.put(Map.class.getName(), LinkedHashMap.class);
        _mapFallbacks.put(ConcurrentMap.class.getName(), ConcurrentHashMap.class);
        _mapFallbacks.put(SortedMap.class.getName(), TreeMap.class);
        _mapFallbacks.put("java.util.NavigableMap", TreeMap.class);

        try {
            Class var4 = Class.forName("java.util.ConcurrentNavigableMap");
            Class var1 = Class.forName("java.util.ConcurrentSkipListMap");
            Class var2 = var1;
            _mapFallbacks.put(var4.getName(), var2);
        } catch (ClassNotFoundException var3) {
        }

        _collectionFallbacks = new HashMap<>();
        _collectionFallbacks.put(Collection.class.getName(), ArrayList.class);
        _collectionFallbacks.put(List.class.getName(), ArrayList.class);
        _collectionFallbacks.put(Set.class.getName(), HashSet.class);
        _collectionFallbacks.put(SortedSet.class.getName(), TreeSet.class);
        _collectionFallbacks.put(Queue.class.getName(), LinkedList.class);
        _collectionFallbacks.put("java.util.Deque", LinkedList.class);
        _collectionFallbacks.put("java.util.NavigableSet", TreeSet.class);
    }
}

