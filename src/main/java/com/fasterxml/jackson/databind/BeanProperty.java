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

    <A extends Annotation> A getAnnotation(Class<A> class_);

    <A extends Annotation> A getContextAnnotation(Class<A> class_);

    AnnotatedMember getMember();
}

