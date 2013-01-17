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
public abstract class MapperConfigBase extends MapperConfig {
    private static final int DEFAULT_MAPPER_FEATURES = collectFeatureDefaults(MapperFeature.class);
    protected final Map _mixInAnnotations;
    protected final SubtypeResolver _subtypeResolver;
    protected final String _rootName;
    protected final Class _view;

    public MapperConfigBase(BaseSettings var1, SubtypeResolver var2, Map var3) {
        super(var1, DEFAULT_MAPPER_FEATURES);
        this._mixInAnnotations = var3;
        this._subtypeResolver = var2;
        this._rootName = null;
        this._view = null;
    }

    public MapperConfigBase(MapperConfigBase var1) {
        super(var1);
        this._mixInAnnotations = var1._mixInAnnotations;
        this._subtypeResolver = var1._subtypeResolver;
        this._rootName = var1._rootName;
        this._view = var1._view;
    }

    public MapperConfigBase(MapperConfigBase var1, BaseSettings var2) {
        super(var2, var1._mapperFeatures);
        this._mixInAnnotations = var1._mixInAnnotations;
        this._subtypeResolver = var1._subtypeResolver;
        this._rootName = var1._rootName;
        this._view = var1._view;
    }

    public MapperConfigBase(MapperConfigBase var1, int var2) {
        super(var1._base, var2);
        this._mixInAnnotations = var1._mixInAnnotations;
        this._subtypeResolver = var1._subtypeResolver;
        this._rootName = var1._rootName;
        this._view = var1._view;
    }

    public MapperConfigBase(MapperConfigBase var1, SubtypeResolver var2) {
        super(var1);
        this._mixInAnnotations = var1._mixInAnnotations;
        this._subtypeResolver = var2;
        this._rootName = var1._rootName;
        this._view = var1._view;
    }

    public MapperConfigBase(MapperConfigBase var1, String var2) {
        super(var1);
        this._mixInAnnotations = var1._mixInAnnotations;
        this._subtypeResolver = var1._subtypeResolver;
        this._rootName = var2;
        this._view = var1._view;
    }

    public MapperConfigBase(MapperConfigBase var1, Class var2) {
        super(var1);
        this._mixInAnnotations = var1._mixInAnnotations;
        this._subtypeResolver = var1._subtypeResolver;
        this._rootName = var1._rootName;
        this._view = var2;
    }

    public abstract MapperConfigBase with(AnnotationIntrospector annotationIntrospector);

    public abstract MapperConfigBase withAppendedAnnotationIntrospector(AnnotationIntrospector annotationIntrospector);

    public abstract MapperConfigBase withInsertedAnnotationIntrospector(AnnotationIntrospector annotationIntrospector);

    public abstract MapperConfigBase with(ClassIntrospector classIntrospector);

    public abstract MapperConfigBase with(DateFormat dateFormat);

    public abstract MapperConfigBase with(HandlerInstantiator handlerInstantiator);

    public abstract MapperConfigBase with(PropertyNamingStrategy propertyNamingStrategy);

    public abstract MapperConfigBase withRootName(String string);

    public abstract MapperConfigBase with(SubtypeResolver subtypeResolver);

    public abstract MapperConfigBase with(TypeFactory typeFactory);

    public abstract MapperConfigBase with(TypeResolverBuilder typeResolverBuilder);

    public abstract MapperConfigBase withView(Class class_);

    public abstract MapperConfigBase with(VisibilityChecker visibilityChecker);

    public abstract MapperConfigBase withVisibility(PropertyAccessor propertyAccessor, JsonAutoDetect$Visibility visibility);

    public abstract MapperConfigBase with(Locale locale);

    public abstract MapperConfigBase with(TimeZone timeZone);

    @Override
    public final SubtypeResolver getSubtypeResolver() {
        return this._subtypeResolver;
    }

    public final String getRootName() {
        return this._rootName;
    }

    @Override
    public final Class getActiveView() {
        return this._view;
    }

    @Override
    public final Class findMixInClassFor(Class var1) {
        return this._mixInAnnotations == null ? null : (Class)this._mixInAnnotations.get(new ClassKey(var1));
    }

    public final int mixInCount() {
        return this._mixInAnnotations == null ? 0 : this._mixInAnnotations.size();
    }
}

