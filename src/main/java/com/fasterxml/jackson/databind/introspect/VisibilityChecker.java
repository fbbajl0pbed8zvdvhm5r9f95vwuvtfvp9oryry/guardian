package com.fasterxml.jackson.databind.introspect;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonAutoDetect$Visibility;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface VisibilityChecker<T extends VisibilityChecker<T>> {
    T with(JsonAutoDetect jsonAutoDetect);

    T with(JsonAutoDetect$Visibility visibility);

    T withVisibility(PropertyAccessor propertyAccessor, JsonAutoDetect$Visibility visibility);

    T withGetterVisibility(JsonAutoDetect$Visibility visibility);

    T withIsGetterVisibility(JsonAutoDetect$Visibility visibility);

    T withSetterVisibility(JsonAutoDetect$Visibility visibility);

    T withCreatorVisibility(JsonAutoDetect$Visibility visibility);

    T withFieldVisibility(JsonAutoDetect$Visibility visibility);

    boolean isGetterVisible(Method method);

    boolean isGetterVisible(AnnotatedMethod annotatedMethod);

    boolean isIsGetterVisible(Method method);

    boolean isIsGetterVisible(AnnotatedMethod annotatedMethod);

    boolean isSetterVisible(Method method);

    boolean isSetterVisible(AnnotatedMethod annotatedMethod);

    boolean isCreatorVisible(Member member);

    boolean isCreatorVisible(AnnotatedMember annotatedMember);

    boolean isFieldVisible(Field field);

    boolean isFieldVisible(AnnotatedField annotatedField);
}

