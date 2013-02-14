package com.fasterxml.jackson.databind;

import com.fasterxml.jackson.annotation.JsonFormat$Value;
import com.fasterxml.jackson.annotation.JsonInclude$Include;
import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.Versioned;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder$Value;
import com.fasterxml.jackson.databind.annotation.JsonSerialize$Typing;
import com.fasterxml.jackson.databind.cfg.MapperConfig;
import com.fasterxml.jackson.databind.introspect.Annotated;
import com.fasterxml.jackson.databind.introspect.AnnotatedClass;
import com.fasterxml.jackson.databind.introspect.AnnotatedField;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import com.fasterxml.jackson.databind.introspect.AnnotatedParameter;
import com.fasterxml.jackson.databind.introspect.NopAnnotationIntrospector;
import com.fasterxml.jackson.databind.introspect.ObjectIdInfo;
import com.fasterxml.jackson.databind.introspect.VisibilityChecker;
import com.fasterxml.jackson.databind.jsontype.NamedType;
import com.fasterxml.jackson.databind.jsontype.TypeResolverBuilder;
import com.fasterxml.jackson.databind.util.NameTransformer;
import java.lang.annotation.Annotation;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class AnnotationIntrospector implements Versioned {
    public static AnnotationIntrospector nopInstance() {
        return NopAnnotationIntrospector.instance;
    }

    public static AnnotationIntrospector pair(AnnotationIntrospector var0, AnnotationIntrospector var1) {
        return new AnnotationIntrospector$Pair(var0, var1);
    }

    public Collection<AnnotationIntrospector> allIntrospectors() {
        return Collections.singletonList(this);
    }

    public Collection<AnnotationIntrospector> allIntrospectors(Collection<AnnotationIntrospector> var1) {
        var1.add(this);
        return var1;
    }

    @Override
    public abstract Version version();

    public boolean isHandled(Annotation var1) {
        return false;
    }

    public boolean isAnnotationBundle(Annotation var1) {
        return false;
    }

    public ObjectIdInfo findObjectIdInfo(Annotated var1) {
        return null;
    }

    public String findRootName(AnnotatedClass var1) {
        return null;
    }

    public String[] findPropertiesToIgnore(Annotated var1) {
        return null;
    }

    public Boolean findIgnoreUnknownProperties(AnnotatedClass var1) {
        return null;
    }

    public Boolean isIgnorableType(AnnotatedClass var1) {
        return null;
    }

    public Object findFilterId(AnnotatedClass var1) {
        return null;
    }

    public VisibilityChecker<?> findAutoDetectVisibility(AnnotatedClass var1, VisibilityChecker<?> var2) {
        return var2;
    }

    public TypeResolverBuilder<?> findTypeResolver(MapperConfig<?> var1, AnnotatedClass var2, JavaType var3) {
        return null;
    }

    public TypeResolverBuilder<?> findPropertyTypeResolver(MapperConfig<?> var1, AnnotatedMember var2, JavaType var3) {
        return null;
    }

    public TypeResolverBuilder<?> findPropertyContentTypeResolver(MapperConfig<?> var1, AnnotatedMember var2, JavaType var3) {
        return null;
    }

    public List<NamedType> findSubtypes(Annotated var1) {
        return null;
    }

    public String findTypeName(AnnotatedClass var1) {
        return null;
    }

    public AnnotationIntrospector$ReferenceProperty findReferenceType(AnnotatedMember var1) {
        return null;
    }

    public NameTransformer findUnwrappingNameTransformer(AnnotatedMember var1) {
        return null;
    }

    public boolean hasIgnoreMarker(AnnotatedMember var1) {
        return false;
    }

    public Object findInjectableValueId(AnnotatedMember var1) {
        return null;
    }

    public Boolean hasRequiredMarker(AnnotatedMember var1) {
        return null;
    }

    public Class<?>[] findViews(Annotated var1) {
        return null;
    }

    public JsonFormat$Value findFormat(AnnotatedMember var1) {
        return null;
    }

    public Boolean isTypeId(AnnotatedMember var1) {
        return null;
    }

    public Object findSerializer(Annotated var1) {
        return null;
    }

    public Object findKeySerializer(Annotated var1) {
        return null;
    }

    public Object findContentSerializer(Annotated var1) {
        return null;
    }

    public JsonInclude$Include findSerializationInclusion(Annotated var1, JsonInclude$Include var2) {
        return var2;
    }

    public Class<?> findSerializationType(Annotated var1) {
        return null;
    }

    public Class<?> findSerializationKeyType(Annotated var1, JavaType var2) {
        return null;
    }

    public Class<?> findSerializationContentType(Annotated var1, JavaType var2) {
        return null;
    }

    public JsonSerialize$Typing findSerializationTyping(Annotated var1) {
        return null;
    }

    public String[] findSerializationPropertyOrder(AnnotatedClass var1) {
        return null;
    }

    public Boolean findSerializationSortAlphabetically(AnnotatedClass var1) {
        return null;
    }

    public String findSerializationName(AnnotatedMethod var1) {
        return null;
    }

    public boolean hasAsValueAnnotation(AnnotatedMethod var1) {
        return false;
    }

    public String findEnumValue(Enum<?> var1) {
        return null;
    }

    public String findSerializationName(AnnotatedField var1) {
        return null;
    }

    public Object findDeserializer(Annotated var1) {
        return null;
    }

    public Object findKeyDeserializer(Annotated var1) {
        return null;
    }

    public Object findContentDeserializer(Annotated var1) {
        return null;
    }

    public Class<?> findDeserializationType(Annotated var1, JavaType var2) {
        return null;
    }

    public Class<?> findDeserializationKeyType(Annotated var1, JavaType var2) {
        return null;
    }

    public Class<?> findDeserializationContentType(Annotated var1, JavaType var2) {
        return null;
    }

    public Object findValueInstantiator(AnnotatedClass var1) {
        return null;
    }

    public Class<?> findPOJOBuilder(AnnotatedClass var1) {
        return null;
    }

    public JsonPOJOBuilder$Value findPOJOBuilderConfig(AnnotatedClass var1) {
        return null;
    }

    public String findDeserializationName(AnnotatedMethod var1) {
        return null;
    }

    public boolean hasAnySetterAnnotation(AnnotatedMethod var1) {
        return false;
    }

    public boolean hasAnyGetterAnnotation(AnnotatedMethod var1) {
        return false;
    }

    public boolean hasCreatorAnnotation(Annotated var1) {
        return false;
    }

    public String findDeserializationName(AnnotatedField var1) {
        return null;
    }

    public String findDeserializationName(AnnotatedParameter var1) {
        return null;
    }
}

