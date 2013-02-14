package com.fasterxml.jackson.databind;

import com.fasterxml.jackson.annotation.JsonFormat$Value;
import com.fasterxml.jackson.annotation.JsonInclude$Include;
import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder$Value;
import com.fasterxml.jackson.databind.annotation.JsonSerialize$Typing;
import com.fasterxml.jackson.databind.annotation.NoClass;
import com.fasterxml.jackson.databind.cfg.MapperConfig;
import com.fasterxml.jackson.databind.introspect.Annotated;
import com.fasterxml.jackson.databind.introspect.AnnotatedClass;
import com.fasterxml.jackson.databind.introspect.AnnotatedField;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import com.fasterxml.jackson.databind.introspect.AnnotatedParameter;
import com.fasterxml.jackson.databind.introspect.ObjectIdInfo;
import com.fasterxml.jackson.databind.introspect.VisibilityChecker;
import com.fasterxml.jackson.databind.jsontype.NamedType;
import com.fasterxml.jackson.databind.jsontype.TypeResolverBuilder;
import com.fasterxml.jackson.databind.util.NameTransformer;
import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class AnnotationIntrospector$Pair extends AnnotationIntrospector {
    protected final AnnotationIntrospector _primary;
    protected final AnnotationIntrospector _secondary;

    public AnnotationIntrospector$Pair(AnnotationIntrospector var1, AnnotationIntrospector var2) {
        this._primary = var1;
        this._secondary = var2;
    }

    @Override
    public Version version() {
        return this._primary.version();
    }

    public static AnnotationIntrospector create(AnnotationIntrospector var0, AnnotationIntrospector var1) {
        if (var0 == null) {
            return var1;
        } else {
            return var1 == null ? var0 : new AnnotationIntrospector$Pair(var0, var1);
        }
    }

    @Override
    public Collection<AnnotationIntrospector> allIntrospectors() {
        return this.allIntrospectors(new ArrayList<>());
    }

    @Override
    public Collection<AnnotationIntrospector> allIntrospectors(Collection<AnnotationIntrospector> var1) {
        this._primary.allIntrospectors(var1);
        this._secondary.allIntrospectors(var1);
        return var1;
    }

    @Override
    public boolean isHandled(Annotation var1) {
        return this._primary.isHandled(var1) || this._secondary.isHandled(var1);
    }

    @Override
    public boolean isAnnotationBundle(Annotation var1) {
        return this._primary.isAnnotationBundle(var1) || this._secondary.isAnnotationBundle(var1);
    }

    @Override
    public String findRootName(AnnotatedClass var1) {
        String var2 = this._primary.findRootName(var1);
        if (var2 == null) {
            return this._secondary.findRootName(var1);
        }

        if (var2.length() > 0) {
            return var2;
        }

        String var3 = this._secondary.findRootName(var1);
        return var3 == null ? var2 : var3;
    }

    @Override
    public String[] findPropertiesToIgnore(Annotated var1) {
        String[] var2 = this._primary.findPropertiesToIgnore(var1);
        if (var2 == null) {
            var2 = this._secondary.findPropertiesToIgnore(var1);
        }

        return var2;
    }

    @Override
    public Boolean findIgnoreUnknownProperties(AnnotatedClass var1) {
        Boolean var2 = this._primary.findIgnoreUnknownProperties(var1);
        if (var2 == null) {
            var2 = this._secondary.findIgnoreUnknownProperties(var1);
        }

        return var2;
    }

    @Override
    public Boolean isIgnorableType(AnnotatedClass var1) {
        Boolean var2 = this._primary.isIgnorableType(var1);
        if (var2 == null) {
            var2 = this._secondary.isIgnorableType(var1);
        }

        return var2;
    }

    @Override
    public Object findFilterId(AnnotatedClass var1) {
        Object var2 = this._primary.findFilterId(var1);
        if (var2 == null) {
            var2 = this._secondary.findFilterId(var1);
        }

        return var2;
    }

    @Override
    public VisibilityChecker<?> findAutoDetectVisibility(AnnotatedClass var1, VisibilityChecker<?> var2) {
        var2 = this._secondary.findAutoDetectVisibility(var1, var2);
        return this._primary.findAutoDetectVisibility(var1, var2);
    }

    @Override
    public TypeResolverBuilder<?> findTypeResolver(MapperConfig<?> var1, AnnotatedClass var2, JavaType var3) {
        TypeResolverBuilder var4 = this._primary.findTypeResolver(var1, var2, var3);
        if (var4 == null) {
            var4 = this._secondary.findTypeResolver(var1, var2, var3);
        }

        return var4;
    }

    @Override
    public TypeResolverBuilder<?> findPropertyTypeResolver(MapperConfig<?> var1, AnnotatedMember var2, JavaType var3) {
        TypeResolverBuilder var4 = this._primary.findPropertyTypeResolver(var1, var2, var3);
        if (var4 == null) {
            var4 = this._secondary.findPropertyTypeResolver(var1, var2, var3);
        }

        return var4;
    }

    @Override
    public TypeResolverBuilder<?> findPropertyContentTypeResolver(MapperConfig<?> var1, AnnotatedMember var2, JavaType var3) {
        TypeResolverBuilder var4 = this._primary.findPropertyContentTypeResolver(var1, var2, var3);
        if (var4 == null) {
            var4 = this._secondary.findPropertyContentTypeResolver(var1, var2, var3);
        }

        return var4;
    }

    @Override
    public List<NamedType> findSubtypes(Annotated var1) {
        List var2 = this._primary.findSubtypes(var1);
        List var3 = this._secondary.findSubtypes(var1);
        if (var2 == null || var2.isEmpty()) {
            return var3;
        } else if (var3 != null && !var3.isEmpty()) {
            ArrayList var4 = new ArrayList(var2.size() + var3.size());
            var4.addAll(var2);
            var4.addAll(var3);
            return var4;
        } else {
            return var2;
        }
    }

    @Override
    public String findTypeName(AnnotatedClass var1) {
        String var2 = this._primary.findTypeName(var1);
        if (var2 == null || var2.length() == 0) {
            var2 = this._secondary.findTypeName(var1);
        }

        return var2;
    }

    @Override
    public AnnotationIntrospector$ReferenceProperty findReferenceType(AnnotatedMember var1) {
        AnnotationIntrospector$ReferenceProperty var2 = this._primary.findReferenceType(var1);
        if (var2 == null) {
            var2 = this._secondary.findReferenceType(var1);
        }

        return var2;
    }

    @Override
    public NameTransformer findUnwrappingNameTransformer(AnnotatedMember var1) {
        NameTransformer var2 = this._primary.findUnwrappingNameTransformer(var1);
        if (var2 == null) {
            var2 = this._secondary.findUnwrappingNameTransformer(var1);
        }

        return var2;
    }

    @Override
    public Object findInjectableValueId(AnnotatedMember var1) {
        Object var2 = this._primary.findInjectableValueId(var1);
        if (var2 == null) {
            var2 = this._secondary.findInjectableValueId(var1);
        }

        return var2;
    }

    @Override
    public boolean hasIgnoreMarker(AnnotatedMember var1) {
        return this._primary.hasIgnoreMarker(var1) || this._secondary.hasIgnoreMarker(var1);
    }

    @Override
    public Boolean hasRequiredMarker(AnnotatedMember var1) {
        Boolean var2 = this._primary.hasRequiredMarker(var1);
        if (var2 == null) {
            var2 = this._secondary.hasRequiredMarker(var1);
        }

        return var2;
    }

    @Override
    public Object findSerializer(Annotated var1) {
        Object var2 = this._primary.findSerializer(var1);
        if (var2 == null) {
            var2 = this._secondary.findSerializer(var1);
        }

        return var2;
    }

    @Override
    public Object findKeySerializer(Annotated var1) {
        Object var2 = this._primary.findKeySerializer(var1);
        if (var2 == null || var2 == JsonSerializer$None.class || var2 == NoClass.class) {
            var2 = this._secondary.findKeySerializer(var1);
        }

        return var2;
    }

    @Override
    public Object findContentSerializer(Annotated var1) {
        Object var2 = this._primary.findContentSerializer(var1);
        if (var2 == null || var2 == JsonSerializer$None.class || var2 == NoClass.class) {
            var2 = this._secondary.findContentSerializer(var1);
        }

        return var2;
    }

    @Override
    public JsonInclude$Include findSerializationInclusion(Annotated var1, JsonInclude$Include var2) {
        var2 = this._secondary.findSerializationInclusion(var1, var2);
        return this._primary.findSerializationInclusion(var1, var2);
    }

    @Override
    public Class<?> findSerializationType(Annotated var1) {
        Class var2 = this._primary.findSerializationType(var1);
        if (var2 == null) {
            var2 = this._secondary.findSerializationType(var1);
        }

        return var2;
    }

    @Override
    public Class<?> findSerializationKeyType(Annotated var1, JavaType var2) {
        Class var3 = this._primary.findSerializationKeyType(var1, var2);
        if (var3 == null) {
            var3 = this._secondary.findSerializationKeyType(var1, var2);
        }

        return var3;
    }

    @Override
    public Class<?> findSerializationContentType(Annotated var1, JavaType var2) {
        Class var3 = this._primary.findSerializationContentType(var1, var2);
        if (var3 == null) {
            var3 = this._secondary.findSerializationContentType(var1, var2);
        }

        return var3;
    }

    @Override
    public JsonSerialize$Typing findSerializationTyping(Annotated var1) {
        JsonSerialize$Typing var2 = this._primary.findSerializationTyping(var1);
        if (var2 == null) {
            var2 = this._secondary.findSerializationTyping(var1);
        }

        return var2;
    }

    @Override
    public Class<?>[] findViews(Annotated var1) {
        Class[] var2 = this._primary.findViews(var1);
        if (var2 == null) {
            var2 = this._secondary.findViews(var1);
        }

        return var2;
    }

    @Override
    public Boolean isTypeId(AnnotatedMember var1) {
        Boolean var2 = this._primary.isTypeId(var1);
        if (var2 == null) {
            var2 = this._secondary.isTypeId(var1);
        }

        return var2;
    }

    @Override
    public ObjectIdInfo findObjectIdInfo(Annotated var1) {
        ObjectIdInfo var2 = this._primary.findObjectIdInfo(var1);
        if (var2 == null) {
            var2 = this._secondary.findObjectIdInfo(var1);
        }

        return var2;
    }

    @Override
    public JsonFormat$Value findFormat(AnnotatedMember var1) {
        JsonFormat$Value var2 = this._primary.findFormat(var1);
        if (var2 == null) {
            var2 = this._secondary.findFormat(var1);
        }

        return var2;
    }

    @Override
    public String[] findSerializationPropertyOrder(AnnotatedClass var1) {
        String[] var2 = this._primary.findSerializationPropertyOrder(var1);
        if (var2 == null) {
            var2 = this._secondary.findSerializationPropertyOrder(var1);
        }

        return var2;
    }

    @Override
    public Boolean findSerializationSortAlphabetically(AnnotatedClass var1) {
        Boolean var2 = this._primary.findSerializationSortAlphabetically(var1);
        if (var2 == null) {
            var2 = this._secondary.findSerializationSortAlphabetically(var1);
        }

        return var2;
    }

    @Override
    public String findSerializationName(AnnotatedMethod var1) {
        String var2 = this._primary.findSerializationName(var1);
        if (var2 == null) {
            var2 = this._secondary.findSerializationName(var1);
        } else if (var2.length() == 0) {
            String var3 = this._secondary.findSerializationName(var1);
            if (var3 != null) {
                var2 = var3;
            }
        }

        return var2;
    }

    @Override
    public boolean hasAsValueAnnotation(AnnotatedMethod var1) {
        return this._primary.hasAsValueAnnotation(var1) || this._secondary.hasAsValueAnnotation(var1);
    }

    @Override
    public String findEnumValue(Enum<?> var1) {
        String var2 = this._primary.findEnumValue(var1);
        if (var2 == null) {
            var2 = this._secondary.findEnumValue(var1);
        }

        return var2;
    }

    @Override
    public String findSerializationName(AnnotatedField var1) {
        String var2 = this._primary.findSerializationName(var1);
        if (var2 == null) {
            var2 = this._secondary.findSerializationName(var1);
        } else if (var2.length() == 0) {
            String var3 = this._secondary.findSerializationName(var1);
            if (var3 != null) {
                var2 = var3;
            }
        }

        return var2;
    }

    @Override
    public Object findDeserializer(Annotated var1) {
        Object var2 = this._primary.findDeserializer(var1);
        if (var2 == null) {
            var2 = this._secondary.findDeserializer(var1);
        }

        return var2;
    }

    @Override
    public Object findKeyDeserializer(Annotated var1) {
        Object var2 = this._primary.findKeyDeserializer(var1);
        if (var2 == null || var2 == KeyDeserializer$None.class || var2 == NoClass.class) {
            var2 = this._secondary.findKeyDeserializer(var1);
        }

        return var2;
    }

    @Override
    public Object findContentDeserializer(Annotated var1) {
        Object var2 = this._primary.findContentDeserializer(var1);
        if (var2 == null || var2 == JsonDeserializer$None.class || var2 == NoClass.class) {
            var2 = this._secondary.findContentDeserializer(var1);
        }

        return var2;
    }

    @Override
    public Class<?> findDeserializationType(Annotated var1, JavaType var2) {
        Class var3 = this._primary.findDeserializationType(var1, var2);
        if (var3 == null) {
            var3 = this._secondary.findDeserializationType(var1, var2);
        }

        return var3;
    }

    @Override
    public Class<?> findDeserializationKeyType(Annotated var1, JavaType var2) {
        Class var3 = this._primary.findDeserializationKeyType(var1, var2);
        if (var3 == null) {
            var3 = this._secondary.findDeserializationKeyType(var1, var2);
        }

        return var3;
    }

    @Override
    public Class<?> findDeserializationContentType(Annotated var1, JavaType var2) {
        Class var3 = this._primary.findDeserializationContentType(var1, var2);
        if (var3 == null) {
            var3 = this._secondary.findDeserializationContentType(var1, var2);
        }

        return var3;
    }

    @Override
    public Object findValueInstantiator(AnnotatedClass var1) {
        Object var2 = this._primary.findValueInstantiator(var1);
        if (var2 == null) {
            var2 = this._secondary.findValueInstantiator(var1);
        }

        return var2;
    }

    @Override
    public Class<?> findPOJOBuilder(AnnotatedClass var1) {
        Class var2 = this._primary.findPOJOBuilder(var1);
        if (var2 == null) {
            var2 = this._secondary.findPOJOBuilder(var1);
        }

        return var2;
    }

    @Override
    public JsonPOJOBuilder$Value findPOJOBuilderConfig(AnnotatedClass var1) {
        JsonPOJOBuilder$Value var2 = this._primary.findPOJOBuilderConfig(var1);
        if (var2 == null) {
            var2 = this._secondary.findPOJOBuilderConfig(var1);
        }

        return var2;
    }

    @Override
    public String findDeserializationName(AnnotatedMethod var1) {
        String var2 = this._primary.findDeserializationName(var1);
        if (var2 == null) {
            var2 = this._secondary.findDeserializationName(var1);
        } else if (var2.length() == 0) {
            String var3 = this._secondary.findDeserializationName(var1);
            if (var3 != null) {
                var2 = var3;
            }
        }

        return var2;
    }

    @Override
    public boolean hasAnySetterAnnotation(AnnotatedMethod var1) {
        return this._primary.hasAnySetterAnnotation(var1) || this._secondary.hasAnySetterAnnotation(var1);
    }

    @Override
    public boolean hasAnyGetterAnnotation(AnnotatedMethod var1) {
        return this._primary.hasAnyGetterAnnotation(var1) || this._secondary.hasAnyGetterAnnotation(var1);
    }

    @Override
    public boolean hasCreatorAnnotation(Annotated var1) {
        return this._primary.hasCreatorAnnotation(var1) || this._secondary.hasCreatorAnnotation(var1);
    }

    @Override
    public String findDeserializationName(AnnotatedField var1) {
        String var2 = this._primary.findDeserializationName(var1);
        if (var2 == null) {
            var2 = this._secondary.findDeserializationName(var1);
        } else if (var2.length() == 0) {
            String var3 = this._secondary.findDeserializationName(var1);
            if (var3 != null) {
                var2 = var3;
            }
        }

        return var2;
    }

    @Override
    public String findDeserializationName(AnnotatedParameter var1) {
        String var2 = this._primary.findDeserializationName(var1);
        if (var2 == null) {
            var2 = this._secondary.findDeserializationName(var1);
        }

        return var2;
    }
}

