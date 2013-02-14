package com.fasterxml.jackson.databind.introspect;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.type.TypeBindings;
import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class Annotated {
    protected Annotated() {
    }

    public abstract <A extends Annotation> A getAnnotation(Class<A> class_);

    public final <A extends Annotation> boolean hasAnnotation(Class<A> var1) {
        return this.getAnnotation(var1) != null;
    }

    public abstract Annotated withAnnotations(AnnotationMap annotationMap);

    public final Annotated withFallBackAnnotationsFrom(Annotated var1) {
        return this.withAnnotations(AnnotationMap.merge(this.getAllAnnotations(), var1.getAllAnnotations()));
    }

    public abstract AnnotatedElement getAnnotated();

    protected abstract int getModifiers();

    public final boolean isPublic() {
        return Modifier.isPublic(this.getModifiers());
    }

    public abstract String getName();

    public JavaType getType(TypeBindings var1) {
        return var1.resolveType(this.getGenericType());
    }

    public abstract Type getGenericType();

    public abstract Class<?> getRawType();

    protected abstract AnnotationMap getAllAnnotations();
}

