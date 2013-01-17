package com.fasterxml.jackson.databind.util;

import com.fasterxml.jackson.databind.introspect.AnnotatedField;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import com.fasterxml.jackson.databind.introspect.AnnotatedParameter;
import com.fasterxml.jackson.databind.introspect.BeanPropertyDefinition;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SimpleBeanPropertyDefinition extends BeanPropertyDefinition {
    protected final AnnotatedMember _member;
    protected final String _name;

    public SimpleBeanPropertyDefinition(AnnotatedMember var1) {
        this(var1, var1.getName());
    }

    public SimpleBeanPropertyDefinition(AnnotatedMember var1, String var2) {
        this._member = var1;
        this._name = var2;
    }

    public SimpleBeanPropertyDefinition withName(String var1) {
        return this._name.equals(var1) ? this : new SimpleBeanPropertyDefinition(this._member, var1);
    }

    @Override
    public String getName() {
        return this._name;
    }

    @Override
    public String getInternalName() {
        return this.getName();
    }

    @Override
    public boolean isExplicitlyIncluded() {
        return false;
    }

    @Override
    public boolean hasGetter() {
        return this.getGetter() != null;
    }

    @Override
    public boolean hasSetter() {
        return this.getSetter() != null;
    }

    @Override
    public boolean hasField() {
        return this._member instanceof AnnotatedField;
    }

    @Override
    public boolean hasConstructorParameter() {
        return this._member instanceof AnnotatedParameter;
    }

    @Override
    public AnnotatedMethod getGetter() {
        return this._member instanceof AnnotatedMethod && ((AnnotatedMethod)this._member).getParameterCount() == 0 ? (AnnotatedMethod)this._member : null;
    }

    @Override
    public AnnotatedMethod getSetter() {
        return this._member instanceof AnnotatedMethod && ((AnnotatedMethod)this._member).getParameterCount() == 1 ? (AnnotatedMethod)this._member : null;
    }

    @Override
    public AnnotatedField getField() {
        return this._member instanceof AnnotatedField ? (AnnotatedField)this._member : null;
    }

    @Override
    public AnnotatedParameter getConstructorParameter() {
        return this._member instanceof AnnotatedParameter ? (AnnotatedParameter)this._member : null;
    }

    @Override
    public AnnotatedMember getAccessor() {
        AnnotatedMember var1 = this.getGetter();
        if (var1 == null) {
            var1 = this.getField();
        }

        return var1;
    }

    @Override
    public AnnotatedMember getMutator() {
        AnnotatedMember var1 = this.getConstructorParameter();
        if (var1 == null) {
            var1 = this.getSetter();
            if (var1 == null) {
                var1 = this.getField();
            }
        }

        return var1;
    }
}

