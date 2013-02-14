package com.fasterxml.jackson.databind.introspect;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class AnnotatedField extends AnnotatedMember {
    protected final Field _field;

    public AnnotatedField(Field var1, AnnotationMap var2) {
        super(var2);
        this._field = var1;
    }

    public AnnotatedField withAnnotations(AnnotationMap var1) {
        return new AnnotatedField(this._field, var1);
    }

    public Field getAnnotated() {
        return this._field;
    }

    @Override
    public int getModifiers() {
        return this._field.getModifiers();
    }

    @Override
    public String getName() {
        return this._field.getName();
    }

    @Override
    public <A extends Annotation> A getAnnotation(Class<A> var1) {
        return this._annotations.get(var1);
    }

    @Override
    public Type getGenericType() {
        return this._field.getGenericType();
    }

    @Override
    public Class<?> getRawType() {
        return this._field.getType();
    }

    @Override
    public Class<?> getDeclaringClass() {
        return this._field.getDeclaringClass();
    }

    @Override
    public Member getMember() {
        return this._field;
    }

    @Override
    public void setValue(Object var1, Object var2) {
        try {
            this._field.set(var1, var2);
        } catch (IllegalAccessException var4) {
            throw new IllegalArgumentException("Failed to setValue() for field " + this.getFullName() + ": " + var4.getMessage(), var4);
        }
    }

    @Override
    public Object getValue(Object var1) {
        try {
            return this._field.get(var1);
        } catch (IllegalAccessException var3) {
            throw new IllegalArgumentException("Failed to getValue() for field " + this.getFullName() + ": " + var3.getMessage(), var3);
        }
    }

    public String getFullName() {
        return this.getDeclaringClass().getName() + "#" + this.getName();
    }

    public int getAnnotationCount() {
        return this._annotations.size();
    }

    @Override
    public String toString() {
        return "[field " + this.getFullName() + "]";
    }
}

