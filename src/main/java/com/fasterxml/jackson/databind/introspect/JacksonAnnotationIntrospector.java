package com.fasterxml.jackson.databind.introspect;

import com.fasterxml.jackson.annotation.JacksonAnnotation;
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFilter;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat$Value;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonIgnoreType;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude$Include;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRawValue;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonSubTypes$Type;
import com.fasterxml.jackson.annotation.JsonTypeId;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeInfo$As;
import com.fasterxml.jackson.annotation.JsonTypeInfo$Id;
import com.fasterxml.jackson.annotation.JsonTypeInfo$None;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.annotation.JsonView;
import com.fasterxml.jackson.annotation.ObjectIdGenerators$None;
import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.AnnotationIntrospector$ReferenceProperty;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer$None;
import com.fasterxml.jackson.databind.JsonSerializer$None;
import com.fasterxml.jackson.databind.KeyDeserializer$None;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder$Value;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize$Inclusion;
import com.fasterxml.jackson.databind.annotation.JsonSerialize$Typing;
import com.fasterxml.jackson.databind.annotation.JsonTypeIdResolver;
import com.fasterxml.jackson.databind.annotation.JsonTypeResolver;
import com.fasterxml.jackson.databind.annotation.JsonValueInstantiator;
import com.fasterxml.jackson.databind.annotation.NoClass;
import com.fasterxml.jackson.databind.cfg.DatabindVersion;
import com.fasterxml.jackson.databind.cfg.MapperConfig;
import com.fasterxml.jackson.databind.jsontype.NamedType;
import com.fasterxml.jackson.databind.jsontype.TypeIdResolver;
import com.fasterxml.jackson.databind.jsontype.TypeResolverBuilder;
import com.fasterxml.jackson.databind.jsontype.impl.StdTypeResolverBuilder;
import com.fasterxml.jackson.databind.ser.std.RawSerializer;
import com.fasterxml.jackson.databind.util.NameTransformer;
import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JacksonAnnotationIntrospector extends AnnotationIntrospector {
    @Override
    public Version version() {
        return DatabindVersion.instance.version();
    }

    @Override
    public boolean isHandled(Annotation var1) {
        Class var2 = var1.annotationType();
        return var2.getAnnotation(JacksonAnnotation.class) != null;
    }

    @Override
    public boolean isAnnotationBundle(Annotation var1) {
        return var1.annotationType().getAnnotation(JacksonAnnotationsInside.class) != null;
    }

    @Override
    public String findEnumValue(Enum var1) {
        return var1.name();
    }

    @Override
    public String findRootName(AnnotatedClass var1) {
        JsonRootName var2 = (JsonRootName)var1.getAnnotation(JsonRootName.class);
        return var2 == null ? null : var2.value();
    }

    @Override
    public String[] findPropertiesToIgnore(Annotated var1) {
        JsonIgnoreProperties var2 = (JsonIgnoreProperties)var1.getAnnotation(JsonIgnoreProperties.class);
        return var2 == null ? null : var2.value();
    }

    @Override
    public Boolean findIgnoreUnknownProperties(AnnotatedClass var1) {
        JsonIgnoreProperties var2 = (JsonIgnoreProperties)var1.getAnnotation(JsonIgnoreProperties.class);
        return var2 == null ? null : var2.ignoreUnknown();
    }

    @Override
    public Boolean isIgnorableType(AnnotatedClass var1) {
        JsonIgnoreType var2 = (JsonIgnoreType)var1.getAnnotation(JsonIgnoreType.class);
        return var2 == null ? null : var2.value();
    }

    @Override
    public Object findFilterId(AnnotatedClass var1) {
        JsonFilter var2 = (JsonFilter)var1.getAnnotation(JsonFilter.class);
        if (var2 != null) {
            String var3 = var2.value();
            if (var3.length() > 0) {
                return var3;
            }
        }

        return null;
    }

    @Override
    public VisibilityChecker findAutoDetectVisibility(AnnotatedClass var1, VisibilityChecker var2) {
        JsonAutoDetect var3 = (JsonAutoDetect)var1.getAnnotation(JsonAutoDetect.class);
        return var3 == null ? var2 : var2.with(var3);
    }

    @Override
    public AnnotationIntrospector$ReferenceProperty findReferenceType(AnnotatedMember var1) {
        JsonManagedReference var2 = (JsonManagedReference)var1.getAnnotation(JsonManagedReference.class);
        if (var2 != null) {
            return AnnotationIntrospector$ReferenceProperty.managed(var2.value());
        }

        JsonBackReference var3 = (JsonBackReference)var1.getAnnotation(JsonBackReference.class);
        return var3 != null ? AnnotationIntrospector$ReferenceProperty.back(var3.value()) : null;
    }

    @Override
    public NameTransformer findUnwrappingNameTransformer(AnnotatedMember var1) {
        JsonUnwrapped var2 = (JsonUnwrapped)var1.getAnnotation(JsonUnwrapped.class);
        if (var2 != null && var2.enabled()) {
            String var3 = var2.prefix();
            String var4 = var2.suffix();
            return NameTransformer.simpleTransformer(var3, var4);
        } else {
            return null;
        }
    }

    @Override
    public boolean hasIgnoreMarker(AnnotatedMember var1) {
        return this._isIgnorable(var1);
    }

    @Override
    public Boolean hasRequiredMarker(AnnotatedMember var1) {
        JsonProperty var2 = (JsonProperty)var1.getAnnotation(JsonProperty.class);
        return var2 != null ? var2.required() : null;
    }

    @Override
    public Object findInjectableValueId(AnnotatedMember var1) {
        JacksonInject var2 = (JacksonInject)var1.getAnnotation(JacksonInject.class);
        if (var2 == null) {
            return null;
        }

        String var3 = var2.value();
        if (var3.length() == 0) {
            if (!(var1 instanceof AnnotatedMethod)) {
                return var1.getRawType().getName();
            }

            AnnotatedMethod var4 = (AnnotatedMethod)var1;
            return var4.getParameterCount() == 0 ? var1.getRawType().getName() : var4.getRawParameterType(0).getName();
        } else {
            return var3;
        }
    }

    @Override
    public TypeResolverBuilder findTypeResolver(MapperConfig var1, AnnotatedClass var2, JavaType var3) {
        return this._findTypeResolver(var1, var2, var3);
    }

    @Override
    public TypeResolverBuilder findPropertyTypeResolver(MapperConfig var1, AnnotatedMember var2, JavaType var3) {
        return var3.isContainerType() ? null : this._findTypeResolver(var1, var2, var3);
    }

    @Override
    public TypeResolverBuilder findPropertyContentTypeResolver(MapperConfig var1, AnnotatedMember var2, JavaType var3) {
        if (!var3.isContainerType()) {
            throw new IllegalArgumentException("Must call method with a container type (got " + var3 + ")");
        } else {
            return this._findTypeResolver(var1, var2, var3);
        }
    }

    @Override
    public List findSubtypes(Annotated var1) {
        JsonSubTypes var2 = (JsonSubTypes)var1.getAnnotation(JsonSubTypes.class);
        if (var2 == null) {
            return null;
        }

        JsonSubTypes$Type[] var3 = var2.value();
        ArrayList var4 = new ArrayList(var3.length);

        for (JsonSubTypes$Type var8 : var3) {
            var4.add(new NamedType(var8.value(), var8.name()));
        }

        return var4;
    }

    @Override
    public String findTypeName(AnnotatedClass var1) {
        JsonTypeName var2 = (JsonTypeName)var1.getAnnotation(JsonTypeName.class);
        return var2 == null ? null : var2.value();
    }

    @Override
    public Object findSerializer(Annotated var1) {
        JsonSerialize var2 = (JsonSerialize)var1.getAnnotation(JsonSerialize.class);
        if (var2 != null) {
            Class var3 = var2.using();
            if (var3 != JsonSerializer$None.class) {
                return var3;
            }
        }

        JsonRawValue var5 = (JsonRawValue)var1.getAnnotation(JsonRawValue.class);
        if (var5 != null && var5.value()) {
            Class var4 = var1.getRawType();
            return new RawSerializer(var4);
        } else {
            return null;
        }
    }

    public Class findKeySerializer(Annotated var1) {
        JsonSerialize var2 = (JsonSerialize)var1.getAnnotation(JsonSerialize.class);
        if (var2 != null) {
            Class var3 = var2.keyUsing();
            if (var3 != JsonSerializer$None.class) {
                return var3;
            }
        }

        return null;
    }

    public Class findContentSerializer(Annotated var1) {
        JsonSerialize var2 = (JsonSerialize)var1.getAnnotation(JsonSerialize.class);
        if (var2 != null) {
            Class var3 = var2.contentUsing();
            if (var3 != JsonSerializer$None.class) {
                return var3;
            }
        }

        return null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public JsonInclude$Include findSerializationInclusion(Annotated var1, JsonInclude$Include var2) {
        JsonInclude var3 = (JsonInclude)var1.getAnnotation(JsonInclude.class);
        if (var3 != null) {
            return var3.value();
        }

        JsonSerialize var4 = (JsonSerialize)var1.getAnnotation(JsonSerialize.class);
        if (var4 != null) {
            JsonSerialize$Inclusion var5 = var4.include();
            switch (var5) {
                case ALWAYS:
                    return JsonInclude$Include.ALWAYS;
                case NON_NULL:
                    return JsonInclude$Include.NON_NULL;
                case NON_DEFAULT:
                    return JsonInclude$Include.NON_DEFAULT;
                case NON_EMPTY:
                    return JsonInclude$Include.NON_EMPTY;
            }
        }

        return var2;
    }

    @Override
    public Class findSerializationType(Annotated var1) {
        JsonSerialize var2 = (JsonSerialize)var1.getAnnotation(JsonSerialize.class);
        if (var2 != null) {
            Class var3 = var2.as();
            if (var3 != NoClass.class) {
                return var3;
            }
        }

        return null;
    }

    @Override
    public Class findSerializationKeyType(Annotated var1, JavaType var2) {
        JsonSerialize var3 = (JsonSerialize)var1.getAnnotation(JsonSerialize.class);
        if (var3 != null) {
            Class var4 = var3.keyAs();
            if (var4 != NoClass.class) {
                return var4;
            }
        }

        return null;
    }

    @Override
    public Class findSerializationContentType(Annotated var1, JavaType var2) {
        JsonSerialize var3 = (JsonSerialize)var1.getAnnotation(JsonSerialize.class);
        if (var3 != null) {
            Class var4 = var3.contentAs();
            if (var4 != NoClass.class) {
                return var4;
            }
        }

        return null;
    }

    @Override
    public JsonSerialize$Typing findSerializationTyping(Annotated var1) {
        JsonSerialize var2 = (JsonSerialize)var1.getAnnotation(JsonSerialize.class);
        return var2 == null ? null : var2.typing();
    }

    @Override
    public Class[] findViews(Annotated var1) {
        JsonView var2 = (JsonView)var1.getAnnotation(JsonView.class);
        return var2 == null ? null : var2.value();
    }

    @Override
    public Boolean isTypeId(AnnotatedMember var1) {
        return var1.hasAnnotation(JsonTypeId.class);
    }

    @Override
    public ObjectIdInfo findObjectIdInfo(Annotated var1) {
        JsonIdentityInfo var2 = (JsonIdentityInfo)var1.getAnnotation(JsonIdentityInfo.class);
        return var2 != null && var2.generator() != ObjectIdGenerators$None.class ? new ObjectIdInfo(var2.property(), var2.scope(), var2.generator()) : null;
    }

    @Override
    public JsonFormat$Value findFormat(AnnotatedMember var1) {
        JsonFormat var2 = (JsonFormat)var1.getAnnotation(JsonFormat.class);
        return var2 == null ? null : new JsonFormat$Value(var2);
    }

    @Override
    public String[] findSerializationPropertyOrder(AnnotatedClass var1) {
        JsonPropertyOrder var2 = (JsonPropertyOrder)var1.getAnnotation(JsonPropertyOrder.class);
        return var2 == null ? null : var2.value();
    }

    @Override
    public Boolean findSerializationSortAlphabetically(AnnotatedClass var1) {
        JsonPropertyOrder var2 = (JsonPropertyOrder)var1.getAnnotation(JsonPropertyOrder.class);
        return var2 == null ? null : var2.alphabetic();
    }

    @Override
    public String findSerializationName(AnnotatedMethod var1) {
        JsonGetter var2 = (JsonGetter)var1.getAnnotation(JsonGetter.class);
        if (var2 != null) {
            return var2.value();
        } else {
            JsonProperty var3 = (JsonProperty)var1.getAnnotation(JsonProperty.class);
            if (var3 != null) {
                return var3.value();
            } else {
                return !var1.hasAnnotation(JsonSerialize.class) && !var1.hasAnnotation(JsonView.class) ? null : "";
            }
        }
    }

    @Override
    public boolean hasAsValueAnnotation(AnnotatedMethod var1) {
        JsonValue var2 = (JsonValue)var1.getAnnotation(JsonValue.class);
        return var2 != null && var2.value();
    }

    @Override
    public String findSerializationName(AnnotatedField var1) {
        JsonProperty var2 = (JsonProperty)var1.getAnnotation(JsonProperty.class);
        if (var2 != null) {
            return var2.value();
        } else {
            return !var1.hasAnnotation(JsonSerialize.class) && !var1.hasAnnotation(JsonView.class) ? null : "";
        }
    }

    public Class findDeserializer(Annotated var1) {
        JsonDeserialize var2 = (JsonDeserialize)var1.getAnnotation(JsonDeserialize.class);
        if (var2 != null) {
            Class var3 = var2.using();
            if (var3 != JsonDeserializer$None.class) {
                return var3;
            }
        }

        return null;
    }

    public Class findKeyDeserializer(Annotated var1) {
        JsonDeserialize var2 = (JsonDeserialize)var1.getAnnotation(JsonDeserialize.class);
        if (var2 != null) {
            Class var3 = var2.keyUsing();
            if (var3 != KeyDeserializer$None.class) {
                return var3;
            }
        }

        return null;
    }

    public Class findContentDeserializer(Annotated var1) {
        JsonDeserialize var2 = (JsonDeserialize)var1.getAnnotation(JsonDeserialize.class);
        if (var2 != null) {
            Class var3 = var2.contentUsing();
            if (var3 != JsonDeserializer$None.class) {
                return var3;
            }
        }

        return null;
    }

    @Override
    public Class findDeserializationType(Annotated var1, JavaType var2) {
        JsonDeserialize var3 = (JsonDeserialize)var1.getAnnotation(JsonDeserialize.class);
        if (var3 != null) {
            Class var4 = var3.as();
            if (var4 != NoClass.class) {
                return var4;
            }
        }

        return null;
    }

    @Override
    public Class findDeserializationKeyType(Annotated var1, JavaType var2) {
        JsonDeserialize var3 = (JsonDeserialize)var1.getAnnotation(JsonDeserialize.class);
        if (var3 != null) {
            Class var4 = var3.keyAs();
            if (var4 != NoClass.class) {
                return var4;
            }
        }

        return null;
    }

    @Override
    public Class findDeserializationContentType(Annotated var1, JavaType var2) {
        JsonDeserialize var3 = (JsonDeserialize)var1.getAnnotation(JsonDeserialize.class);
        if (var3 != null) {
            Class var4 = var3.contentAs();
            if (var4 != NoClass.class) {
                return var4;
            }
        }

        return null;
    }

    @Override
    public Object findValueInstantiator(AnnotatedClass var1) {
        JsonValueInstantiator var2 = (JsonValueInstantiator)var1.getAnnotation(JsonValueInstantiator.class);
        return var2 == null ? null : var2.value();
    }

    @Override
    public Class findPOJOBuilder(AnnotatedClass var1) {
        JsonDeserialize var2 = (JsonDeserialize)var1.getAnnotation(JsonDeserialize.class);
        return var2 != null && var2.builder() != NoClass.class ? var2.builder() : null;
    }

    @Override
    public JsonPOJOBuilder$Value findPOJOBuilderConfig(AnnotatedClass var1) {
        JsonPOJOBuilder var2 = (JsonPOJOBuilder)var1.getAnnotation(JsonPOJOBuilder.class);
        return var2 == null ? null : new JsonPOJOBuilder$Value(var2);
    }

    @Override
    public String findDeserializationName(AnnotatedMethod var1) {
        JsonSetter var2 = (JsonSetter)var1.getAnnotation(JsonSetter.class);
        if (var2 != null) {
            return var2.value();
        } else {
            JsonProperty var3 = (JsonProperty)var1.getAnnotation(JsonProperty.class);
            if (var3 != null) {
                return var3.value();
            } else {
                return !var1.hasAnnotation(JsonDeserialize.class)
                        && !var1.hasAnnotation(JsonView.class)
                        && !var1.hasAnnotation(JsonBackReference.class)
                        && !var1.hasAnnotation(JsonManagedReference.class)
                    ? null
                    : "";
            }
        }
    }

    @Override
    public boolean hasAnySetterAnnotation(AnnotatedMethod var1) {
        return var1.hasAnnotation(JsonAnySetter.class);
    }

    @Override
    public boolean hasAnyGetterAnnotation(AnnotatedMethod var1) {
        return var1.hasAnnotation(JsonAnyGetter.class);
    }

    @Override
    public boolean hasCreatorAnnotation(Annotated var1) {
        return var1.hasAnnotation(JsonCreator.class);
    }

    @Override
    public String findDeserializationName(AnnotatedField var1) {
        JsonProperty var2 = (JsonProperty)var1.getAnnotation(JsonProperty.class);
        if (var2 != null) {
            return var2.value();
        } else {
            return !var1.hasAnnotation(JsonDeserialize.class)
                    && !var1.hasAnnotation(JsonView.class)
                    && !var1.hasAnnotation(JsonBackReference.class)
                    && !var1.hasAnnotation(JsonManagedReference.class)
                ? null
                : "";
        }
    }

    @Override
    public String findDeserializationName(AnnotatedParameter var1) {
        if (var1 != null) {
            JsonProperty var2 = (JsonProperty)var1.getAnnotation(JsonProperty.class);
            if (var2 != null) {
                return var2.value();
            }
        }

        return null;
    }

    protected boolean _isIgnorable(Annotated var1) {
        JsonIgnore var2 = (JsonIgnore)var1.getAnnotation(JsonIgnore.class);
        return var2 != null && var2.value();
    }

    protected TypeResolverBuilder _findTypeResolver(MapperConfig var1, Annotated var2, JavaType var3) {
        JsonTypeInfo var5 = (JsonTypeInfo)var2.getAnnotation(JsonTypeInfo.class);
        JsonTypeResolver var6 = (JsonTypeResolver)var2.getAnnotation(JsonTypeResolver.class);
        TypeResolverBuilder var4;
        if (var6 != null) {
            if (var5 == null) {
                return null;
            }

            var4 = var1.typeResolverBuilderInstance(var2, var6.value());
        } else {
            if (var5 == null) {
                return null;
            }

            if (var5.use() == JsonTypeInfo$Id.NONE) {
                return this._constructNoTypeResolverBuilder();
            }

            var4 = this._constructStdTypeResolverBuilder();
        }

        JsonTypeIdResolver var7 = (JsonTypeIdResolver)var2.getAnnotation(JsonTypeIdResolver.class);
        TypeIdResolver var8 = var7 == null ? null : var1.typeIdResolverInstance(var2, var7.value());
        if (var8 != null) {
            var8.init(var3);
        }

        var4 = var4.init(var5.use(), var8);
        JsonTypeInfo$As var9 = var5.include();
        if (var9 == JsonTypeInfo$As.EXTERNAL_PROPERTY && var2 instanceof AnnotatedClass) {
            var9 = JsonTypeInfo$As.PROPERTY;
        }

        var4 = var4.inclusion(var9);
        var4 = var4.typeProperty(var5.property());
        Class var10 = var5.defaultImpl();
        if (var10 != JsonTypeInfo$None.class) {
            var4 = var4.defaultImpl(var10);
        }

        return var4.typeIdVisibility(var5.visible());
    }

    protected StdTypeResolverBuilder _constructStdTypeResolverBuilder() {
        return new StdTypeResolverBuilder();
    }

    protected StdTypeResolverBuilder _constructNoTypeResolverBuilder() {
        return StdTypeResolverBuilder.noTypeInfoBuilder();
    }
}

