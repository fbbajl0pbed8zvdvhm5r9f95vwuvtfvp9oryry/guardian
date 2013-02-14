package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.deser.CreatorProperty;
import com.fasterxml.jackson.databind.deser.SettableBeanProperty;
import com.fasterxml.jackson.databind.deser.ValueInstantiator;
import com.fasterxml.jackson.databind.introspect.AnnotatedWithParams;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class StdValueInstantiator extends ValueInstantiator {
    protected final String _valueTypeDesc;
    protected final boolean _cfgEmptyStringsAsObjects;
    protected AnnotatedWithParams _defaultCreator;
    protected AnnotatedWithParams _withArgsCreator;
    protected CreatorProperty[] _constructorArguments;
    protected JavaType _delegateType;
    protected AnnotatedWithParams _delegateCreator;
    protected CreatorProperty[] _delegateArguments;
    protected AnnotatedWithParams _fromStringCreator;
    protected AnnotatedWithParams _fromIntCreator;
    protected AnnotatedWithParams _fromLongCreator;
    protected AnnotatedWithParams _fromDoubleCreator;
    protected AnnotatedWithParams _fromBooleanCreator;

    public StdValueInstantiator(DeserializationConfig var1, Class<?> var2) {
        this._cfgEmptyStringsAsObjects = var1 == null ? false : var1.isEnabled(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT);
        this._valueTypeDesc = var2 == null ? "UNKNOWN TYPE" : var2.getName();
    }

    public StdValueInstantiator(DeserializationConfig var1, JavaType var2) {
        this._cfgEmptyStringsAsObjects = var1 == null ? false : var1.isEnabled(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT);
        this._valueTypeDesc = var2 == null ? "UNKNOWN TYPE" : var2.toString();
    }

    protected StdValueInstantiator(StdValueInstantiator var1) {
        this._cfgEmptyStringsAsObjects = var1._cfgEmptyStringsAsObjects;
        this._valueTypeDesc = var1._valueTypeDesc;
        this._defaultCreator = var1._defaultCreator;
        this._constructorArguments = var1._constructorArguments;
        this._withArgsCreator = var1._withArgsCreator;
        this._delegateType = var1._delegateType;
        this._delegateCreator = var1._delegateCreator;
        this._delegateArguments = var1._delegateArguments;
        this._fromStringCreator = var1._fromStringCreator;
        this._fromIntCreator = var1._fromIntCreator;
        this._fromLongCreator = var1._fromLongCreator;
        this._fromDoubleCreator = var1._fromDoubleCreator;
        this._fromBooleanCreator = var1._fromBooleanCreator;
    }

    public void configureFromObjectSettings(
        AnnotatedWithParams var1, AnnotatedWithParams var2, JavaType var3, CreatorProperty[] var4, AnnotatedWithParams var5, CreatorProperty[] var6
    ) {
        this._defaultCreator = var1;
        this._delegateCreator = var2;
        this._delegateType = var3;
        this._delegateArguments = var4;
        this._withArgsCreator = var5;
        this._constructorArguments = var6;
    }

    public void configureFromStringCreator(AnnotatedWithParams var1) {
        this._fromStringCreator = var1;
    }

    public void configureFromIntCreator(AnnotatedWithParams var1) {
        this._fromIntCreator = var1;
    }

    public void configureFromLongCreator(AnnotatedWithParams var1) {
        this._fromLongCreator = var1;
    }

    public void configureFromDoubleCreator(AnnotatedWithParams var1) {
        this._fromDoubleCreator = var1;
    }

    public void configureFromBooleanCreator(AnnotatedWithParams var1) {
        this._fromBooleanCreator = var1;
    }

    @Override
    public String getValueTypeDesc() {
        return this._valueTypeDesc;
    }

    @Override
    public boolean canCreateFromString() {
        return this._fromStringCreator != null;
    }

    @Override
    public boolean canCreateFromInt() {
        return this._fromIntCreator != null;
    }

    @Override
    public boolean canCreateFromLong() {
        return this._fromLongCreator != null;
    }

    @Override
    public boolean canCreateFromDouble() {
        return this._fromDoubleCreator != null;
    }

    @Override
    public boolean canCreateFromBoolean() {
        return this._fromBooleanCreator != null;
    }

    @Override
    public boolean canCreateUsingDefault() {
        return this._defaultCreator != null;
    }

    @Override
    public boolean canCreateUsingDelegate() {
        return this._delegateType != null;
    }

    @Override
    public boolean canCreateFromObjectWith() {
        return this._withArgsCreator != null;
    }

    @Override
    public JavaType getDelegateType(DeserializationConfig var1) {
        return this._delegateType;
    }

    @Override
    public SettableBeanProperty[] getFromObjectArguments(DeserializationConfig var1) {
        return this._constructorArguments;
    }

    @Override
    public Object createUsingDefault(DeserializationContext var1) {
        if (this._defaultCreator == null) {
            throw new IllegalStateException("No default constructor for " + this.getValueTypeDesc());
        }

        try {
            return this._defaultCreator.call();
        } catch (ExceptionInInitializerError var3) {
            throw this.wrapException(var3);
        } catch (Exception var4) {
            throw this.wrapException(var4);
        }
    }

    @Override
    public Object createFromObjectWith(DeserializationContext var1, Object[] var2) {
        if (this._withArgsCreator == null) {
            throw new IllegalStateException("No with-args constructor for " + this.getValueTypeDesc());
        }

        try {
            return this._withArgsCreator.call(var2);
        } catch (ExceptionInInitializerError var4) {
            throw this.wrapException(var4);
        } catch (Exception var5) {
            throw this.wrapException(var5);
        }
    }

    @Override
    public Object createUsingDelegate(DeserializationContext var1, Object var2) {
        if (this._delegateCreator == null) {
            throw new IllegalStateException("No delegate constructor for " + this.getValueTypeDesc());
        }

        try {
            if (this._delegateArguments == null) {
                return this._delegateCreator.call1(var2);
            }

            int var3 = this._delegateArguments.length;
            Object[] var4 = new Object[var3];

            for (int var5 = 0; var5 < var3; var5++) {
                CreatorProperty var6 = this._delegateArguments[var5];
                if (var6 == null) {
                    var4[var5] = var2;
                } else {
                    var4[var5] = var1.findInjectableValue(var6.getInjectableValueId(), var6, null);
                }
            }

            return this._delegateCreator.call(var4);
        } catch (ExceptionInInitializerError var7) {
            throw this.wrapException(var7);
        } catch (Exception var8) {
            throw this.wrapException(var8);
        }
    }

    @Override
    public Object createFromString(DeserializationContext var1, String var2) {
        if (this._fromStringCreator != null) {
            try {
                return this._fromStringCreator.call1(var2);
            } catch (Exception var4) {
                throw this.wrapException(var4);
            } catch (ExceptionInInitializerError var5) {
                throw this.wrapException(var5);
            }
        } else {
            return this._createFromStringFallbacks(var1, var2);
        }
    }

    @Override
    public Object createFromInt(DeserializationContext var1, int var2) {
        try {
            if (this._fromIntCreator != null) {
                return this._fromIntCreator.call1(var2);
            }

            if (this._fromLongCreator != null) {
                return this._fromLongCreator.call1((long)var2);
            }
        } catch (Exception var4) {
            throw this.wrapException(var4);
        } catch (ExceptionInInitializerError var5) {
            throw this.wrapException(var5);
        }

        throw new JsonMappingException(
            "Can not instantiate value of type " + this.getValueTypeDesc() + " from JSON integral number; no single-int-arg constructor/factory method"
        );
    }

    @Override
    public Object createFromLong(DeserializationContext var1, long var2) {
        try {
            if (this._fromLongCreator != null) {
                return this._fromLongCreator.call1(var2);
            }
        } catch (Exception var5) {
            throw this.wrapException(var5);
        } catch (ExceptionInInitializerError var6) {
            throw this.wrapException(var6);
        }

        throw new JsonMappingException(
            "Can not instantiate value of type " + this.getValueTypeDesc() + " from JSON long integral number; no single-long-arg constructor/factory method"
        );
    }

    @Override
    public Object createFromDouble(DeserializationContext var1, double var2) {
        try {
            if (this._fromDoubleCreator != null) {
                return this._fromDoubleCreator.call1(var2);
            }
        } catch (Exception var5) {
            throw this.wrapException(var5);
        } catch (ExceptionInInitializerError var6) {
            throw this.wrapException(var6);
        }

        throw new JsonMappingException(
            "Can not instantiate value of type "
                + this.getValueTypeDesc()
                + " from JSON floating-point number; no one-double/Double-arg constructor/factory method"
        );
    }

    @Override
    public Object createFromBoolean(DeserializationContext var1, boolean var2) {
        try {
            if (this._fromBooleanCreator != null) {
                return this._fromBooleanCreator.call1(var2);
            }
        } catch (Exception var4) {
            throw this.wrapException(var4);
        } catch (ExceptionInInitializerError var5) {
            throw this.wrapException(var5);
        }

        throw new JsonMappingException(
            "Can not instantiate value of type "
                + this.getValueTypeDesc()
                + " from JSON boolean value; no single-boolean/Boolean-arg constructor/factory method"
        );
    }

    @Override
    public AnnotatedWithParams getDelegateCreator() {
        return this._delegateCreator;
    }

    @Override
    public AnnotatedWithParams getDefaultCreator() {
        return this._defaultCreator;
    }

    @Override
    public AnnotatedWithParams getWithArgsCreator() {
        return this._withArgsCreator;
    }

    protected Object _createFromStringFallbacks(DeserializationContext var1, String var2) {
        if (this._fromBooleanCreator != null) {
            String var3 = var2.trim();
            if ("true".equals(var3)) {
                return this.createFromBoolean(var1, true);
            }

            if ("false".equals(var3)) {
                return this.createFromBoolean(var1, false);
            }
        }

        if (this._cfgEmptyStringsAsObjects && var2.length() == 0) {
            return null;
        } else {
            throw new JsonMappingException(
                "Can not instantiate value of type " + this.getValueTypeDesc() + " from JSON String; no single-String constructor/factory method"
            );
        }
    }

    protected JsonMappingException wrapException(Throwable var1) {
        while (var1.getCause() != null) {
            var1 = var1.getCause();
        }

        return var1 instanceof JsonMappingException
            ? (JsonMappingException)var1
            : new JsonMappingException("Instantiation of " + this.getValueTypeDesc() + " value failed: " + var1.getMessage(), var1);
    }
}

