package com.fasterxml.jackson.databind.introspect;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.SerializationConfig;
import com.fasterxml.jackson.databind.cfg.MapperConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class ClassIntrospector {
    protected ClassIntrospector() {
    }

    public abstract BeanDescription forSerialization(SerializationConfig serializationConfig, JavaType javaType, ClassIntrospector$MixInResolver mixInResolver);

    public abstract BeanDescription forDeserialization(
        DeserializationConfig deserializationConfig, JavaType javaType, ClassIntrospector$MixInResolver mixInResolver
    );

    public abstract BeanDescription forDeserializationWithBuilder(
        DeserializationConfig deserializationConfig, JavaType javaType, ClassIntrospector$MixInResolver mixInResolver
    );

    public abstract BeanDescription forCreation(DeserializationConfig deserializationConfig, JavaType javaType, ClassIntrospector$MixInResolver mixInResolver);

    public abstract BeanDescription forClassAnnotations(MapperConfig<?> mapperConfig, JavaType javaType, ClassIntrospector$MixInResolver mixInResolver);

    public abstract BeanDescription forDirectClassAnnotations(MapperConfig<?> mapperConfig, JavaType javaType, ClassIntrospector$MixInResolver mixInResolver);
}

