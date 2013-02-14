package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.ContainerSerializer;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.fasterxml.jackson.databind.ser.impl.PropertySerializerMap;
import com.fasterxml.jackson.databind.ser.impl.PropertySerializerMap$SerializerAndMapResult;
import com.fasterxml.jackson.databind.type.TypeFactory;
import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public class MapSerializer extends ContainerSerializer<Map<?, ?>> implements ContextualSerializer {
    protected static final JavaType UNSPECIFIED_TYPE = TypeFactory.unknownType();
    protected final BeanProperty _property;
    protected final HashSet<String> _ignoredEntries;
    protected final boolean _valueTypeIsStatic;
    protected final JavaType _keyType;
    protected final JavaType _valueType;
    protected JsonSerializer<Object> _keySerializer;
    protected JsonSerializer<Object> _valueSerializer;
    protected final TypeSerializer _valueTypeSerializer;
    protected PropertySerializerMap _dynamicValueSerializers;

    protected MapSerializer(
        HashSet<String> var1, JavaType var2, JavaType var3, boolean var4, TypeSerializer var5, JsonSerializer<?> var6, JsonSerializer<?> var7
    ) {
        super(Map.class, false);
        this._ignoredEntries = var1;
        this._keyType = var2;
        this._valueType = var3;
        this._valueTypeIsStatic = var4;
        this._valueTypeSerializer = var5;
        this._keySerializer = var6;
        this._valueSerializer = var7;
        this._dynamicValueSerializers = PropertySerializerMap.emptyMap();
        this._property = null;
    }

    protected MapSerializer(MapSerializer var1, BeanProperty var2, JsonSerializer<?> var3, JsonSerializer<?> var4, HashSet<String> var5) {
        super(Map.class, false);
        this._ignoredEntries = var5;
        this._keyType = var1._keyType;
        this._valueType = var1._valueType;
        this._valueTypeIsStatic = var1._valueTypeIsStatic;
        this._valueTypeSerializer = var1._valueTypeSerializer;
        this._keySerializer = var3;
        this._valueSerializer = var4;
        this._dynamicValueSerializers = var1._dynamicValueSerializers;
        this._property = var2;
    }

    protected MapSerializer(MapSerializer var1, TypeSerializer var2) {
        super(Map.class, false);
        this._ignoredEntries = var1._ignoredEntries;
        this._keyType = var1._keyType;
        this._valueType = var1._valueType;
        this._valueTypeIsStatic = var1._valueTypeIsStatic;
        this._valueTypeSerializer = var2;
        this._keySerializer = var1._keySerializer;
        this._valueSerializer = var1._valueSerializer;
        this._dynamicValueSerializers = var1._dynamicValueSerializers;
        this._property = var1._property;
    }

    public MapSerializer _withValueTypeSerializer(TypeSerializer var1) {
        return new MapSerializer(this, var1);
    }

    public MapSerializer withResolved(BeanProperty var1, JsonSerializer<?> var2, JsonSerializer<?> var3, HashSet<String> var4) {
        return new MapSerializer(this, var1, var2, var3, var4);
    }

    public static MapSerializer construct(
        String[] var0, JavaType var1, boolean var2, TypeSerializer var3, JsonSerializer<Object> var4, JsonSerializer<Object> var5
    ) {
        HashSet var6 = toSet(var0);
        JavaType var7;
        JavaType var8;
        if (var1 == null) {
            var8 = UNSPECIFIED_TYPE;
            var7 = UNSPECIFIED_TYPE;
        } else {
            var7 = var1.getKeyType();
            var8 = var1.getContentType();
        }

        if (!var2) {
            var2 = var8 != null && var8.isFinal();
        }

        return new MapSerializer(var6, var7, var8, var2, var3, var4, var5);
    }

    private static HashSet<String> toSet(String[] var0) {
        if (var0 != null && var0.length != 0) {
            HashSet var1 = new HashSet(var0.length);

            for (String var5 : var0) {
                var1.add(var5);
            }

            return var1;
        } else {
            return null;
        }
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider var1, BeanProperty var2) {
        JsonSerializer var3 = this._valueSerializer;
        if (var3 == null) {
            if (this._valueTypeIsStatic) {
                var3 = var1.findValueSerializer(this._valueType, var2);
            }
        } else if (var3 instanceof ContextualSerializer) {
            var3 = ((ContextualSerializer)var3).createContextual(var1, var2);
        }

        JsonSerializer var4 = this._keySerializer;
        if (var4 == null) {
            var4 = var1.findKeySerializer(this._keyType, var2);
        } else if (var4 instanceof ContextualSerializer) {
            var4 = ((ContextualSerializer)var4).createContextual(var1, var2);
        }

        HashSet var5 = this._ignoredEntries;
        AnnotationIntrospector var6 = var1.getAnnotationIntrospector();
        if (var6 != null && var2 != null) {
            String[] var7 = var6.findPropertiesToIgnore(var2.getMember());
            if (var7 != null) {
                var5 = var5 == null ? new HashSet() : new HashSet(var5);

                for (String var11 : var7) {
                    var5.add(var11);
                }
            }
        }

        return this.withResolved(var2, var4, var3, var5);
    }

    @Override
    public JavaType getContentType() {
        return this._valueType;
    }

    @Override
    public JsonSerializer<?> getContentSerializer() {
        return this._valueSerializer;
    }

    public boolean isEmpty(Map<?, ?> var1) {
        return var1 == null || var1.isEmpty();
    }

    public boolean hasSingleElement(Map<?, ?> var1) {
        return var1.size() == 1;
    }

    public JsonSerializer<?> getKeySerializer() {
        return this._keySerializer;
    }

    public void serialize(Map<?, ?> var1, JsonGenerator var2, SerializerProvider var3) {
        var2.writeStartObject();
        if (!var1.isEmpty()) {
            if (var3.isEnabled(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS)) {
                var1 = this._orderEntries(var1);
            }

            if (this._valueSerializer != null) {
                this.serializeFieldsUsing(var1, var2, var3, this._valueSerializer);
            } else {
                this.serializeFields(var1, var2, var3);
            }
        }

        var2.writeEndObject();
    }

    public void serializeWithType(Map<?, ?> var1, JsonGenerator var2, SerializerProvider var3, TypeSerializer var4) {
        var4.writeTypePrefixForObject(var1, var2);
        if (!var1.isEmpty()) {
            if (var3.isEnabled(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS)) {
                var1 = this._orderEntries(var1);
            }

            if (this._valueSerializer != null) {
                this.serializeFieldsUsing(var1, var2, var3, this._valueSerializer);
            } else {
                this.serializeFields(var1, var2, var3);
            }
        }

        var4.writeTypeSuffixForObject(var1, var2);
    }

    public void serializeFields(Map<?, ?> var1, JsonGenerator var2, SerializerProvider var3) {
        if (this._valueTypeSerializer != null) {
            this.serializeTypedFields(var1, var2, var3);
        } else {
            JsonSerializer var4 = this._keySerializer;
            HashSet var5 = this._ignoredEntries;
            boolean var6 = !var3.isEnabled(SerializationFeature.WRITE_NULL_MAP_VALUES);
            PropertySerializerMap var7 = this._dynamicValueSerializers;

            for (Entry var9 : var1.entrySet()) {
                Object var10 = var9.getValue();
                Object var11 = var9.getKey();
                if (var11 == null) {
                    var3.findNullKeySerializer(this._keyType, this._property).serialize(null, var2, var3);
                } else {
                    if (var6 && var10 == null || var5 != null && var5.contains(var11)) {
                        continue;
                    }

                    var4.serialize(var11, var2, var3);
                }

                if (var10 == null) {
                    var3.defaultSerializeNull(var2);
                } else {
                    Class var12 = var10.getClass();
                    JsonSerializer var13 = var7.serializerFor(var12);
                    if (var13 == null) {
                        if (this._valueType.hasGenericTypes()) {
                            var13 = this._findAndAddDynamic(var7, var3.constructSpecializedType(this._valueType, var12), var3);
                        } else {
                            var13 = this._findAndAddDynamic(var7, var12, var3);
                        }

                        var7 = this._dynamicValueSerializers;
                    }

                    try {
                        var13.serialize(var10, var2, var3);
                    } catch (Exception var16) {
                        String var15 = "" + var11;
                        this.wrapAndThrow(var3, var16, var1, var15);
                    }
                }
            }
        }
    }

    protected void serializeFieldsUsing(Map<?, ?> var1, JsonGenerator var2, SerializerProvider var3, JsonSerializer<Object> var4) {
        JsonSerializer var5 = this._keySerializer;
        HashSet var6 = this._ignoredEntries;
        TypeSerializer var7 = this._valueTypeSerializer;
        boolean var8 = !var3.isEnabled(SerializationFeature.WRITE_NULL_MAP_VALUES);

        for (Entry var10 : var1.entrySet()) {
            Object var11 = var10.getValue();
            Object var12 = var10.getKey();
            if (var12 == null) {
                var3.findNullKeySerializer(this._keyType, this._property).serialize(null, var2, var3);
            } else {
                if (var8 && var11 == null || var6 != null && var6.contains(var12)) {
                    continue;
                }

                var5.serialize(var12, var2, var3);
            }

            if (var11 == null) {
                var3.defaultSerializeNull(var2);
            } else {
                try {
                    if (var7 == null) {
                        var4.serialize(var11, var2, var3);
                    } else {
                        var4.serializeWithType(var11, var2, var3, var7);
                    }
                } catch (Exception var15) {
                    String var14 = "" + var12;
                    this.wrapAndThrow(var3, var15, var1, var14);
                }
            }
        }
    }

    protected void serializeTypedFields(Map<?, ?> var1, JsonGenerator var2, SerializerProvider var3) {
        JsonSerializer var4 = this._keySerializer;
        JsonSerializer var5 = null;
        Class var6 = null;
        HashSet var7 = this._ignoredEntries;
        boolean var8 = !var3.isEnabled(SerializationFeature.WRITE_NULL_MAP_VALUES);

        for (Entry var10 : var1.entrySet()) {
            Object var11 = var10.getValue();
            Object var12 = var10.getKey();
            if (var12 == null) {
                var3.findNullKeySerializer(this._keyType, this._property).serialize(null, var2, var3);
            } else {
                if (var8 && var11 == null || var7 != null && var7.contains(var12)) {
                    continue;
                }

                var4.serialize(var12, var2, var3);
            }

            if (var11 == null) {
                var3.defaultSerializeNull(var2);
            } else {
                Class var13 = var11.getClass();
                JsonSerializer var14;
                if (var13 == var6) {
                    var14 = var5;
                } else {
                    var14 = var3.findValueSerializer(var13, this._property);
                    var5 = var14;
                    var6 = var13;
                }

                try {
                    var14.serializeWithType(var11, var2, var3, this._valueTypeSerializer);
                } catch (Exception var17) {
                    String var16 = "" + var12;
                    this.wrapAndThrow(var3, var17, var1, var16);
                }
            }
        }
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        return this.createSchemaNode("object", true);
    }

    protected final JsonSerializer<Object> _findAndAddDynamic(PropertySerializerMap var1, Class<?> var2, SerializerProvider var3) {
        PropertySerializerMap$SerializerAndMapResult var4 = var1.findAndAddSerializer(var2, var3, this._property);
        if (var1 != var4.map) {
            this._dynamicValueSerializers = var4.map;
        }

        return var4.serializer;
    }

    protected final JsonSerializer<Object> _findAndAddDynamic(PropertySerializerMap var1, JavaType var2, SerializerProvider var3) {
        PropertySerializerMap$SerializerAndMapResult var4 = var1.findAndAddSerializer(var2, var3, this._property);
        if (var1 != var4.map) {
            this._dynamicValueSerializers = var4.map;
        }

        return var4.serializer;
    }

    protected Map<?, ?> _orderEntries(Map<?, ?> var1) {
        return var1 instanceof SortedMap ? var1 : new TreeMap(var1);
    }
}

