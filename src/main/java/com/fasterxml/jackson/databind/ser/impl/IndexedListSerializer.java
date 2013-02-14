package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.ContainerSerializer;
import com.fasterxml.jackson.databind.ser.std.AsArraySerializerBase;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public final class IndexedListSerializer extends AsArraySerializerBase<List<?>> {
    public IndexedListSerializer(JavaType var1, boolean var2, TypeSerializer var3, BeanProperty var4, JsonSerializer<Object> var5) {
        super(List.class, var1, var2, var3, var4, var5);
    }

    public IndexedListSerializer(IndexedListSerializer var1, BeanProperty var2, TypeSerializer var3, JsonSerializer<?> var4) {
        super(var1, var2, var3, var4);
    }

    public IndexedListSerializer withResolved(BeanProperty var1, TypeSerializer var2, JsonSerializer<?> var3) {
        return new IndexedListSerializer(this, var1, var2, var3);
    }

    public boolean isEmpty(List<?> var1) {
        return var1 == null || var1.isEmpty();
    }

    public boolean hasSingleElement(List<?> var1) {
        return var1.size() == 1;
    }

    @Override
    public ContainerSerializer<?> _withValueTypeSerializer(TypeSerializer var1) {
        return new IndexedListSerializer(this._elementType, this._staticTyping, var1, this._property, this._elementSerializer);
    }

    public void serializeContents(List<?> var1, JsonGenerator var2, SerializerProvider var3) {
        if (this._elementSerializer != null) {
            this.serializeContentsUsing(var1, var2, var3, this._elementSerializer);
        } else if (this._valueTypeSerializer != null) {
            this.serializeTypedContents(var1, var2, var3);
        } else {
            int var4 = var1.size();
            if (var4 != 0) {
                int var5 = 0;

                try {
                    PropertySerializerMap var6 = this._dynamicSerializers;

                    while (var5 < var4) {
                        Object var7 = var1.get(var5);
                        if (var7 == null) {
                            var3.defaultSerializeNull(var2);
                        } else {
                            Class var8 = var7.getClass();
                            JsonSerializer var9 = var6.serializerFor(var8);
                            if (var9 == null) {
                                if (this._elementType.hasGenericTypes()) {
                                    var9 = this._findAndAddDynamic(var6, var3.constructSpecializedType(this._elementType, var8), var3);
                                } else {
                                    var9 = this._findAndAddDynamic(var6, var8, var3);
                                }

                                var6 = this._dynamicSerializers;
                            }

                            var9.serialize(var7, var2, var3);
                        }

                        var5++;
                    }
                } catch (Exception var10) {
                    this.wrapAndThrow(var3, var10, var1, var5);
                }
            }
        }
    }

    public void serializeContentsUsing(List<?> var1, JsonGenerator var2, SerializerProvider var3, JsonSerializer<Object> var4) {
        int var5 = var1.size();
        if (var5 != 0) {
            TypeSerializer var6 = this._valueTypeSerializer;

            for (int var7 = 0; var7 < var5; var7++) {
                Object var8 = var1.get(var7);

                try {
                    if (var8 == null) {
                        var3.defaultSerializeNull(var2);
                    } else if (var6 == null) {
                        var4.serialize(var8, var2, var3);
                    } else {
                        var4.serializeWithType(var8, var2, var3, var6);
                    }
                } catch (Exception var10) {
                    this.wrapAndThrow(var3, var10, var1, var7);
                }
            }
        }
    }

    public void serializeTypedContents(List<?> var1, JsonGenerator var2, SerializerProvider var3) {
        int var4 = var1.size();
        if (var4 != 0) {
            int var5 = 0;

            try {
                TypeSerializer var6 = this._valueTypeSerializer;
                PropertySerializerMap var7 = this._dynamicSerializers;

                while (var5 < var4) {
                    Object var8 = var1.get(var5);
                    if (var8 == null) {
                        var3.defaultSerializeNull(var2);
                    } else {
                        Class var9 = var8.getClass();
                        JsonSerializer var10 = var7.serializerFor(var9);
                        if (var10 == null) {
                            if (this._elementType.hasGenericTypes()) {
                                var10 = this._findAndAddDynamic(var7, var3.constructSpecializedType(this._elementType, var9), var3);
                            } else {
                                var10 = this._findAndAddDynamic(var7, var9, var3);
                            }

                            var7 = this._dynamicSerializers;
                        }

                        var10.serializeWithType(var8, var2, var3, var6);
                    }

                    var5++;
                }
            } catch (Exception var11) {
                this.wrapAndThrow(var3, var11, var1, var5);
            }
        }
    }
}

