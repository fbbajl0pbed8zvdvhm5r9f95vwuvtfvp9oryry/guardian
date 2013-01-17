package com.fasterxml.jackson.databind.jsontype;

import com.fasterxml.jackson.annotation.JsonTypeInfo$As;
import com.fasterxml.jackson.annotation.JsonTypeInfo$Id;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.SerializationConfig;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface TypeResolverBuilder {
    Class getDefaultImpl();

    TypeSerializer buildTypeSerializer(SerializationConfig serializationConfig, JavaType javaType, Collection collection);

    TypeDeserializer buildTypeDeserializer(DeserializationConfig deserializationConfig, JavaType javaType, Collection collection);

    TypeResolverBuilder init(JsonTypeInfo$Id id, TypeIdResolver typeIdResolver);

    TypeResolverBuilder inclusion(JsonTypeInfo$As as);

    TypeResolverBuilder typeProperty(String string);

    TypeResolverBuilder defaultImpl(Class class_);

    TypeResolverBuilder typeIdVisibility(boolean bl);
}

