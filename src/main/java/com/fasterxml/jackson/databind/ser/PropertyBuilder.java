package com.fasterxml.jackson.databind.ser;

import com.fasterxml.jackson.annotation.JsonInclude$Include;
import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializationConfig;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.annotation.JsonSerialize$Typing;
import com.fasterxml.jackson.databind.introspect.Annotated;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.introspect.BeanPropertyDefinition;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.util.Annotations;
import com.fasterxml.jackson.databind.util.Comparators;
import com.fasterxml.jackson.databind.util.NameTransformer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class PropertyBuilder {
    protected final SerializationConfig _config;
    protected final BeanDescription _beanDesc;
    protected final JsonInclude$Include _outputProps;
    protected final AnnotationIntrospector _annotationIntrospector;
    protected Object _defaultBean;

    public PropertyBuilder(SerializationConfig var1, BeanDescription var2) {
        this._config = var1;
        this._beanDesc = var2;
        this._outputProps = var2.findSerializationInclusion(var1.getSerializationInclusion());
        this._annotationIntrospector = this._config.getAnnotationIntrospector();
    }

    public Annotations getClassAnnotations() {
        return this._beanDesc.getClassAnnotations();
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected BeanPropertyWriter buildWriter(
        BeanPropertyDefinition var1, JavaType var2, JsonSerializer<?> var3, TypeSerializer var4, TypeSerializer var5, AnnotatedMember var6, boolean var7
    ) {
        JavaType var8 = this.findSerializationType(var6, var7, var2);
        if (var5 != null) {
            if (var8 == null) {
                var8 = var2;
            }

            JavaType var9 = var8.getContentType();
            if (var9 == null) {
                throw new IllegalStateException(
                    "Problem trying to create BeanPropertyWriter for property '"
                        + var1.getName()
                        + "' (of type "
                        + this._beanDesc.getType()
                        + "); serialization type "
                        + var8
                        + " has no content"
                );
            }

            var8 = var8.withContentTypeHandler(var5);
            var9 = var8.getContentType();
        }

        Object var15 = null;
        boolean var10 = false;
        JsonInclude$Include var11 = this._annotationIntrospector.findSerializationInclusion(var6, this._outputProps);
        if (var11 != null) {
            switch (var11) {
                case NON_DEFAULT:
                    var15 = this.getDefaultValue(var1.getName(), var6);
                    if (var15 == null) {
                        var10 = true;
                    } else if (var15.getClass().isArray()) {
                        var15 = Comparators.getArrayComparator(var15);
                    }
                    break;
                case NON_EMPTY:
                    var10 = true;
                    var15 = BeanPropertyWriter.MARKER_FOR_EMPTY;
                    break;
                case NON_NULL:
                    var10 = true;
                case ALWAYS:
                    if (var2.isContainerType() && !this._config.isEnabled(SerializationFeature.WRITE_EMPTY_JSON_ARRAYS)) {
                        var15 = BeanPropertyWriter.MARKER_FOR_EMPTY;
                    }
            }
        }

        BeanPropertyWriter var12 = new BeanPropertyWriter(var1, var6, this._beanDesc.getClassAnnotations(), var2, var3, var4, var8, var10, var15);
        NameTransformer var13 = this._annotationIntrospector.findUnwrappingNameTransformer(var6);
        if (var13 != null) {
            var12 = var12.unwrappingWriter(var13);
        }

        return var12;
    }

    protected JavaType findSerializationType(Annotated var1, boolean var2, JavaType var3) {
        Class var4 = this._annotationIntrospector.findSerializationType(var1);
        if (var4 != null) {
            Class var5 = var3.getRawClass();
            if (var4.isAssignableFrom(var5)) {
                var3 = var3.widenBy(var4);
            } else {
                if (!var5.isAssignableFrom(var4)) {
                    throw new IllegalArgumentException(
                        "Illegal concrete-type annotation for method '"
                            + var1.getName()
                            + "': class "
                            + var4.getName()
                            + " not a super-type of (declared) class "
                            + var5.getName()
                    );
                }

                var3 = this._config.constructSpecializedType(var3, var4);
            }

            var2 = true;
        }

        JavaType var7 = BeanSerializerFactory.modifySecondaryTypesByAnnotation(this._config, var1, var3);
        if (var7 != var3) {
            var2 = true;
            var3 = var7;
        }

        if (!var2) {
            JsonSerialize$Typing var6 = this._annotationIntrospector.findSerializationTyping(var1);
            if (var6 != null) {
                var2 = var6 == JsonSerialize$Typing.STATIC;
            }
        }

        return var2 ? var3 : null;
    }

    protected Object getDefaultBean() {
        if (this._defaultBean == null) {
            this._defaultBean = this._beanDesc.instantiateBean(this._config.canOverrideAccessModifiers());
            if (this._defaultBean == null) {
                Class var1 = this._beanDesc.getClassInfo().getAnnotated();
                throw new IllegalArgumentException(
                    "Class "
                        + var1.getName()
                        + " has no default constructor; can not instantiate default bean value to support 'properties=JsonSerialize.Inclusion.NON_DEFAULT' annotation"
                );
            }
        }

        return this._defaultBean;
    }

    protected Object getDefaultValue(String var1, AnnotatedMember var2) {
        Object var3 = this.getDefaultBean();

        try {
            return var2.getValue(var3);
        } catch (Exception var5) {
            return this._throwWrapped(var5, var1, var3);
        }
    }

    protected Object _throwWrapped(Exception var1, String var2, Object var3) {
        Throwable var4 = var1;

        while (var4.getCause() != null) {
            var4 = var4.getCause();
        }

        if (var4 instanceof Error) {
            throw (Error)var4;
        } else if (var4 instanceof RuntimeException) {
            throw (RuntimeException)var4;
        } else {
            throw new IllegalArgumentException("Failed to get property '" + var2 + "' of default " + var3.getClass().getName() + " instance");
        }
    }
}

