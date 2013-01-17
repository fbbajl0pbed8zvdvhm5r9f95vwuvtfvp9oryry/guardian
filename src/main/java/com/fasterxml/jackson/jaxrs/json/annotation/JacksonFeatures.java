package com.fasterxml.jackson.jaxrs.json.annotation;

import com.fasterxml.jackson.annotation.JacksonAnnotation;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Target({ElementType.ANNOTATION_TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotation
@Environment(EnvType.CLIENT)
public @interface JacksonFeatures {
    DeserializationFeature[] deserializationEnable() default {};

    DeserializationFeature[] deserializationDisable() default {};

    SerializationFeature[] serializationEnable() default {};

    SerializationFeature[] serializationDisable() default {};
}

