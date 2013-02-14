package com.fasterxml.jackson.databind.annotation;

import com.fasterxml.jackson.annotation.JacksonAnnotation;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonDeserializer$None;
import com.fasterxml.jackson.databind.KeyDeserializer;
import com.fasterxml.jackson.databind.KeyDeserializer$None;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Target({ElementType.ANNOTATION_TYPE, ElementType.METHOD, ElementType.FIELD, ElementType.TYPE, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotation
@Environment(EnvType.CLIENT)
public @interface JsonDeserialize {
    Class<? extends JsonDeserializer<?>> using() default JsonDeserializer$None.class;

    Class<? extends JsonDeserializer<?>> contentUsing() default JsonDeserializer$None.class;

    Class<? extends KeyDeserializer> keyUsing() default KeyDeserializer$None.class;

    Class<?> builder() default NoClass.class;

    Class<?> as() default NoClass.class;

    Class<?> keyAs() default NoClass.class;

    Class<?> contentAs() default NoClass.class;
}

