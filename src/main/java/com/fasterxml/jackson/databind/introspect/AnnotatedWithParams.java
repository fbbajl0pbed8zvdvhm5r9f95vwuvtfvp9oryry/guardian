package com.fasterxml.jackson.databind.introspect;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.type.TypeBindings;
import com.fasterxml.jackson.databind.type.TypeFactory;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class AnnotatedWithParams extends AnnotatedMember {
    protected final AnnotationMap[] _paramAnnotations;

    protected AnnotatedWithParams(AnnotationMap var1, AnnotationMap[] var2) {
        super(var1);
        this._paramAnnotations = var2;
    }

    public final void addOrOverrideParam(int var1, Annotation var2) {
        AnnotationMap var3 = this._paramAnnotations[var1];
        if (var3 == null) {
            var3 = new AnnotationMap();
            this._paramAnnotations[var1] = var3;
        }

        var3.add(var2);
    }

    protected AnnotatedParameter replaceParameterAnnotations(int var1, AnnotationMap var2) {
        this._paramAnnotations[var1] = var2;
        return this.getParameter(var1);
    }

    protected JavaType getType(TypeBindings var1, TypeVariable<?>[] var2) {
        if (var2 != null && var2.length > 0) {
            var1 = var1.childInstance();

            for (TypeVariable var6 : var2) {
                String var7 = var6.getName();
                var1._addPlaceholder(var7);
                Type var8 = var6.getBounds()[0];
                JavaType var9 = var8 == null ? TypeFactory.unknownType() : var1.resolveType(var8);
                var1.addBinding(var6.getName(), var9);
            }
        }

        return var1.resolveType(this.getGenericType());
    }

    @Override
    public final <A extends Annotation> A getAnnotation(Class<A> var1) {
        return this._annotations.get(var1);
    }

    public final AnnotationMap getParameterAnnotations(int var1) {
        return this._paramAnnotations != null && var1 >= 0 && var1 <= this._paramAnnotations.length ? this._paramAnnotations[var1] : null;
    }

    public final AnnotatedParameter getParameter(int var1) {
        return new AnnotatedParameter(this, this.getGenericParameterType(var1), this.getParameterAnnotations(var1), var1);
    }

    public abstract int getParameterCount();

    public abstract Class<?> getRawParameterType(int i);

    public abstract Type getGenericParameterType(int i);

    public final JavaType resolveParameterType(int var1, TypeBindings var2) {
        return var2.resolveType(this.getGenericParameterType(var1));
    }

    public final int getAnnotationCount() {
        return this._annotations.size();
    }

    public abstract Object call();

    public abstract Object call(Object[] objects);

    public abstract Object call1(Object object);
}

