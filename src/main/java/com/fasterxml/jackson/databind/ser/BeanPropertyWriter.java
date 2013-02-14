package com.fasterxml.jackson.databind.ser;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.io.SerializedString;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.introspect.AnnotatedField;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import com.fasterxml.jackson.databind.introspect.BeanPropertyDefinition;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.impl.PropertySerializerMap;
import com.fasterxml.jackson.databind.ser.impl.PropertySerializerMap$SerializerAndMapResult;
import com.fasterxml.jackson.databind.ser.impl.UnwrappingBeanPropertyWriter;
import com.fasterxml.jackson.databind.util.Annotations;
import com.fasterxml.jackson.databind.util.NameTransformer;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BeanPropertyWriter implements BeanProperty {
    public static final Object MARKER_FOR_EMPTY = new Object();
    protected final AnnotatedMember _member;
    protected final Annotations _contextAnnotations;
    protected final JavaType _declaredType;
    protected final Method _accessorMethod;
    protected final Field _field;
    protected HashMap<Object, Object> _internalSettings;
    protected final SerializedString _name;
    protected final JavaType _cfgSerializationType;
    protected JsonSerializer<Object> _serializer;
    protected JsonSerializer<Object> _nullSerializer;
    protected PropertySerializerMap _dynamicSerializers;
    protected final boolean _suppressNulls;
    protected final Object _suppressableValue;
    protected final Class<?>[] _includeInViews;
    protected TypeSerializer _typeSerializer;
    protected JavaType _nonTrivialBaseType;

    public BeanPropertyWriter(
        BeanPropertyDefinition var1,
        AnnotatedMember var2,
        Annotations var3,
        JavaType var4,
        JsonSerializer<?> var5,
        TypeSerializer var6,
        JavaType var7,
        boolean var8,
        Object var9
    ) {
        this._member = var2;
        this._contextAnnotations = var3;
        this._name = new SerializedString(var1.getName());
        this._declaredType = var4;
        this._serializer = var5;
        this._dynamicSerializers = var5 == null ? PropertySerializerMap.emptyMap() : null;
        this._typeSerializer = var6;
        this._cfgSerializationType = var7;
        if (var2 instanceof AnnotatedField) {
            this._accessorMethod = null;
            this._field = (Field)var2.getMember();
        } else {
            if (!(var2 instanceof AnnotatedMethod)) {
                throw new IllegalArgumentException("Can not pass member of type " + var2.getClass().getName());
            }

            this._accessorMethod = (Method)var2.getMember();
            this._field = null;
        }

        this._suppressNulls = var8;
        this._suppressableValue = var9;
        this._includeInViews = var1.findViews();
        this._nullSerializer = null;
    }

    public BeanPropertyWriter(BeanPropertyWriter var1) {
        this(var1, var1._name);
    }

    public BeanPropertyWriter(BeanPropertyWriter var1, SerializedString var2) {
        this._name = var2;
        this._member = var1._member;
        this._contextAnnotations = var1._contextAnnotations;
        this._declaredType = var1._declaredType;
        this._accessorMethod = var1._accessorMethod;
        this._field = var1._field;
        this._serializer = var1._serializer;
        this._nullSerializer = var1._nullSerializer;
        if (var1._internalSettings != null) {
            this._internalSettings = new HashMap<>(var1._internalSettings);
        }

        this._cfgSerializationType = var1._cfgSerializationType;
        this._dynamicSerializers = var1._dynamicSerializers;
        this._suppressNulls = var1._suppressNulls;
        this._suppressableValue = var1._suppressableValue;
        this._includeInViews = var1._includeInViews;
        this._typeSerializer = var1._typeSerializer;
        this._nonTrivialBaseType = var1._nonTrivialBaseType;
    }

    public BeanPropertyWriter rename(NameTransformer var1) {
        String var2 = var1.transform(this._name.getValue());
        return var2.equals(this._name.toString()) ? this : new BeanPropertyWriter(this, new SerializedString(var2));
    }

    public void assignSerializer(JsonSerializer<Object> var1) {
        if (this._serializer != null && this._serializer != var1) {
            throw new IllegalStateException("Can not override serializer");
        }

        this._serializer = var1;
    }

    public void assignNullSerializer(JsonSerializer<Object> var1) {
        if (this._nullSerializer != null && this._nullSerializer != var1) {
            throw new IllegalStateException("Can not override null serializer");
        }

        this._nullSerializer = var1;
    }

    public BeanPropertyWriter unwrappingWriter(NameTransformer var1) {
        return new UnwrappingBeanPropertyWriter(this, var1);
    }

    public void setNonTrivialBaseType(JavaType var1) {
        this._nonTrivialBaseType = var1;
    }

    @Override
    public String getName() {
        return this._name.getValue();
    }

    @Override
    public JavaType getType() {
        return this._declaredType;
    }

    @Override
    public <A extends Annotation> A getAnnotation(Class<A> var1) {
        return this._member.getAnnotation(var1);
    }

    @Override
    public <A extends Annotation> A getContextAnnotation(Class<A> var1) {
        return this._contextAnnotations.get(var1);
    }

    @Override
    public AnnotatedMember getMember() {
        return this._member;
    }

    public Object getInternalSetting(Object var1) {
        return this._internalSettings == null ? null : this._internalSettings.get(var1);
    }

    public Object setInternalSetting(Object var1, Object var2) {
        if (this._internalSettings == null) {
            this._internalSettings = new HashMap<>();
        }

        return this._internalSettings.put(var1, var2);
    }

    public Object removeInternalSetting(Object var1) {
        Object var2 = null;
        if (this._internalSettings != null) {
            var2 = this._internalSettings.remove(var1);
            if (this._internalSettings.size() == 0) {
                this._internalSettings = null;
            }
        }

        return var2;
    }

    public SerializedString getSerializedName() {
        return this._name;
    }

    public boolean hasSerializer() {
        return this._serializer != null;
    }

    public boolean hasNullSerializer() {
        return this._nullSerializer != null;
    }

    public boolean willSuppressNulls() {
        return this._suppressNulls;
    }

    public JsonSerializer<Object> getSerializer() {
        return this._serializer;
    }

    public JavaType getSerializationType() {
        return this._cfgSerializationType;
    }

    public Class<?> getRawSerializationType() {
        return this._cfgSerializationType == null ? null : this._cfgSerializationType.getRawClass();
    }

    public Class<?> getPropertyType() {
        return this._accessorMethod != null ? this._accessorMethod.getReturnType() : this._field.getType();
    }

    public Type getGenericPropertyType() {
        return this._accessorMethod != null ? this._accessorMethod.getGenericReturnType() : this._field.getGenericType();
    }

    public Class<?>[] getViews() {
        return this._includeInViews;
    }

    public void serializeAsField(Object var1, JsonGenerator var2, SerializerProvider var3) {
        Object var4 = this.get(var1);
        if (var4 == null) {
            if (this._nullSerializer != null) {
                var2.writeFieldName(this._name);
                this._nullSerializer.serialize(null, var2, var3);
            }
        } else {
            JsonSerializer var5 = this._serializer;
            if (var5 == null) {
                Class var6 = var4.getClass();
                PropertySerializerMap var7 = this._dynamicSerializers;
                var5 = var7.serializerFor(var6);
                if (var5 == null) {
                    var5 = this._findAndAddDynamic(var7, var6, var3);
                }
            }

            if (this._suppressableValue != null) {
                if (MARKER_FOR_EMPTY == this._suppressableValue) {
                    if (var5.isEmpty(var4)) {
                        return;
                    }
                } else if (this._suppressableValue.equals(var4)) {
                    return;
                }
            }

            if (var4 == var1) {
                this._handleSelfReference(var1, var5);
            }

            var2.writeFieldName(this._name);
            if (this._typeSerializer == null) {
                var5.serialize(var4, var2, var3);
            } else {
                var5.serializeWithType(var4, var2, var3, this._typeSerializer);
            }
        }
    }

    public void serializeAsColumn(Object var1, JsonGenerator var2, SerializerProvider var3) {
        Object var4 = this.get(var1);
        if (var4 == null) {
            if (this._nullSerializer != null) {
                this._nullSerializer.serialize(null, var2, var3);
            }
        } else {
            JsonSerializer var5 = this._serializer;
            if (var5 == null) {
                Class var6 = var4.getClass();
                PropertySerializerMap var7 = this._dynamicSerializers;
                var5 = var7.serializerFor(var6);
                if (var5 == null) {
                    var5 = this._findAndAddDynamic(var7, var6, var3);
                }
            }

            if (this._suppressableValue != null) {
                if (MARKER_FOR_EMPTY == this._suppressableValue) {
                    if (var5.isEmpty(var4)) {
                        return;
                    }
                } else if (this._suppressableValue.equals(var4)) {
                    return;
                }
            }

            if (var4 == var1) {
                this._handleSelfReference(var1, var5);
            }

            if (this._typeSerializer == null) {
                var5.serialize(var4, var2, var3);
            } else {
                var5.serializeWithType(var4, var2, var3, this._typeSerializer);
            }
        }
    }

    protected JsonSerializer<Object> _findAndAddDynamic(PropertySerializerMap var1, Class<?> var2, SerializerProvider var3) {
        PropertySerializerMap$SerializerAndMapResult var4;
        if (this._nonTrivialBaseType != null) {
            JavaType var5 = var3.constructSpecializedType(this._nonTrivialBaseType, var2);
            var4 = var1.findAndAddSerializer(var5, var3, this);
        } else {
            var4 = var1.findAndAddSerializer(var2, var3, this);
        }

        if (var1 != var4.map) {
            this._dynamicSerializers = var4.map;
        }

        return var4.serializer;
    }

    public final Object get(Object var1) {
        return this._accessorMethod != null ? this._accessorMethod.invoke(var1) : this._field.get(var1);
    }

    protected void _handleSelfReference(Object var1, JsonSerializer<?> var2) {
        if (!var2.usesObjectId()) {
            throw new JsonMappingException("Direct self-reference leading to cycle");
        }
    }

    @Override
    public String toString() {
        StringBuilder var1 = new StringBuilder(40);
        var1.append("property '").append(this.getName()).append("' (");
        if (this._accessorMethod != null) {
            var1.append("via method ").append(this._accessorMethod.getDeclaringClass().getName()).append("#").append(this._accessorMethod.getName());
        } else {
            var1.append("field \"").append(this._field.getDeclaringClass().getName()).append("#").append(this._field.getName());
        }

        if (this._serializer == null) {
            var1.append(", no static serializer");
        } else {
            var1.append(", static serializer of type " + this._serializer.getClass().getName());
        }

        var1.append(')');
        return var1.toString();
    }
}

