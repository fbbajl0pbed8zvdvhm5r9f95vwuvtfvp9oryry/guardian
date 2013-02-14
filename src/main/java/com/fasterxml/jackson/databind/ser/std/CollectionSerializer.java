package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.ContainerSerializer;
import com.fasterxml.jackson.databind.ser.impl.PropertySerializerMap;
import java.util.Collection;
import java.util.Iterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class CollectionSerializer extends AsArraySerializerBase<Collection<?>> {
    public CollectionSerializer(JavaType var1, boolean var2, TypeSerializer var3, BeanProperty var4, JsonSerializer<Object> var5) {
        super(Collection.class, var1, var2, var3, var4, var5);
    }

    public CollectionSerializer(CollectionSerializer var1, BeanProperty var2, TypeSerializer var3, JsonSerializer<?> var4) {
        super(var1, var2, var3, var4);
    }

    @Override
    public ContainerSerializer<?> _withValueTypeSerializer(TypeSerializer var1) {
        return new CollectionSerializer(this._elementType, this._staticTyping, var1, this._property, this._elementSerializer);
    }

    public CollectionSerializer withResolved(BeanProperty var1, TypeSerializer var2, JsonSerializer<?> var3) {
        return new CollectionSerializer(this, var1, var2, var3);
    }

    public boolean isEmpty(Collection<?> var1) {
        return var1 == null || var1.isEmpty();
    }

    public boolean hasSingleElement(Collection<?> var1) {
        Iterator var2 = var1.iterator();
        if (!var2.hasNext()) {
            return false;
        }

        var2.next();
        return !var2.hasNext();
    }

    public void serializeContents(Collection<?> var1, JsonGenerator var2, SerializerProvider var3) {
        if (this._elementSerializer != null) {
            this.serializeContentsUsing(var1, var2, var3, this._elementSerializer);
        } else {
            Iterator var4 = var1.iterator();
            if (var4.hasNext()) {
                PropertySerializerMap var5 = this._dynamicSerializers;
                TypeSerializer var6 = this._valueTypeSerializer;
                int var7 = 0;

                try {
                    do {
                        Object var8 = var4.next();
                        if (var8 == null) {
                            var3.defaultSerializeNull(var2);
                        } else {
                            Class var9 = var8.getClass();
                            JsonSerializer var10 = var5.serializerFor(var9);
                            if (var10 == null) {
                                if (this._elementType.hasGenericTypes()) {
                                    var10 = this._findAndAddDynamic(var5, var3.constructSpecializedType(this._elementType, var9), var3);
                                } else {
                                    var10 = this._findAndAddDynamic(var5, var9, var3);
                                }

                                var5 = this._dynamicSerializers;
                            }

                            if (var6 == null) {
                                var10.serialize(var8, var2, var3);
                            } else {
                                var10.serializeWithType(var8, var2, var3, var6);
                            }
                        }

                        var7++;
                    } while (var4.hasNext());
                } catch (Exception var11) {
                    this.wrapAndThrow(var3, var11, var1, var7);
                }
            }
        }
    }

    public void serializeContentsUsing(Collection<?> var1, JsonGenerator var2, SerializerProvider var3, JsonSerializer<Object> var4) {
        Iterator var5 = var1.iterator();
        if (var5.hasNext()) {
            TypeSerializer var6 = this._valueTypeSerializer;
            int var7 = 0;

            do {
                Object var8 = var5.next();

                try {
                    if (var8 == null) {
                        var3.defaultSerializeNull(var2);
                    } else if (var6 == null) {
                        var4.serialize(var8, var2, var3);
                    } else {
                        var4.serializeWithType(var8, var2, var3, var6);
                    }

                    var7++;
                } catch (Exception var10) {
                    this.wrapAndThrow(var3, var10, var1, var7);
                }
            } while (var5.hasNext());
        }
    }
}

