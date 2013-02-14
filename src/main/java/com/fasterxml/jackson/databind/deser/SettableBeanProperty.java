package com.fasterxml.jackson.databind.deser;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.util.InternCache;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.deser.impl.NullProvider;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.introspect.BeanPropertyDefinition;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import com.fasterxml.jackson.databind.util.Annotations;
import com.fasterxml.jackson.databind.util.ViewMatcher;
import java.io.IOException;
import java.lang.annotation.Annotation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class SettableBeanProperty implements BeanProperty {
    protected final String _propName;
    protected final JavaType _type;
    protected final Annotations _contextAnnotations;
    protected JsonDeserializer<Object> _valueDeserializer;
    protected TypeDeserializer _valueTypeDeserializer;
    protected NullProvider _nullProvider;
    protected String _managedReferenceName;
    protected ViewMatcher _viewMatcher;
    protected int _propertyIndex = -1;

    public SettableBeanProperty(BeanPropertyDefinition var1, JavaType var2, TypeDeserializer var3, Annotations var4) {
        this(var1.getName(), var2, var3, var4);
    }

    public SettableBeanProperty(String var1, JavaType var2, TypeDeserializer var3, Annotations var4) {
        if (var1 != null && var1.length() != 0) {
            this._propName = InternCache.instance.intern(var1);
        } else {
            this._propName = "";
        }

        this._type = var2;
        this._contextAnnotations = var4;
        this._viewMatcher = null;
        if (var3 != null) {
            var3 = var3.forProperty(this);
        }

        this._valueTypeDeserializer = var3;
    }

    public SettableBeanProperty(SettableBeanProperty var1) {
        this._propName = var1._propName;
        this._type = var1._type;
        this._contextAnnotations = var1._contextAnnotations;
        this._valueDeserializer = var1._valueDeserializer;
        this._valueTypeDeserializer = var1._valueTypeDeserializer;
        this._nullProvider = var1._nullProvider;
        this._managedReferenceName = var1._managedReferenceName;
        this._propertyIndex = var1._propertyIndex;
        this._viewMatcher = var1._viewMatcher;
    }

    public SettableBeanProperty(SettableBeanProperty var1, JsonDeserializer<?> var2) {
        this._propName = var1._propName;
        this._type = var1._type;
        this._contextAnnotations = var1._contextAnnotations;
        this._valueTypeDeserializer = var1._valueTypeDeserializer;
        this._managedReferenceName = var1._managedReferenceName;
        this._propertyIndex = var1._propertyIndex;
        this._valueDeserializer = var2;
        if (var2 == null) {
            this._nullProvider = null;
        } else {
            Object var3 = var2.getNullValue();
            this._nullProvider = var3 == null ? null : new NullProvider(this._type, var3);
        }

        this._viewMatcher = var1._viewMatcher;
    }

    public SettableBeanProperty(SettableBeanProperty var1, String var2) {
        this._propName = var2;
        this._type = var1._type;
        this._contextAnnotations = var1._contextAnnotations;
        this._valueDeserializer = var1._valueDeserializer;
        this._valueTypeDeserializer = var1._valueTypeDeserializer;
        this._nullProvider = var1._nullProvider;
        this._managedReferenceName = var1._managedReferenceName;
        this._propertyIndex = var1._propertyIndex;
        this._viewMatcher = var1._viewMatcher;
    }

    public abstract SettableBeanProperty withValueDeserializer(JsonDeserializer<?> jsonDeserializer);

    public abstract SettableBeanProperty withName(String string);

    public void setManagedReferenceName(String var1) {
        this._managedReferenceName = var1;
    }

    public void setViews(Class<?>[] var1) {
        if (var1 == null) {
            this._viewMatcher = null;
        } else {
            this._viewMatcher = ViewMatcher.construct(var1);
        }
    }

    public void assignIndex(int var1) {
        if (this._propertyIndex != -1) {
            throw new IllegalStateException("Property '" + this.getName() + "' already had index (" + this._propertyIndex + "), trying to assign " + var1);
        }

        this._propertyIndex = var1;
    }

    @Override
    public final String getName() {
        return this._propName;
    }

    @Override
    public JavaType getType() {
        return this._type;
    }

    @Override
    public abstract <A extends Annotation> A getAnnotation(Class<A> class_);

    @Override
    public abstract AnnotatedMember getMember();

    @Override
    public <A extends Annotation> A getContextAnnotation(Class<A> var1) {
        return this._contextAnnotations.get(var1);
    }

    protected final Class<?> getDeclaringClass() {
        return this.getMember().getDeclaringClass();
    }

    public String getManagedReferenceName() {
        return this._managedReferenceName;
    }

    public boolean hasValueDeserializer() {
        return this._valueDeserializer != null;
    }

    public boolean hasValueTypeDeserializer() {
        return this._valueTypeDeserializer != null;
    }

    public JsonDeserializer<Object> getValueDeserializer() {
        return this._valueDeserializer;
    }

    public TypeDeserializer getValueTypeDeserializer() {
        return this._valueTypeDeserializer;
    }

    public boolean visibleInView(Class<?> var1) {
        return this._viewMatcher == null || this._viewMatcher.isVisibleForView(var1);
    }

    public boolean hasViews() {
        return this._viewMatcher != null;
    }

    public int getPropertyIndex() {
        return this._propertyIndex;
    }

    public Object getInjectableValueId() {
        return null;
    }

    public abstract void deserializeAndSet(JsonParser jsonParser, DeserializationContext deserializationContext, Object object);

    public abstract Object deserializeSetAndReturn(JsonParser jsonParser, DeserializationContext deserializationContext, Object object);

    public abstract void set(Object object, Object object2);

    public abstract Object setAndReturn(Object object, Object object2);

    public final Object deserialize(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_NULL) {
            return this._nullProvider == null ? null : this._nullProvider.nullValue(var2);
        } else {
            return this._valueTypeDeserializer != null
                ? this._valueDeserializer.deserializeWithType(var1, var2, this._valueTypeDeserializer)
                : this._valueDeserializer.deserialize(var1, var2);
        }
    }

    protected void _throwAsIOE(Exception var1, Object var2) {
        if (var1 instanceof IllegalArgumentException) {
            String var3 = var2 == null ? "[NULL]" : var2.getClass().getName();
            StringBuilder var4 = new StringBuilder("Problem deserializing property '").append(this.getName());
            var4.append("' (expected type: ").append(this.getType());
            var4.append("; actual type: ").append(var3).append(")");
            String var5 = var1.getMessage();
            if (var5 != null) {
                var4.append(", problem: ").append(var5);
            } else {
                var4.append(" (no error message provided)");
            }

            throw new JsonMappingException(var4.toString(), null, var1);
        } else {
            this._throwAsIOE(var1);
        }
    }

    protected IOException _throwAsIOE(Exception var1) {
        if (var1 instanceof IOException) {
            throw (IOException)var1;
        }

        if (var1 instanceof RuntimeException) {
            throw (RuntimeException)var1;
        }

        Throwable var2 = var1;

        while (var2.getCause() != null) {
            var2 = var2.getCause();
        }

        throw new JsonMappingException(var2.getMessage(), null, var2);
    }

    @Override
    public String toString() {
        return "[property '" + this.getName() + "']";
    }
}

