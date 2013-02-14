package com.fasterxml.jackson.databind.cfg;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.introspect.Annotated;
import com.fasterxml.jackson.databind.introspect.ClassIntrospector;
import com.fasterxml.jackson.databind.introspect.ClassIntrospector$MixInResolver;
import com.fasterxml.jackson.databind.introspect.VisibilityChecker;
import com.fasterxml.jackson.databind.jsontype.SubtypeResolver;
import com.fasterxml.jackson.databind.jsontype.TypeIdResolver;
import com.fasterxml.jackson.databind.jsontype.TypeResolverBuilder;
import com.fasterxml.jackson.databind.type.TypeBindings;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.fasterxml.jackson.databind.util.ClassUtil;
import java.text.DateFormat;
import java.util.Locale;
import java.util.TimeZone;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class MapperConfig<T extends MapperConfig<T>> implements ClassIntrospector$MixInResolver {
    protected final int _mapperFeatures;
    protected final BaseSettings _base;

    protected MapperConfig(BaseSettings var1, int var2) {
        this._base = var1;
        this._mapperFeatures = var2;
    }

    protected MapperConfig(MapperConfig<T> var1) {
        this._base = var1._base;
        this._mapperFeatures = var1._mapperFeatures;
    }

    public static <F extends Enum<F> & ConfigFeature> int collectFeatureDefaults(Class<F> var0) {
        int var1 = 0;

        for (Enum var5 : (Enum[])var0.getEnumConstants()) {
            if (((ConfigFeature)var5).enabledByDefault()) {
                var1 |= ((ConfigFeature)var5).getMask();
            }
        }

        return var1;
    }

    public abstract T with(MapperFeature... mapperFeatures);

    public abstract T without(MapperFeature... mapperFeatures);

    public final boolean isEnabled(MapperFeature var1) {
        return (this._mapperFeatures & var1.getMask()) != 0;
    }

    public final boolean isAnnotationProcessingEnabled() {
        return this.isEnabled(MapperFeature.USE_ANNOTATIONS);
    }

    public final boolean canOverrideAccessModifiers() {
        return this.isEnabled(MapperFeature.CAN_OVERRIDE_ACCESS_MODIFIERS);
    }

    public final boolean shouldSortPropertiesAlphabetically() {
        return this.isEnabled(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY);
    }

    public abstract boolean useRootWrapping();

    public ClassIntrospector getClassIntrospector() {
        return this._base.getClassIntrospector();
    }

    public AnnotationIntrospector getAnnotationIntrospector() {
        return this._base.getAnnotationIntrospector();
    }

    public VisibilityChecker<?> getDefaultVisibilityChecker() {
        return this._base.getVisibilityChecker();
    }

    public final PropertyNamingStrategy getPropertyNamingStrategy() {
        return this._base.getPropertyNamingStrategy();
    }

    public final HandlerInstantiator getHandlerInstantiator() {
        return this._base.getHandlerInstantiator();
    }

    public final TypeResolverBuilder<?> getDefaultTyper(JavaType var1) {
        return this._base.getTypeResolverBuilder();
    }

    public abstract SubtypeResolver getSubtypeResolver();

    public final TypeFactory getTypeFactory() {
        return this._base.getTypeFactory();
    }

    public final JavaType constructType(Class<?> var1) {
        return this.getTypeFactory().constructType(var1, (TypeBindings)null);
    }

    public final JavaType constructType(TypeReference<?> var1) {
        return this.getTypeFactory().constructType(var1.getType(), (TypeBindings)null);
    }

    public JavaType constructSpecializedType(JavaType var1, Class<?> var2) {
        return this.getTypeFactory().constructSpecializedType(var1, var2);
    }

    public BeanDescription introspectClassAnnotations(Class<?> var1) {
        return this.introspectClassAnnotations(this.constructType(var1));
    }

    public abstract BeanDescription introspectClassAnnotations(JavaType javaType);

    public BeanDescription introspectDirectClassAnnotations(Class<?> var1) {
        return this.introspectDirectClassAnnotations(this.constructType(var1));
    }

    public abstract BeanDescription introspectDirectClassAnnotations(JavaType javaType);

    public final DateFormat getDateFormat() {
        return this._base.getDateFormat();
    }

    public final Locale getLocale() {
        return this._base.getLocale();
    }

    public final TimeZone getTimeZone() {
        return this._base.getTimeZone();
    }

    public abstract Class<?> getActiveView();

    public TypeResolverBuilder<?> typeResolverBuilderInstance(Annotated var1, Class<? extends TypeResolverBuilder<?>> var2) {
        HandlerInstantiator var3 = this.getHandlerInstantiator();
        if (var3 != null) {
            TypeResolverBuilder var4 = var3.typeResolverBuilderInstance(this, var1, var2);
            if (var4 != null) {
                return var4;
            }
        }

        return ClassUtil.createInstance(var2, this.canOverrideAccessModifiers());
    }

    public TypeIdResolver typeIdResolverInstance(Annotated var1, Class<? extends TypeIdResolver> var2) {
        HandlerInstantiator var3 = this.getHandlerInstantiator();
        if (var3 != null) {
            TypeIdResolver var4 = var3.typeIdResolverInstance(this, var1, var2);
            if (var4 != null) {
                return var4;
            }
        }

        return ClassUtil.createInstance(var2, this.canOverrideAccessModifiers());
    }
}

