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
public interface VisibilityChecker {
    VisibilityChecker with(JsonAutoDetect jsonAutoDetect);

    VisibilityChecker with(JsonAutoDetect$Visibility visibility);

    VisibilityChecker withVisibility(PropertyAccessor propertyAccessor, JsonAutoDetect$Visibility visibility);

    VisibilityChecker withGetterVisibility(JsonAutoDetect$Visibility visibility);

    VisibilityChecker withIsGetterVisibility(JsonAutoDetect$Visibility visibility);

    VisibilityChecker withSetterVisibility(JsonAutoDetect$Visibility visibility);

    VisibilityChecker withCreatorVisibility(JsonAutoDetect$Visibility visibility);

    VisibilityChecker withFieldVisibility(JsonAutoDetect$Visibility visibility);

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

