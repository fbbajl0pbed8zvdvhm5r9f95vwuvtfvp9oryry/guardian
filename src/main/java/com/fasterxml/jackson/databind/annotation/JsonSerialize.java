package com.fasterxml.jackson.databind.annotation;

import com.fasterxml.jackson.annotation.JacksonAnnotation;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.JsonSerializer$None;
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
public @interface JsonSerialize {
    Class<? extends JsonSerializer<?>> using() default JsonSerializer$None.class;

    Class<? extends JsonSerializer<?>> contentUsing() default JsonSerializer$None.class;

    Class<? extends JsonSerializer<?>> keyUsing() default JsonSerializer$None.class;

    Class<?> as() default NoClass.class;

    Class<?> keyAs() default NoClass.class;

    Class<?> contentAs() default NoClass.class;

    JsonSerialize$Typing typing() default JsonSerialize$Typing.DYNAMIC;

    @Deprecated
    JsonSerialize$Inclusion include() default JsonSerialize$Inclusion.ALWAYS;
}

