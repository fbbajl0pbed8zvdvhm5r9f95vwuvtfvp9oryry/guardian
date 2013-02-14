package com.fasterxml.jackson.databind;

import com.fasterxml.jackson.annotation.JsonAutoDetect$Visibility;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.core.Base64Variant;
import com.fasterxml.jackson.core.Base64Variants;
import com.fasterxml.jackson.databind.cfg.BaseSettings;
import com.fasterxml.jackson.databind.cfg.HandlerInstantiator;
import com.fasterxml.jackson.databind.cfg.MapperConfigBase;
import com.fasterxml.jackson.databind.deser.DeserializationProblemHandler;
import com.fasterxml.jackson.databind.introspect.ClassIntrospector;
import com.fasterxml.jackson.databind.introspect.NopAnnotationIntrospector;
import com.fasterxml.jackson.databind.introspect.VisibilityChecker;
import com.fasterxml.jackson.databind.jsontype.SubtypeResolver;
import com.fasterxml.jackson.databind.jsontype.TypeResolverBuilder;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.type.ClassKey;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.fasterxml.jackson.databind.util.LinkedNode;
import java.text.DateFormat;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class DeserializationConfig extends MapperConfigBase<DeserializationFeature, DeserializationConfig> {
    protected final int _deserFeatures;
    protected final LinkedNode<DeserializationProblemHandler> _problemHandlers;
    protected final JsonNodeFactory _nodeFactory;

    public DeserializationConfig(BaseSettings var1, SubtypeResolver var2, Map<ClassKey, Class<?>> var3) {
        super(var1, var2, var3);
        this._deserFeatures = collectFeatureDefaults(DeserializationFeature.class);
        this._nodeFactory = JsonNodeFactory.instance;
        this._problemHandlers = null;
    }

    private DeserializationConfig(DeserializationConfig var1, SubtypeResolver var2) {
        super(var1, var2);
        this._deserFeatures = var1._deserFeatures;
        this._nodeFactory = var1._nodeFactory;
        this._problemHandlers = var1._problemHandlers;
    }

    private DeserializationConfig(DeserializationConfig var1, int var2, int var3) {
        super(var1, var2);
        this._deserFeatures = var3;
        this._nodeFactory = var1._nodeFactory;
        this._problemHandlers = var1._problemHandlers;
    }

    private DeserializationConfig(DeserializationConfig var1, BaseSettings var2) {
        super(var1, var2);
        this._deserFeatures = var1._deserFeatures;
        this._nodeFactory = var1._nodeFactory;
        this._problemHandlers = var1._problemHandlers;
    }

    private DeserializationConfig(DeserializationConfig var1, JsonNodeFactory var2) {
        super(var1);
        this._deserFeatures = var1._deserFeatures;
        this._problemHandlers = var1._problemHandlers;
        this._nodeFactory = var2;
    }

    private DeserializationConfig(DeserializationConfig var1, LinkedNode<DeserializationProblemHandler> var2) {
        super(var1);
        this._deserFeatures = var1._deserFeatures;
        this._problemHandlers = var2;
        this._nodeFactory = var1._nodeFactory;
    }

    private DeserializationConfig(DeserializationConfig var1, String var2) {
        super(var1, var2);
        this._deserFeatures = var1._deserFeatures;
        this._problemHandlers = var1._problemHandlers;
        this._nodeFactory = var1._nodeFactory;
    }

    private DeserializationConfig(DeserializationConfig var1, Class<?> var2) {
        super(var1, var2);
        this._deserFeatures = var1._deserFeatures;
        this._problemHandlers = var1._problemHandlers;
        this._nodeFactory = var1._nodeFactory;
    }

    public DeserializationConfig with(MapperFeature... var1) {
        int var2 = this._mapperFeatures;

        for (MapperFeature var6 : var1) {
            var2 |= var6.getMask();
        }

        return var2 == this._mapperFeatures ? this : new DeserializationConfig(this, var2, this._deserFeatures);
    }

    public DeserializationConfig without(MapperFeature... var1) {
        int var2 = this._mapperFeatures;

        for (MapperFeature var6 : var1) {
            var2 &= ~var6.getMask();
        }

        return var2 == this._mapperFeatures ? this : new DeserializationConfig(this, var2, this._deserFeatures);
    }

    public DeserializationConfig with(ClassIntrospector var1) {
        return this._withBase(this._base.withClassIntrospector(var1));
    }

    public DeserializationConfig with(AnnotationIntrospector var1) {
        return this._withBase(this._base.withAnnotationIntrospector(var1));
    }

    public DeserializationConfig with(VisibilityChecker<?> var1) {
        return this._withBase(this._base.withVisibilityChecker(var1));
    }

    public DeserializationConfig withVisibility(PropertyAccessor var1, JsonAutoDetect$Visibility var2) {
        return this._withBase(this._base.withVisibility(var1, var2));
    }

    public DeserializationConfig with(TypeResolverBuilder<?> var1) {
        return this._withBase(this._base.withTypeResolverBuilder(var1));
    }

    public DeserializationConfig with(SubtypeResolver var1) {
        return this._subtypeResolver == var1 ? this : new DeserializationConfig(this, var1);
    }

    public DeserializationConfig with(PropertyNamingStrategy var1) {
        return this._withBase(this._base.withPropertyNamingStrategy(var1));
    }

    public DeserializationConfig withRootName(String var1) {
        if (var1 == null) {
            if (this._rootName == null) {
                return this;
            }
        } else if (var1.equals(this._rootName)) {
            return this;
        }

        return new DeserializationConfig(this, var1);
    }

    public DeserializationConfig with(TypeFactory var1) {
        return this._withBase(this._base.withTypeFactory(var1));
    }

    public DeserializationConfig with(DateFormat var1) {
        return this._withBase(this._base.withDateFormat(var1));
    }

    public DeserializationConfig with(HandlerInstantiator var1) {
        return this._withBase(this._base.withHandlerInstantiator(var1));
    }

    public DeserializationConfig withInsertedAnnotationIntrospector(AnnotationIntrospector var1) {
        return this._withBase(this._base.withInsertedAnnotationIntrospector(var1));
    }

    public DeserializationConfig withAppendedAnnotationIntrospector(AnnotationIntrospector var1) {
        return this._withBase(this._base.withAppendedAnnotationIntrospector(var1));
    }

    public DeserializationConfig withView(Class<?> var1) {
        return this._view == var1 ? this : new DeserializationConfig(this, var1);
    }

    public DeserializationConfig with(Locale var1) {
        return this._withBase(this._base.with(var1));
    }

    public DeserializationConfig with(TimeZone var1) {
        return this._withBase(this._base.with(var1));
    }

    private final DeserializationConfig _withBase(BaseSettings var1) {
        return this._base == var1 ? this : new DeserializationConfig(this, var1);
    }

    public DeserializationConfig with(JsonNodeFactory var1) {
        return this._nodeFactory == var1 ? this : new DeserializationConfig(this, var1);
    }

    public DeserializationConfig withHandler(DeserializationProblemHandler var1) {
        return LinkedNode.contains(this._problemHandlers, var1) ? this : new DeserializationConfig(this, new LinkedNode<>(var1, this._problemHandlers));
    }

    public DeserializationConfig withNoProblemHandlers() {
        return this._problemHandlers == null ? this : new DeserializationConfig(this, (LinkedNode<DeserializationProblemHandler>)null);
    }

    public DeserializationConfig with(DeserializationFeature var1) {
        int var2 = this._deserFeatures | var1.getMask();
        return var2 == this._deserFeatures ? this : new DeserializationConfig(this, this._mapperFeatures, var2);
    }

    public DeserializationConfig with(DeserializationFeature var1, DeserializationFeature... var2) {
        int var3 = this._deserFeatures | var1.getMask();

        for (DeserializationFeature var7 : var2) {
            var3 |= var7.getMask();
        }

        return var3 == this._deserFeatures ? this : new DeserializationConfig(this, this._mapperFeatures, var3);
    }

    public DeserializationConfig withFeatures(DeserializationFeature... var1) {
        int var2 = this._deserFeatures;

        for (DeserializationFeature var6 : var1) {
            var2 |= var6.getMask();
        }

        return var2 == this._deserFeatures ? this : new DeserializationConfig(this, this._mapperFeatures, var2);
    }

    public DeserializationConfig without(DeserializationFeature var1) {
        int var2 = this._deserFeatures & ~var1.getMask();
        return var2 == this._deserFeatures ? this : new DeserializationConfig(this, this._mapperFeatures, var2);
    }

    public DeserializationConfig without(DeserializationFeature var1, DeserializationFeature... var2) {
        int var3 = this._deserFeatures & ~var1.getMask();

        for (DeserializationFeature var7 : var2) {
            var3 &= ~var7.getMask();
        }

        return var3 == this._deserFeatures ? this : new DeserializationConfig(this, this._mapperFeatures, var3);
    }

    public DeserializationConfig withoutFeatures(DeserializationFeature... var1) {
        int var2 = this._deserFeatures;

        for (DeserializationFeature var6 : var1) {
            var2 &= ~var6.getMask();
        }

        return var2 == this._deserFeatures ? this : new DeserializationConfig(this, this._mapperFeatures, var2);
    }

    @Override
    public AnnotationIntrospector getAnnotationIntrospector() {
        return this.isEnabled(MapperFeature.USE_ANNOTATIONS) ? super.getAnnotationIntrospector() : NopAnnotationIntrospector.instance;
    }

    @Override
    public boolean useRootWrapping() {
        return this._rootName != null ? this._rootName.length() > 0 : this.isEnabled(DeserializationFeature.UNWRAP_ROOT_VALUE);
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
        if (!this.isEnabled(MapperFeature.AUTO_DETECT_SETTERS)) {
            var1 = var1.withSetterVisibility(JsonAutoDetect$Visibility.NONE);
        }

        if (!this.isEnabled(MapperFeature.AUTO_DETECT_CREATORS)) {
            var1 = var1.withCreatorVisibility(JsonAutoDetect$Visibility.NONE);
        }

        if (!this.isEnabled(MapperFeature.AUTO_DETECT_FIELDS)) {
            var1 = var1.withFieldVisibility(JsonAutoDetect$Visibility.NONE);
        }

        return var1;
    }

    public final boolean isEnabled(DeserializationFeature var1) {
        return (this._deserFeatures & var1.getMask()) != 0;
    }

    public final int getDeserializationFeatures() {
        return this._deserFeatures;
    }

    public LinkedNode<DeserializationProblemHandler> getProblemHandlers() {
        return this._problemHandlers;
    }

    public Base64Variant getBase64Variant() {
        return Base64Variants.getDefaultVariant();
    }

    public final JsonNodeFactory getNodeFactory() {
        return this._nodeFactory;
    }

    public <T extends BeanDescription> T introspect(JavaType var1) {
        return (T)this.getClassIntrospector().forDeserialization(this, var1, this);
    }

    public <T extends BeanDescription> T introspectForCreation(JavaType var1) {
        return (T)this.getClassIntrospector().forCreation(this, var1, this);
    }

    public <T extends BeanDescription> T introspectForBuilder(JavaType var1) {
        return (T)this.getClassIntrospector().forDeserializationWithBuilder(this, var1, this);
    }
}

