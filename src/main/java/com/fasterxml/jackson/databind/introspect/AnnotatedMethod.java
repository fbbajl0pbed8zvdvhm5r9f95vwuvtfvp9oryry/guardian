package com.fasterxml.jackson.databind.introspect;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.type.TypeBindings;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class AnnotatedMethod extends AnnotatedWithParams {
    protected final Method _method;
    protected Class<?>[] _paramClasses;

    public AnnotatedMethod(Method var1, AnnotationMap var2, AnnotationMap[] var3) {
        super(var2, var3);
        if (var1 == null) {
            throw new IllegalArgumentException("Can not construct AnnotatedMethod with null Method");
        }

        this._method = var1;
    }

    public AnnotatedMethod withMethod(Method var1) {
        return new AnnotatedMethod(var1, this._annotations, this._paramAnnotations);
    }

    public AnnotatedMethod withAnnotations(AnnotationMap var1) {
        return new AnnotatedMethod(this._method, var1, this._paramAnnotations);
    }

    public Method getAnnotated() {
        return this._method;
    }

    @Override
    public int getModifiers() {
        return this._method.getModifiers();
    }

    @Override
    public String getName() {
        return this._method.getName();
    }

    @Override
    public Type getGenericType() {
        return this._method.getGenericReturnType();
    }

    @Override
    public Class<?> getRawType() {
        return this._method.getReturnType();
    }

    @Override
    public JavaType getType(TypeBindings var1) {
        return this.getType(var1, this._method.getTypeParameters());
    }

    @Override
    public final Object call() {
        return this._method.invoke(null);
    }

    @Override
    public final Object call(Object[] var1) {
        return this._method.invoke(null, var1);
    }

    @Override
    public final Object call1(Object var1) {
        return this._method.invoke(null, var1);
    }

    @Override
    public Class<?> getDeclaringClass() {
        return this._method.getDeclaringClass();
    }

    public Method getMember() {
        return this._method;
    }

    @Override
    public void setValue(Object var1, Object var2) {
        try {
            this._method.invoke(var1, var2);
        } catch (IllegalAccessException var4) {
            throw new IllegalArgumentException("Failed to setValue() with method " + this.getFullName() + ": " + var4.getMessage(), var4);
        } catch (InvocationTargetException var5) {
            throw new IllegalArgumentException("Failed to setValue() with method " + this.getFullName() + ": " + var5.getMessage(), var5);
        }
    }

    @Override
    public Object getValue(Object var1) {
        try {
            return this._method.invoke(var1);
        } catch (IllegalAccessException var3) {
            throw new IllegalArgumentException("Failed to getValue() with method " + this.getFullName() + ": " + var3.getMessage(), var3);
        } catch (InvocationTargetException var4) {
            throw new IllegalArgumentException("Failed to getValue() with method " + this.getFullName() + ": " + var4.getMessage(), var4);
        }
    }

    @Override
    public int getParameterCount() {
        return this.getRawParameterTypes().length;
    }

    public String getFullName() {
        return this.getDeclaringClass().getName() + "#" + this.getName() + "(" + this.getParameterCount() + " params)";
    }

    public Class<?>[] getRawParameterTypes() {
        if (this._paramClasses == null) {
            this._paramClasses = this._method.getParameterTypes();
        }

        return this._paramClasses;
    }

    public Type[] getGenericParameterTypes() {
        return this._method.getGenericParameterTypes();
    }

    @Override
    public Class<?> getRawParameterType(int var1) {
        Class[] var2 = this.getRawParameterTypes();
        return var1 >= var2.length ? null : var2[var1];
    }

    @Override
    public Type getGenericParameterType(int var1) {
        Type[] var2 = this._method.getGenericParameterTypes();
        return var1 >= var2.length ? null : var2[var1];
    }

    public Class<?> getRawReturnType() {
        return this._method.getReturnType();
    }

    public Type getGenericReturnType() {
        return this._method.getGenericReturnType();
    }

    @Override
    public String toString() {
        return "[method " + this.getFullName() + "]";
    }
}

