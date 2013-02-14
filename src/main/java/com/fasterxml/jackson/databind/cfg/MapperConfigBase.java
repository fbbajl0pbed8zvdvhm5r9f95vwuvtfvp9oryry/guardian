package com.fasterxml.jackson.databind.cfg;

import com.fasterxml.jackson.annotation.JsonAutoDetect$Visibility;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.introspect.ClassIntrospector;
import com.fasterxml.jackson.databind.introspect.VisibilityChecker;
import com.fasterxml.jackson.databind.jsontype.SubtypeResolver;
import com.fasterxml.jackson.databind.jsontype.TypeResolverBuilder;
import com.fasterxml.jackson.databind.type.ClassKey;
import com.fasterxml.jackson.databind.type.TypeFactory;
import java.text.DateFormat;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class MapperConfigBase<CFG extends ConfigFeature, T extends MapperConfigBase<CFG, T>> extends MapperConfig<T> {
    private static final int DEFAULT_MAPPER_FEATURES = collectFeatureDefaults(MapperFeature.class);
    protected final Map<ClassKey, Class<?>> _mixInAnnotations;
    protected final SubtypeResolver _subtypeResolver;
    protected final String _rootName;
    protected final Class<?> _view;

    public MapperConfigBase(BaseSettings var1, SubtypeResolver var2, Map<ClassKey, Class<?>> var3) {
        super(var1, DEFAULT_MAPPER_FEATURES);
        this._mixInAnnotations = var3;
        this._subtypeResolver = var2;
        this._rootName = null;
        this._view = null;
    }

    public MapperConfigBase(MapperConfigBase<CFG, T> var1) {
        super(var1);
        this._mixInAnnotations = var1._mixInAnnotations;
        this._subtypeResolver = var1._subtypeResolver;
        this._rootName = var1._rootName;
        this._view = var1._view;
    }

    public MapperConfigBase(MapperConfigBase<CFG, T> var1, BaseSettings var2) {
        super(var2, var1._mapperFeatures);
        this._mixInAnnotations = var1._mixInAnnotations;
        this._subtypeResolver = var1._subtypeResolver;
        this._rootName = var1._rootName;
        this._view = var1._view;
    }

    public MapperConfigBase(MapperConfigBase<CFG, T> var1, int var2) {
        super(var1._base, var2);
        this._mixInAnnotations = var1._mixInAnnotations;
        this._subtypeResolver = var1._subtypeResolver;
        this._rootName = var1._rootName;
        this._view = var1._view;
    }

    public MapperConfigBase(MapperConfigBase<CFG, T> var1, SubtypeResolver var2) {
        super(var1);
        this._mixInAnnotations = var1._mixInAnnotations;
        this._subtypeResolver = var2;
        this._rootName = var1._rootName;
        this._view = var1._view;
    }

    public MapperConfigBase(MapperConfigBase<CFG, T> var1, String var2) {
        super(var1);
        this._mixInAnnotations = var1._mixInAnnotations;
        this._subtypeResolver = var1._subtypeResolver;
        this._rootName = var2;
        this._view = var1._view;
    }

    public MapperConfigBase(MapperConfigBase<CFG, T> var1, Class<?> var2) {
        super(var1);
        this._mixInAnnotations = var1._mixInAnnotations;
        this._subtypeResolver = var1._subtypeResolver;
        this._rootName = var1._rootName;
        this._view = var2;
    }

    public abstract T with(AnnotationIntrospector annotationIntrospector);

    public abstract T withAppendedAnnotationIntrospector(AnnotationIntrospector annotationIntrospector);

    public abstract T withInsertedAnnotationIntrospector(AnnotationIntrospector annotationIntrospector);

    public abstract T with(ClassIntrospector classIntrospector);

    public abstract T with(DateFormat dateFormat);

    public abstract T with(HandlerInstantiator handlerInstantiator);

    public abstract T with(PropertyNamingStrategy propertyNamingStrategy);

    public abstract T withRootName(String string);

    public abstract T with(SubtypeResolver subtypeResolver);

    public abstract T with(TypeFactory typeFactory);

    public abstract T with(TypeResolverBuilder<?> typeResolverBuilder);

    public abstract T withView(Class<?> class_);

    public abstract T with(VisibilityChecker<?> visibilityChecker);

    public abstract T withVisibility(PropertyAccessor propertyAccessor, JsonAutoDetect$Visibility visibility);

    public abstract T with(Locale locale);

    public abstract T with(TimeZone timeZone);

    @Override
    public final SubtypeResolver getSubtypeResolver() {
        return this._subtypeResolver;
    }

    public final String getRootName() {
        return this._rootName;
    }

    @Override
    public final Class<?> getActiveView() {
        return this._view;
    }

    @Override
    public final Class<?> findMixInClassFor(Class<?> var1) {
        return this._mixInAnnotations == null ? null : this._mixInAnnotations.get(new ClassKey(var1));
    }

    public final int mixInCount() {
        return this._mixInAnnotations == null ? 0 : this._mixInAnnotations.size();
    }
}

