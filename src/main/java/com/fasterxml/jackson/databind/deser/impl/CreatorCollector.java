package com.fasterxml.jackson.databind.deser.impl;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.deser.CreatorProperty;
import com.fasterxml.jackson.databind.deser.ValueInstantiator;
import com.fasterxml.jackson.databind.deser.std.StdValueInstantiator;
import com.fasterxml.jackson.databind.introspect.AnnotatedConstructor;
import com.fasterxml.jackson.databind.introspect.AnnotatedWithParams;
import com.fasterxml.jackson.databind.type.TypeBindings;
import com.fasterxml.jackson.databind.util.ClassUtil;
import java.lang.reflect.Member;
import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class CreatorCollector {
    final BeanDescription _beanDesc;
    final boolean _canFixAccess;
    protected AnnotatedConstructor _defaultConstructor;
    protected AnnotatedWithParams _stringCreator;
    protected AnnotatedWithParams _intCreator;
    protected AnnotatedWithParams _longCreator;
    protected AnnotatedWithParams _doubleCreator;
    protected AnnotatedWithParams _booleanCreator;
    protected AnnotatedWithParams _delegateCreator;
    protected CreatorProperty[] _delegateArgs;
    protected AnnotatedWithParams _propertyBasedCreator;
    protected CreatorProperty[] _propertyBasedArgs = null;

    public CreatorCollector(BeanDescription var1, boolean var2) {
        this._beanDesc = var1;
        this._canFixAccess = var2;
    }

    public ValueInstantiator constructValueInstantiator(DeserializationConfig var1) {
        StdValueInstantiator var2 = new StdValueInstantiator(var1, this._beanDesc.getType());
        JavaType var3;
        if (this._delegateCreator == null) {
            var3 = null;
        } else {
            int var4 = 0;
            if (this._delegateArgs != null) {
                int var5 = 0;

                for (int var6 = this._delegateArgs.length; var5 < var6; var5++) {
                    if (this._delegateArgs[var5] == null) {
                        var4 = var5;
                        break;
                    }
                }
            }

            TypeBindings var7 = this._beanDesc.bindingsForBeanType();
            var3 = var7.resolveType(this._delegateCreator.getGenericParameterType(var4));
        }

        var2.configureFromObjectSettings(
            this._defaultConstructor, this._delegateCreator, var3, this._delegateArgs, this._propertyBasedCreator, this._propertyBasedArgs
        );
        var2.configureFromStringCreator(this._stringCreator);
        var2.configureFromIntCreator(this._intCreator);
        var2.configureFromLongCreator(this._longCreator);
        var2.configureFromDoubleCreator(this._doubleCreator);
        var2.configureFromBooleanCreator(this._booleanCreator);
        return var2;
    }

    public void setDefaultConstructor(AnnotatedConstructor var1) {
        this._defaultConstructor = var1;
    }

    public void addStringCreator(AnnotatedWithParams var1) {
        this._stringCreator = this.verifyNonDup(var1, this._stringCreator, "String");
    }

    public void addIntCreator(AnnotatedWithParams var1) {
        this._intCreator = this.verifyNonDup(var1, this._intCreator, "int");
    }

    public void addLongCreator(AnnotatedWithParams var1) {
        this._longCreator = this.verifyNonDup(var1, this._longCreator, "long");
    }

    public void addDoubleCreator(AnnotatedWithParams var1) {
        this._doubleCreator = this.verifyNonDup(var1, this._doubleCreator, "double");
    }

    public void addBooleanCreator(AnnotatedWithParams var1) {
        this._booleanCreator = this.verifyNonDup(var1, this._booleanCreator, "boolean");
    }

    public void addDelegatingCreator(AnnotatedWithParams var1, CreatorProperty[] var2) {
        this._delegateCreator = this.verifyNonDup(var1, this._delegateCreator, "delegate");
        this._delegateArgs = var2;
    }

    public void addPropertyCreator(AnnotatedWithParams var1, CreatorProperty[] var2) {
        this._propertyBasedCreator = this.verifyNonDup(var1, this._propertyBasedCreator, "property-based");
        if (var2.length > 1) {
            HashMap var3 = new HashMap();
            int var4 = 0;

            for (int var5 = var2.length; var4 < var5; var4++) {
                String var6 = var2[var4].getName();
                if (var6.length() != 0 || var2[var4].getInjectableValueId() == null) {
                    Integer var7 = var3.put(var6, var4);
                    if (var7 != null) {
                        throw new IllegalArgumentException("Duplicate creator property \"" + var6 + "\" (index " + var7 + " vs " + var4 + ")");
                    }
                }
            }
        }

        this._propertyBasedArgs = var2;
    }

    protected AnnotatedWithParams verifyNonDup(AnnotatedWithParams var1, AnnotatedWithParams var2, String var3) {
        if (var2 != null && var2.getClass() == var1.getClass()) {
            throw new IllegalArgumentException("Conflicting " + var3 + " creators: already had " + var2 + ", encountered " + var1);
        }

        if (this._canFixAccess) {
            ClassUtil.checkAndFixAccess((Member)var1.getAnnotated());
        }

        return var1;
    }
}

