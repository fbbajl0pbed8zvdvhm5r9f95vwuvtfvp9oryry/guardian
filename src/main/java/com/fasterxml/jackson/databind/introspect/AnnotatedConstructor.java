package com.fasterxml.jackson.databind.introspect;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.type.TypeBindings;
import java.lang.reflect.Constructor;
import java.lang.reflect.Member;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class AnnotatedConstructor extends AnnotatedWithParams {
    protected final Constructor<?> _constructor;

    public AnnotatedConstructor(Constructor<?> var1, AnnotationMap var2, AnnotationMap[] var3) {
        super(var2, var3);
        if (var1 == null) {
            throw new IllegalArgumentException("Null constructor not allowed");
        }

        this._constructor = var1;
    }

    public AnnotatedConstructor withAnnotations(AnnotationMap var1) {
        return new AnnotatedConstructor(this._constructor, var1, this._paramAnnotations);
    }

    public Constructor<?> getAnnotated() {
        return this._constructor;
    }

    @Override
    public int getModifiers() {
        return this._constructor.getModifiers();
    }

    @Override
    public String getName() {
        return this._constructor.getName();
    }

    @Override
    public Type getGenericType() {
        return this.getRawType();
    }

    @Override
    public Class<?> getRawType() {
        return this._constructor.getDeclaringClass();
    }

    @Override
    public JavaType getType(TypeBindings var1) {
        return this.getType(var1, this._constructor.getTypeParameters());
    }

    @Override
    public int getParameterCount() {
        return this._constructor.getParameterTypes().length;
    }

    @Override
    public Class<?> getRawParameterType(int var1) {
        Class[] var2 = this._constructor.getParameterTypes();
        return var1 >= var2.length ? null : var2[var1];
    }

    @Override
    public Type getGenericParameterType(int var1) {
        Type[] var2 = this._constructor.getGenericParameterTypes();
        return var1 >= var2.length ? null : var2[var1];
    }

    @Override
    public final Object call() {
        return this._constructor.newInstance();
    }

    @Override
    public final Object call(Object[] var1) {
        return this._constructor.newInstance(var1);
    }

    @Override
    public final Object call1(Object var1) {
        return this._constructor.newInstance(var1);
    }

    @Override
    public Class<?> getDeclaringClass() {
        return this._constructor.getDeclaringClass();
    }

    @Override
    public Member getMember() {
        return this._constructor;
    }

    @Override
    public void setValue(Object var1, Object var2) {
        throw new UnsupportedOperationException("Cannot call setValue() on constructor of " + this.getDeclaringClass().getName());
    }

    @Override
    public Object getValue(Object var1) {
        throw new UnsupportedOperationException("Cannot call getValue() on constructor of " + this.getDeclaringClass().getName());
    }

    @Override
    public String toString() {
        return "[constructor for " + this.getName() + ", annotations: " + this._annotations + "]";
    }
}

