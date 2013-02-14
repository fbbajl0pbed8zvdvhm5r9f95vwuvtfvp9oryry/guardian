package com.fasterxml.jackson.annotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public @interface JsonSubTypes$Type {
    Class<?> value();

    String name() default "";
}

