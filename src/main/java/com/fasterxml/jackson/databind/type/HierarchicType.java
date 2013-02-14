package com.fasterxml.jackson.databind.type;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class HierarchicType {
    protected final Type _actualType;
    protected final Class<?> _rawClass;
    protected final ParameterizedType _genericType;
    protected HierarchicType _superType;
    protected HierarchicType _subType;

    public HierarchicType(Type var1) {
        this._actualType = var1;
        if (var1 instanceof Class) {
            this._rawClass = (Class<?>)var1;
            this._genericType = null;
        } else {
            if (!(var1 instanceof ParameterizedType)) {
                throw new IllegalArgumentException("Type " + var1.getClass().getName() + " can not be used to construct HierarchicType");
            }

            this._genericType = (ParameterizedType)var1;
            this._rawClass = (Class<?>)this._genericType.getRawType();
        }
    }

    private HierarchicType(Type var1, Class<?> var2, ParameterizedType var3, HierarchicType var4, HierarchicType var5) {
        this._actualType = var1;
        this._rawClass = var2;
        this._genericType = var3;
        this._superType = var4;
        this._subType = var5;
    }

    public HierarchicType deepCloneWithoutSubtype() {
        HierarchicType var1 = this._superType == null ? null : this._superType.deepCloneWithoutSubtype();
        HierarchicType var2 = new HierarchicType(this._actualType, this._rawClass, this._genericType, var1, null);
        if (var1 != null) {
            var1.setSubType(var2);
        }

        return var2;
    }

    public void setSuperType(HierarchicType var1) {
        this._superType = var1;
    }

    public final HierarchicType getSuperType() {
        return this._superType;
    }

    public void setSubType(HierarchicType var1) {
        this._subType = var1;
    }

    public final HierarchicType getSubType() {
        return this._subType;
    }

    public final boolean isGeneric() {
        return this._genericType != null;
    }

    public final ParameterizedType asGeneric() {
        return this._genericType;
    }

    public final Class<?> getRawClass() {
        return this._rawClass;
    }

    @Override
    public String toString() {
        return this._genericType != null ? this._genericType.toString() : this._rawClass.getName();
    }
}

