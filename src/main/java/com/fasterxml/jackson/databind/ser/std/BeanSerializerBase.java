package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.annotation.JsonFormat$Shape;
import com.fasterxml.jackson.annotation.JsonFormat$Value;
import com.fasterxml.jackson.annotation.ObjectIdGenerator;
import com.fasterxml.jackson.annotation.ObjectIdGenerators$PropertyGenerator;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.io.SerializedString;
import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonMappingException$Reference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.introspect.ObjectIdInfo;
import com.fasterxml.jackson.databind.jsonschema.JsonSchema;
import com.fasterxml.jackson.databind.jsonschema.JsonSerializableSchema;
import com.fasterxml.jackson.databind.jsonschema.SchemaAware;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.ser.AnyGetterWriter;
import com.fasterxml.jackson.databind.ser.BeanPropertyFilter;
import com.fasterxml.jackson.databind.ser.BeanPropertyWriter;
import com.fasterxml.jackson.databind.ser.BeanSerializerBuilder;
import com.fasterxml.jackson.databind.ser.ContainerSerializer;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.fasterxml.jackson.databind.ser.FilterProvider;
import com.fasterxml.jackson.databind.ser.ResolvableSerializer;
import com.fasterxml.jackson.databind.ser.impl.ObjectIdWriter;
import com.fasterxml.jackson.databind.ser.impl.PropertyBasedObjectIdGenerator;
import com.fasterxml.jackson.databind.ser.impl.WritableObjectId;
import com.fasterxml.jackson.databind.util.ArrayBuilders;
import com.fasterxml.jackson.databind.util.NameTransformer;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class BeanSerializerBase extends StdSerializer implements SchemaAware, ContextualSerializer, ResolvableSerializer {
    protected static final BeanPropertyWriter[] NO_PROPS = new BeanPropertyWriter[0];
    protected final BeanPropertyWriter[] _props;
    protected final BeanPropertyWriter[] _filteredProps;
    protected final AnyGetterWriter _anyGetterWriter;
    protected final Object _propertyFilterId;
    protected final AnnotatedMember _typeId;
    protected final ObjectIdWriter _objectIdWriter;

    public BeanSerializerBase(JavaType var1, BeanSerializerBuilder var2, BeanPropertyWriter[] var3, BeanPropertyWriter[] var4) {
        super(var1);
        this._props = var3;
        this._filteredProps = var4;
        if (var2 == null) {
            this._typeId = null;
            this._anyGetterWriter = null;
            this._propertyFilterId = null;
            this._objectIdWriter = null;
        } else {
            this._typeId = var2.getTypeId();
            this._anyGetterWriter = var2.getAnyGetter();
            this._propertyFilterId = var2.getFilterId();
            this._objectIdWriter = var2.getObjectIdWriter();
        }
    }

    public BeanSerializerBase(BeanSerializerBase var1, BeanPropertyWriter[] var2, BeanPropertyWriter[] var3) {
        super(var1._handledType);
        this._props = var2;
        this._filteredProps = var3;
        this._typeId = var1._typeId;
        this._anyGetterWriter = var1._anyGetterWriter;
        this._objectIdWriter = var1._objectIdWriter;
        this._propertyFilterId = var1._propertyFilterId;
    }

    public BeanSerializerBase(BeanSerializerBase var1, ObjectIdWriter var2) {
        super(var1._handledType);
        this._props = var1._props;
        this._filteredProps = var1._filteredProps;
        this._typeId = var1._typeId;
        this._anyGetterWriter = var1._anyGetterWriter;
        this._objectIdWriter = var2;
        this._propertyFilterId = var1._propertyFilterId;
    }

    public BeanSerializerBase(BeanSerializerBase var1, String[] var2) {
        super(var1._handledType);
        HashSet var3 = ArrayBuilders.arrayToSet(var2);
        BeanPropertyWriter[] var4 = var1._props;
        BeanPropertyWriter[] var5 = var1._filteredProps;
        int var6 = var4.length;
        ArrayList var7 = new ArrayList(var6);
        ArrayList var8 = var5 == null ? null : new ArrayList(var6);

        for (int var9 = 0; var9 < var6; var9++) {
            BeanPropertyWriter var10 = var4[var9];
            if (!var3.contains(var10.getName())) {
                var7.add(var10);
                if (var5 != null) {
                    var8.add(var5[var9]);
                }
            }
        }

        this._props = var7.toArray(new BeanPropertyWriter[var7.size()]);
        this._filteredProps = var8 == null ? null : var8.toArray(new BeanPropertyWriter[var8.size()]);
        this._typeId = var1._typeId;
        this._anyGetterWriter = var1._anyGetterWriter;
        this._objectIdWriter = var1._objectIdWriter;
        this._propertyFilterId = var1._propertyFilterId;
    }

    public abstract BeanSerializerBase withObjectIdWriter(ObjectIdWriter objectIdWriter);

    protected abstract BeanSerializerBase withIgnorals(String[] strings);

    protected abstract BeanSerializerBase asArraySerializer();

    public BeanSerializerBase(BeanSerializerBase var1) {
        this(var1, var1._props, var1._filteredProps);
    }

    public BeanSerializerBase(BeanSerializerBase var1, NameTransformer var2) {
        this(var1, rename(var1._props, var2), rename(var1._filteredProps, var2));
    }

    private static final BeanPropertyWriter[] rename(BeanPropertyWriter[] var0, NameTransformer var1) {
        if (var0 != null && var0.length != 0 && var1 != null && var1 != NameTransformer.NOP) {
            int var2 = var0.length;
            BeanPropertyWriter[] var3 = new BeanPropertyWriter[var2];

            for (int var4 = 0; var4 < var2; var4++) {
                BeanPropertyWriter var5 = var0[var4];
                if (var5 != null) {
                    var3[var4] = var5.rename(var1);
                }
            }

            return var3;
        } else {
            return var0;
        }
    }

    @Override
    public void resolve(SerializerProvider var1) {
        int var2 = this._filteredProps == null ? 0 : this._filteredProps.length;
        int var3 = 0;

        for (int var4 = this._props.length; var3 < var4; var3++) {
            BeanPropertyWriter var5 = this._props[var3];
            if (!var5.willSuppressNulls() && !var5.hasNullSerializer()) {
                JsonSerializer var6 = var1.findNullValueSerializer(var5);
                if (var6 != null) {
                    var5.assignNullSerializer(var6);
                    if (var3 < var2) {
                        BeanPropertyWriter var7 = this._filteredProps[var3];
                        if (var7 != null) {
                            var7.assignNullSerializer(var6);
                        }
                    }
                }
            }

            if (!var5.hasSerializer()) {
                JavaType var10 = var5.getSerializationType();
                if (var10 == null) {
                    var10 = var1.constructType(var5.getGenericPropertyType());
                    if (!var10.isFinal()) {
                        if (var10.isContainerType() || var10.containedTypeCount() > 0) {
                            var5.setNonTrivialBaseType(var10);
                        }
                        continue;
                    }
                }

                JsonSerializer var11 = var1.findValueSerializer(var10, var5);
                if (var10.isContainerType()) {
                    TypeSerializer var8 = (TypeSerializer)var10.getContentType().getTypeHandler();
                    if (var8 != null && var11 instanceof ContainerSerializer) {
                        ContainerSerializer var9 = ((ContainerSerializer)var11).withValueTypeSerializer(var8);
                        var11 = var9;
                    }
                }

                var5.assignSerializer(var11);
                if (var3 < var2) {
                    BeanPropertyWriter var12 = this._filteredProps[var3];
                    if (var12 != null) {
                        var12.assignSerializer(var11);
                    }
                }
            }
        }

        if (this._anyGetterWriter != null) {
            this._anyGetterWriter.resolve(var1);
        }
    }

    @Override
    public JsonSerializer createContextual(SerializerProvider var1, BeanProperty var2) {
        ObjectIdWriter var3 = this._objectIdWriter;
        String[] var4 = null;
        AnnotationIntrospector var5 = var1.getAnnotationIntrospector();
        AnnotatedMember var6 = var2 != null && var5 != null ? var2.getMember() : null;
        if (var2 != null && var5 != null) {
            var4 = var5.findPropertiesToIgnore(var6);
            ObjectIdInfo var7 = var5.findObjectIdInfo(var6);
            if (var7 != null) {
                Class var9 = var7.getGeneratorType();
                JavaType var10 = var1.constructType(var9);
                JavaType var11 = var1.getTypeFactory().findTypeParameters(var10, ObjectIdGenerator.class)[0];
                if (var9 == ObjectIdGenerators$PropertyGenerator.class) {
                    String var12 = var7.getPropertyName();
                    BeanPropertyWriter var13 = null;
                    int var14 = 0;
                    int var15 = this._props.length;

                    while (true) {
                        if (var14 == var15) {
                            throw new IllegalArgumentException(
                                "Invalid Object Id definition for " + this._handledType.getName() + ": can not find property with name '" + var12 + "'"
                            );
                        }

                        BeanPropertyWriter var16 = this._props[var14];
                        if (var12.equals(var16.getName())) {
                            var13 = var16;
                            if (var14 > 0) {
                                System.arraycopy(this._props, 0, this._props, 1, var14);
                                this._props[0] = var13;
                                if (this._filteredProps != null) {
                                    BeanPropertyWriter var17 = this._filteredProps[var14];
                                    System.arraycopy(this._filteredProps, 0, this._filteredProps, 1, var14);
                                    this._filteredProps[0] = var17;
                                }
                            }

                            var11 = var13.getType();
                            PropertyBasedObjectIdGenerator var8 = new PropertyBasedObjectIdGenerator(var7, var13);
                            var3 = ObjectIdWriter.construct(var11, null, var8);
                            break;
                        }

                        var14++;
                    }
                } else {
                    ObjectIdGenerator var20 = var1.objectIdGeneratorInstance(var6, var7);
                    var3 = ObjectIdWriter.construct(var11, var7.getPropertyName(), var20);
                }
            }
        }

        BeanSerializerBase var19 = this;
        if (var3 != null) {
            JsonSerializer var21 = var1.findValueSerializer(var3.idType, var2);
            var3 = var3.withSerializer(var21);
            if (var3 != this._objectIdWriter) {
                var19 = var19.withObjectIdWriter(var3);
            }
        }

        if (var4 != null && var4.length != 0) {
            var19 = var19.withIgnorals(var4);
        }

        if (var6 != null) {
            JsonFormat$Value var22 = var5.findFormat(var6);
            if (var22 != null && var22.getShape() == JsonFormat$Shape.ARRAY) {
                var19 = var19.asArraySerializer();
            }
        }

        return var19;
    }

    @Override
    public boolean usesObjectId() {
        return this._objectIdWriter != null;
    }

    @Override
    public abstract void serialize(Object object, JsonGenerator jsonGenerator, SerializerProvider serializerProvider);

    @Override
    public void serializeWithType(Object var1, JsonGenerator var2, SerializerProvider var3, TypeSerializer var4) {
        if (this._objectIdWriter != null) {
            this._serializeWithObjectId(var1, var2, var3, var4);
        } else {
            String var5 = this._typeId == null ? null : this._customTypeId(var1);
            if (var5 == null) {
                var4.writeTypePrefixForObject(var1, var2);
            } else {
                var4.writeCustomTypePrefixForObject(var1, var2, var5);
            }

            if (this._propertyFilterId != null) {
                this.serializeFieldsFiltered(var1, var2, var3);
            } else {
                this.serializeFields(var1, var2, var3);
            }

            if (var5 == null) {
                var4.writeTypeSuffixForObject(var1, var2);
            } else {
                var4.writeCustomTypeSuffixForObject(var1, var2, var5);
            }
        }
    }

    private final void _serializeWithObjectId(Object var1, JsonGenerator var2, SerializerProvider var3, TypeSerializer var4) {
        ObjectIdWriter var5 = this._objectIdWriter;
        WritableObjectId var6 = var3.findObjectId(var1, var5.generator);
        Object var7 = var6.id;
        if (var7 != null) {
            var6.serializer.serialize(var7, var2, var3);
        } else {
            var6.serializer = var5.serializer;
            var6.id = var7 = var6.generator.generateId(var1);
            String var8 = this._typeId == null ? null : this._customTypeId(var1);
            if (var8 == null) {
                var4.writeTypePrefixForObject(var1, var2);
            } else {
                var4.writeCustomTypePrefixForObject(var1, var2, var8);
            }

            SerializedString var9 = var5.propertyName;
            if (var9 != null) {
                var2.writeFieldName(var9);
                var5.serializer.serialize(var7, var2, var3);
            }

            if (this._propertyFilterId != null) {
                this.serializeFieldsFiltered(var1, var2, var3);
            } else {
                this.serializeFields(var1, var2, var3);
            }

            if (var8 == null) {
                var4.writeTypeSuffixForObject(var1, var2);
            } else {
                var4.writeCustomTypeSuffixForObject(var1, var2, var8);
            }
        }
    }

    private final String _customTypeId(Object var1) {
        Object var2 = this._typeId.getValue(var1);
        if (var2 == null) {
            return "";
        } else {
            return var2 instanceof String ? (String)var2 : var2.toString();
        }
    }

    protected void serializeFields(Object var1, JsonGenerator var2, SerializerProvider var3) {
        BeanPropertyWriter[] var4;
        if (this._filteredProps != null && var3.getSerializationView() != null) {
            var4 = this._filteredProps;
        } else {
            var4 = this._props;
        }

        int var5 = 0;

        try {
            for (int var6 = var4.length; var5 < var6; var5++) {
                BeanPropertyWriter var12 = var4[var5];
                if (var12 != null) {
                    var12.serializeAsField(var1, var2, var3);
                }
            }

            if (this._anyGetterWriter != null) {
                this._anyGetterWriter.getAndSerialize(var1, var2, var3);
            }
        } catch (Exception var9) {
            String var11 = var5 == var4.length ? "[anySetter]" : var4[var5].getName();
            this.wrapAndThrow(var3, var9, var1, var11);
        } catch (StackOverflowError var10) {
            JsonMappingException var7 = new JsonMappingException("Infinite recursion (StackOverflowError)");
            String var8 = var5 == var4.length ? "[anySetter]" : var4[var5].getName();
            var7.prependPath(new JsonMappingException$Reference(var1, var8));
            throw var7;
        }
    }

    protected void serializeFieldsFiltered(Object var1, JsonGenerator var2, SerializerProvider var3) {
        BeanPropertyWriter[] var4;
        if (this._filteredProps != null && var3.getSerializationView() != null) {
            var4 = this._filteredProps;
        } else {
            var4 = this._props;
        }

        BeanPropertyFilter var5 = this.findFilter(var3);
        if (var5 == null) {
            this.serializeFields(var1, var2, var3);
        } else {
            int var6 = 0;

            try {
                for (int var7 = var4.length; var6 < var7; var6++) {
                    BeanPropertyWriter var13 = var4[var6];
                    if (var13 != null) {
                        var5.serializeAsField(var1, var2, var3, var13);
                    }
                }

                if (this._anyGetterWriter != null) {
                    this._anyGetterWriter.getAndSerialize(var1, var2, var3);
                }
            } catch (Exception var10) {
                String var12 = var6 == var4.length ? "[anySetter]" : var4[var6].getName();
                this.wrapAndThrow(var3, var10, var1, var12);
            } catch (StackOverflowError var11) {
                JsonMappingException var8 = new JsonMappingException("Infinite recursion (StackOverflowError)");
                String var9 = var6 == var4.length ? "[anySetter]" : var4[var6].getName();
                var8.prependPath(new JsonMappingException$Reference(var1, var9));
                throw var8;
            }
        }
    }

    protected BeanPropertyFilter findFilter(SerializerProvider var1) {
        Object var2 = this._propertyFilterId;
        FilterProvider var3 = var1.getFilterProvider();
        if (var3 == null) {
            throw new JsonMappingException("Can not resolve BeanPropertyFilter with id '" + var2 + "'; no FilterProvider configured");
        } else {
            return var3.findFilter(var2);
        }
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        ObjectNode var3 = this.createSchemaNode("object", true);
        JsonSerializableSchema var4 = this._handledType.getAnnotation(JsonSerializableSchema.class);
        if (var4 != null) {
            String var5 = var4.id();
            if (var5 != null && var5.length() > 0) {
                var3.put("id", var5);
            }
        }

        ObjectNode var12 = var3.objectNode();

        for (int var6 = 0; var6 < this._props.length; var6++) {
            BeanPropertyWriter var7 = this._props[var6];
            JavaType var8 = var7.getSerializationType();
            Type var9 = var8 == null ? var7.getGenericPropertyType() : var8.getRawClass();
            JsonSerializer var10 = var7.getSerializer();
            if (var10 == null) {
                Class var11 = var7.getRawSerializationType();
                if (var11 == null) {
                    var11 = var7.getPropertyType();
                }

                var10 = var1.findValueSerializer(var11, var7);
            }

            JsonNode var13 = var10 instanceof SchemaAware ? ((SchemaAware)var10).getSchema(var1, var9) : JsonSchema.getDefaultSchemaNode();
            var12.put(var7.getName(), var13);
        }

        var3.put("properties", var12);
        return var3;
    }
}

