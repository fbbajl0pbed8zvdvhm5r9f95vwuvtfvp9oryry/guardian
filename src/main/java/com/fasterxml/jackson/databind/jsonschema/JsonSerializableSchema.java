package com.fasterxml.jackson.databind.jsonschema;

import com.fasterxml.jackson.annotation.JacksonAnnotation;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotation
@Environment(EnvType.CLIENT)
public @interface JsonSerializableSchema {
    String NO_VALUE = "##irrelevant";

    String id() default "";

    String schemaType() default "any";

    String schemaObjectPropertiesDefinition() default "##irrelevant";

    String schemaItemDefinition() default "##irrelevant";
}

