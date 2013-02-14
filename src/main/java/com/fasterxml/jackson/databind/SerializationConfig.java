package com.fasterxml.jackson.databind;

import com.fasterxml.jackson.annotation.JsonAutoDetect$Visibility;
import com.fasterxml.jackson.annotation.JsonInclude$Include;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.cfg.BaseSettings;
import com.fasterxml.jackson.databind.cfg.HandlerInstantiator;
import com.fasterxml.jackson.databind.cfg.MapperConfigBase;
import com.fasterxml.jackson.databind.introspect.ClassIntrospector;
import com.fasterxml.jackson.databind.introspect.VisibilityChecker;
import com.fasterxml.jackson.databind.jsontype.SubtypeResolver;
import com.fasterxml.jackson.databind.jsontype.TypeResolverBuilder;
import com.fasterxml.jackson.databind.ser.FilterProvider;
import com.fasterxml.jackson.databind.type.ClassKey;
import com.fasterxml.jackson.databind.type.TypeFactory;
import java.text.DateFormat;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class SerializationConfig extends MapperConfigBase<SerializationFeature, SerializationConfig> {
    protected final int _serFeatures;
    protected JsonInclude$Include _serializationInclusion = null;
    protected final FilterProvider _filterProvider;

    public SerializationConfig(BaseSettings var1, SubtypeResolver var2, Map<ClassKey, Class<?>> var3) {
        super(var1, var2, var3);
        this._serFeatures = collectFeatureDefaults(SerializationFeature.class);
        this._filterProvider = null;
    }

    private SerializationConfig(SerializationConfig var1, SubtypeResolver var2) {
        super(var1, var2);
        this._serFeatures = var1._serFeatures;
        this._serializationInclusion = var1._serializationInclusion;
        this._filterProvider = var1._filterProvider;
    }

    private SerializationConfig(SerializationConfig var1, int var2, int var3) {
        super(var1, var2);
        this._serFeatures = var3;
        this._serializationInclusion = var1._serializationInclusion;
        this._filterProvider = var1._filterProvider;
    }

    private SerializationConfig(SerializationConfig var1, BaseSettings var2) {
        super(var1, var2);
        this._serFeatures = var1._serFeatures;
        this._serializationInclusion = var1._serializationInclusion;
        this._filterProvider = var1._filterProvider;
    }

    private SerializationConfig(SerializationConfig var1, FilterProvider var2) {
        super(var1);
        this._serFeatures = var1._serFeatures;
        this._serializationInclusion = var1._serializationInclusion;
        this._filterProvider = var2;
    }

    private SerializationConfig(SerializationConfig var1, Class<?> var2) {
        super(var1, var2);
        this._serFeatures = var1._serFeatures;
        this._serializationInclusion = var1._serializationInclusion;
        this._filterProvider = var1._filterProvider;
    }

    private SerializationConfig(SerializationConfig var1, JsonInclude$Include var2) {
        super(var1);
        this._serFeatures = var1._serFeatures;
        this._serializationInclusion = var2;
        this._filterProvider = var1._filterProvider;
    }

    private SerializationConfig(SerializationConfig var1, String var2) {
        super(var1, var2);
        this._serFeatures = var1._serFeatures;
        this._serializationInclusion = var1._serializationInclusion;
        this._filterProvider = var1._filterProvider;
    }

    public SerializationConfig with(MapperFeature... var1) {
        int var2 = this._mapperFeatures;

        for (MapperFeature var6 : var1) {
            var2 |= var6.getMask();
        }

        return var2 == this._mapperFeatures ? this : new SerializationConfig(this, var2, this._serFeatures);
    }

    public SerializationConfig without(MapperFeature... var1) {
        int var2 = this._mapperFeatures;

        for (MapperFeature var6 : var1) {
            var2 &= ~var6.getMask();
        }

        return var2 == this._mapperFeatures ? this : new SerializationConfig(this, var2, this._serFeatures);
    }

    public SerializationConfig with(AnnotationIntrospector var1) {
        return this._withBase(this._base.withAnnotationIntrospector(var1));
    }

    public SerializationConfig withAppendedAnnotationIntrospector(AnnotationIntrospector var1) {
        return this._withBase(this._base.withAppendedAnnotationIntrospector(var1));
    }

    public SerializationConfig withInsertedAnnotationIntrospector(AnnotationIntrospector var1) {
        return this._withBase(this._base.withInsertedAnnotationIntrospector(var1));
    }

    public SerializationConfig with(ClassIntrospector var1) {
        return this._withBase(this._base.withClassIntrospector(var1));
    }

    public SerializationConfig with(DateFormat var1) {
        SerializationConfig var2 = new SerializationConfig(this, this._base.withDateFormat(var1));
        if (var1 == null) {
            var2 = var2.with(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        } else {
            var2 = var2.without(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        }

        return var2;
    }

    public SerializationConfig with(HandlerInstantiator var1) {
        return this._withBase(this._base.withHandlerInstantiator(var1));
    }

    public SerializationConfig with(PropertyNamingStrategy var1) {
        return this._withBase(this._base.withPropertyNamingStrategy(var1));
    }

    public SerializationConfig withRootName(String var1) {
        if (var1 == null) {
            if (this._rootName == null) {
                return this;
            }
        } else if (var1.equals(this._rootName)) {
            return this;
        }

        return new SerializationConfig(this, var1);
    }

    public SerializationConfig with(SubtypeResolver var1) {
        return var1 == this._subtypeResolver ? this : new SerializationConfig(this, var1);
    }

    public SerializationConfig with(TypeFactory var1) {
        return this._withBase(this._base.withTypeFactory(var1));
    }

    public SerializationConfig with(TypeResolverBuilder<?> var1) {
        return this._withBase(this._base.withTypeResolverBuilder(var1));
    }

    public SerializationConfig withView(Class<?> var1) {
        return this._view == var1 ? this : new SerializationConfig(this, var1);
    }

    public SerializationConfig with(VisibilityChecker<?> var1) {
        return this._withBase(this._base.withVisibilityChecker(var1));
    }

    public SerializationConfig withVisibility(PropertyAccessor var1, JsonAutoDetect$Visibility var2) {
        return this._withBase(this._base.withVisibility(var1, var2));
    }

    public SerializationConfig with(Locale var1) {
        return this._withBase(this._base.with(var1));
    }

    public SerializationConfig with(TimeZone var1) {
        return this._withBase(this._base.with(var1));
    }

    private final SerializationConfig _withBase(BaseSettings var1) {
        return this._base == var1 ? this : new SerializationConfig(this, var1);
    }

    public SerializationConfig with(SerializationFeature var1) {
        int var2 = this._serFeatures | var1.getMask();
        return var2 == this._serFeatures ? this : new SerializationConfig(this, this._mapperFeatures, var2);
    }

    public SerializationConfig with(SerializationFeature var1, SerializationFeature... var2) {
        int var3 = this._serFeatures | var1.getMask();

        for (SerializationFeature var7 : var2) {
            var3 |= var7.getMask();
        }

        return var3 == this._serFeatures ? this : new SerializationConfig(this, this._mapperFeatures, var3);
    }

    public SerializationConfig withFeatures(SerializationFeature... var1) {
        int var2 = this._serFeatures;

        for (SerializationFeature var6 : var1) {
            var2 |= var6.getMask();
        }

        return var2 == this._serFeatures ? this : new SerializationConfig(this, this._mapperFeatures, var2);
    }

    public SerializationConfig without(SerializationFeature var1) {
        int var2 = this._serFeatures & ~var1.getMask();
        return var2 == this._serFeatures ? this : new SerializationConfig(this, this._mapperFeatures, var2);
    }

    public SerializationConfig without(SerializationFeature var1, SerializationFeature... var2) {
        int var3 = this._serFeatures & ~var1.getMask();

        for (SerializationFeature var7 : var2) {
            var3 &= ~var7.getMask();
        }

        return var3 == this._serFeatures ? this : new SerializationConfig(this, this._mapperFeatures, var3);
    }

    public SerializationConfig withoutFeatures(SerializationFeature... var1) {
        int var2 = this._serFeatures;

        for (SerializationFeature var6 : var1) {
            var2 &= ~var6.getMask();
        }

        return var2 == this._serFeatures ? this : new SerializationConfig(this, this._mapperFeatures, var2);
    }

    public SerializationConfig withFilters(FilterProvider var1) {
        return var1 == this._filterProvider ? this : new SerializationConfig(this, var1);
    }

    public SerializationConfig withSerializationInclusion(JsonInclude$Include var1) {
        return this._serializationInclusion == var1 ? this : new SerializationConfig(this, var1);
    }

    @Override
    public boolean useRootWrapping() {
        return this._rootName != null ? this._rootName.length() > 0 : this.isEnabled(SerializationFeature.WRAP_ROOT_VALUE);
    }

    @Override
    public AnnotationIntrospector getAnnotationIntrospector() {
        return this.isEnabled(MapperFeature.USE_ANNOTATIONS) ? super.getAnnotationIntrospector() : AnnotationIntrospector.nopInstance();
    }

    @Override
    public BeanDescription introspectClassAnnotations(JavaType var1) {
        return this.getClassIntrospector().forClassAnnotations(this, var1, this);
    }

    @Override
    public BeanDescription introspectDirectClassAnnotations(JavaType var1) {
        return this.getClassIntrospector().forDirectClassAnnotations(this, var1, this);
    }

    @Override
    public VisibilityChecker<?> getDefaultVisibilityChecker() {
        VisibilityChecker var1 = super.getDefaultVisibilityChecker();
        if (!this.isEnabled(MapperFeature.AUTO_DETECT_GETTERS)) {
            var1 = var1.withGetterVisibility(JsonAutoDetect$Visibility.NONE);
        }

        if (!this.isEnabled(MapperFeature.AUTO_DETECT_IS_GETTERS)) {
            var1 = var1.withIsGetterVisibility(JsonAutoDetect$Visibility.NONE);
        }

        if (!this.isEnabled(MapperFeature.AUTO_DETECT_FIELDS)) {
            var1 = var1.withFieldVisibility(JsonAutoDetect$Visibility.NONE);
        }

        return var1;
    }

    public final boolean isEnabled(SerializationFeature var1) {
        return (this._serFeatures & var1.getMask()) != 0;
    }

    public final int getSerializationFeatures() {
        return this._serFeatures;
    }

    public JsonInclude$Include getSerializationInclusion() {
        return this._serializationInclusion != null ? this._serializationInclusion : JsonInclude$Include.ALWAYS;
    }

    public FilterProvider getFilterProvider() {
        return this._filterProvider;
    }

    public <T extends BeanDescription> T introspect(JavaType var1) {
        return (T)this.getClassIntrospector().forSerialization(this, var1, this);
    }

    @Override
    public String toString() {
        return "[SerializationConfig: flags=0x" + Integer.toHexString(this._serFeatures) + "]";
    }
}

