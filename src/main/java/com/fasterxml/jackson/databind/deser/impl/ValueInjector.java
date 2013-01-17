package com.fasterxml.jackson.databind.deser.impl;

import com.fasterxml.jackson.databind.BeanProperty$Std;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.util.Annotations;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ValueInjector extends BeanProperty$Std {
    protected final Object _valueId;

    public ValueInjector(String var1, JavaType var2, Annotations var3, AnnotatedMember var4, Object var5) {
        super(var1, var2, var3, var4);
        this._valueId = var5;
    }

    public Object findValue(DeserializationContext var1, Object var2) {
        return var1.findInjectableValue(this._valueId, this, var2);
    }

    public void inject(DeserializationContext var1, Object var2) {
        this._member.setValue(var2, this.findValue(var1, var2));
    }
}

