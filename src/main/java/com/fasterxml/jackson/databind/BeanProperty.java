package com.fasterxml.jackson.databind;

import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.util.Named;
import java.lang.annotation.Annotation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface BeanProperty extends Named {
    @Override
    String getName();

    JavaType getType();

    Annotation getAnnotation(Class class_);

    Annotation getContextAnnotation(Class class_);

    AnnotatedMember getMember();
}

