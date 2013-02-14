package com.fasterxml.jackson.databind.introspect;

import com.fasterxml.jackson.annotation.JsonInclude$Include;
import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.AnnotationIntrospector$ReferenceProperty;
import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder$Value;
import com.fasterxml.jackson.databind.cfg.MapperConfig;
import com.fasterxml.jackson.databind.type.TypeBindings;
import com.fasterxml.jackson.databind.util.Annotations;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BasicBeanDescription extends BeanDescription {
    protected final MapperConfig<?> _config;
    protected final AnnotationIntrospector _annotationIntrospector;
    protected final AnnotatedClass _classInfo;
    protected TypeBindings _bindings;
    protected final List<BeanPropertyDefinition> _properties;
    protected ObjectIdInfo _objectIdInfo;
    protected AnnotatedMethod _anySetterMethod;
    protected Map<Object, AnnotatedMember> _injectables;
    protected Set<String> _ignoredPropertyNames;
    protected AnnotatedMethod _jsonValueMethod;
    protected AnnotatedMember _anyGetter;

    protected BasicBeanDescription(MapperConfig<?> var1, JavaType var2, AnnotatedClass var3, List<BeanPropertyDefinition> var4) {
        super(var2);
        this._config = var1;
        this._annotationIntrospector = var1 == null ? null : var1.getAnnotationIntrospector();
        this._classInfo = var3;
        this._properties = var4;
    }

    protected BasicBeanDescription(POJOPropertiesCollector var1) {
        this(var1.getConfig(), var1.getType(), var1.getClassDef(), var1.getProperties());
        this._objectIdInfo = var1.getObjectIdInfo();
    }

    public static BasicBeanDescription forDeserialization(POJOPropertiesCollector var0) {
        BasicBeanDescription var1 = new BasicBeanDescription(var0);
        var1._anySetterMethod = var0.getAnySetterMethod();
        var1._ignoredPropertyNames = var0.getIgnoredPropertyNames();
        var1._injectables = var0.getInjectables();
        var1._jsonValueMethod = var0.getJsonValueMethod();
        return var1;
    }

    public static BasicBeanDescription forSerialization(POJOPropertiesCollector var0) {
        BasicBeanDescription var1 = new BasicBeanDescription(var0);
        var1._jsonValueMethod = var0.getJsonValueMethod();
        var1._anyGetter = var0.getAnyGetter();
        return var1;
    }

    public static BasicBeanDescription forOtherUse(MapperConfig<?> var0, JavaType var1, AnnotatedClass var2) {
        return new BasicBeanDescription(var0, var1, var2, Collections.emptyList());
    }

    @Override
    public AnnotatedClass getClassInfo() {
        return this._classInfo;
    }

    @Override
    public ObjectIdInfo getObjectIdInfo() {
        return this._objectIdInfo;
    }

    @Override
    public List<BeanPropertyDefinition> findProperties() {
        return this._properties;
    }

    @Override
    public AnnotatedMethod findJsonValueMethod() {
        return this._jsonValueMethod;
    }

    @Override
    public Set<String> getIgnoredPropertyNames() {
        return this._ignoredPropertyNames == null ? Collections.emptySet() : this._ignoredPropertyNames;
    }

    @Override
    public boolean hasKnownClassAnnotations() {
        return this._classInfo.hasAnnotations();
    }

    @Override
    public Annotations getClassAnnotations() {
        return this._classInfo.getAnnotations();
    }

    @Override
    public TypeBindings bindingsForBeanType() {
        if (this._bindings == null) {
            this._bindings = new TypeBindings(this._config.getTypeFactory(), this._type);
        }

        return this._bindings;
    }

    @Override
    public JavaType resolveType(Type var1) {
        return var1 == null ? null : this.bindingsForBeanType().resolveType(var1);
    }

    @Override
    public AnnotatedConstructor findDefaultConstructor() {
        return this._classInfo.getDefaultConstructor();
    }

    @Override
    public AnnotatedMethod findAnySetter() {
        if (this._anySetterMethod != null) {
            Class var1 = this._anySetterMethod.getRawParameterType(0);
            if (var1 != String.class && var1 != Object.class) {
                throw new IllegalArgumentException(
                    "Invalid 'any-setter' annotation on method "
                        + this._anySetterMethod.getName()
                        + "(): first argument not of type String or Object, but "
                        + var1.getName()
                );
            }
        }

        return this._anySetterMethod;
    }

    @Override
    public Map<Object, AnnotatedMember> findInjectables() {
        return this._injectables;
    }

    @Override
    public List<AnnotatedConstructor> getConstructors() {
        return this._classInfo.getConstructors();
    }

    @Override
    public Object instantiateBean(boolean var1) {
        AnnotatedConstructor var2 = this._classInfo.getDefaultConstructor();
        if (var2 == null) {
            return null;
        }

        if (var1) {
            var2.fixAccess();
        }

        try {
            return var2.getAnnotated().newInstance();
        } catch (Exception var5) {
            Throwable var4 = var5;

            while (var4.getCause() != null) {
                var4 = var4.getCause();
            }

            if (var4 instanceof Error) {
                throw (Error)var4;
            } else if (var4 instanceof RuntimeException) {
                throw (RuntimeException)var4;
            } else {
                throw new IllegalArgumentException(
                    "Failed to instantiate bean of type "
                        + this._classInfo.getAnnotated().getName()
                        + ": ("
                        + var4.getClass().getName()
                        + ") "
                        + var4.getMessage(),
                    var4
                );
            }
        }
    }

    @Override
    public AnnotatedMethod findMethod(String var1, Class<?>[] var2) {
        return this._classInfo.findMethod(var1, var2);
    }

    @Override
    public List<AnnotatedMethod> getFactoryMethods() {
        List var1 = this._classInfo.getStaticMethods();
        if (var1.isEmpty()) {
            return var1;
        }

        ArrayList var2 = new ArrayList();

        for (AnnotatedMethod var4 : var1) {
            if (this.isFactoryMethod(var4)) {
                var2.add(var4);
            }
        }

        return var2;
    }

    @Override
    public Constructor<?> findSingleArgConstructor(Class<?>... var1) {
        for (AnnotatedConstructor var3 : this._classInfo.getConstructors()) {
            if (var3.getParameterCount() == 1) {
                Class var4 = var3.getRawParameterType(0);

                for (Class var8 : var1) {
                    if (var8 == var4) {
                        return var3.getAnnotated();
                    }
                }
            }
        }

        return null;
    }

    @Override
    public Method findFactoryMethod(Class<?>... var1) {
        for (AnnotatedMethod var3 : this._classInfo.getStaticMethods()) {
            if (this.isFactoryMethod(var3)) {
                Class var4 = var3.getRawParameterType(0);

                for (Class var8 : var1) {
                    if (var4.isAssignableFrom(var8)) {
                        return var3.getAnnotated();
                    }
                }
            }
        }

        return null;
    }

    protected boolean isFactoryMethod(AnnotatedMethod var1) {
        Class var2 = var1.getRawReturnType();
        if (!this.getBeanClass().isAssignableFrom(var2)) {
            return false;
        } else {
            return this._annotationIntrospector.hasCreatorAnnotation(var1) ? true : "valueOf".equals(var1.getName());
        }
    }

    public List<String> findCreatorPropertyNames() {
        ArrayList var1 = null;

        for (int var2 = 0; var2 < 2; var2++) {
            for (AnnotatedWithParams var5 : var2 == 0 ? this.getConstructors() : this.getFactoryMethods()) {
                int var6 = var5.getParameterCount();
                if (var6 >= 1) {
                    String var7 = this._annotationIntrospector.findDeserializationName(var5.getParameter(0));
                    if (var7 != null) {
                        if (var1 == null) {
                            var1 = new ArrayList();
                        }

                        var1.add(var7);

                        for (int var8 = 1; var8 < var6; var8++) {
                            var1.add(this._annotationIntrospector.findDeserializationName(var5.getParameter(var8)));
                        }
                    }
                }
            }
        }

        return var1 == null ? Collections.emptyList() : var1;
    }

    @Override
    public JsonInclude$Include findSerializationInclusion(JsonInclude$Include var1) {
        return this._annotationIntrospector == null ? var1 : this._annotationIntrospector.findSerializationInclusion(this._classInfo, var1);
    }

    @Override
    public AnnotatedMember findAnyGetter() {
        if (this._anyGetter != null) {
            Class var1 = this._anyGetter.getRawType();
            if (!Map.class.isAssignableFrom(var1)) {
                throw new IllegalArgumentException(
                    "Invalid 'any-getter' annotation on method " + this._anyGetter.getName() + "(): return type is not instance of java.util.Map"
                );
            }
        }

        return this._anyGetter;
    }

    @Override
    public Map<String, AnnotatedMember> findBackReferenceProperties() {
        HashMap var1 = null;

        for (BeanPropertyDefinition var3 : this._properties) {
            AnnotatedMember var4 = var3.getMutator();
            if (var4 != null) {
                AnnotationIntrospector$ReferenceProperty var5 = this._annotationIntrospector.findReferenceType(var4);
                if (var5 != null && var5.isBackReference()) {
                    if (var1 == null) {
                        var1 = new HashMap();
                    }

                    String var6 = var5.getName();
                    if (var1.put(var6, var4) != null) {
                        throw new IllegalArgumentException("Multiple back-reference properties with name '" + var6 + "'");
                    }
                }
            }
        }

        return var1;
    }

    @Override
    public Class<?> findPOJOBuilder() {
        return this._annotationIntrospector == null ? null : this._annotationIntrospector.findPOJOBuilder(this._classInfo);
    }

    @Override
    public JsonPOJOBuilder$Value findPOJOBuilderConfig() {
        return this._annotationIntrospector == null ? null : this._annotationIntrospector.findPOJOBuilderConfig(this._classInfo);
    }

    public LinkedHashMap<String, AnnotatedField> _findPropertyFields(Collection<String> var1, boolean var2) {
        LinkedHashMap var3 = new LinkedHashMap();

        for (BeanPropertyDefinition var5 : this._properties) {
            AnnotatedField var6 = var5.getField();
            if (var6 != null) {
                String var7 = var5.getName();
                if (var1 == null || !var1.contains(var7)) {
                    var3.put(var7, var6);
                }
            }
        }

        return var3;
    }
}

