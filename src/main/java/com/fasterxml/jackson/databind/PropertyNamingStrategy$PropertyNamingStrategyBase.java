package com.fasterxml.jackson.databind;

import com.fasterxml.jackson.databind.cfg.MapperConfig;
import com.fasterxml.jackson.databind.introspect.AnnotatedField;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import com.fasterxml.jackson.databind.introspect.AnnotatedParameter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class PropertyNamingStrategy$PropertyNamingStrategyBase extends PropertyNamingStrategy {
    @Override
    public String nameForField(MapperConfig<?> var1, AnnotatedField var2, String var3) {
        return this.translate(var3);
    }

    @Override
    public String nameForGetterMethod(MapperConfig<?> var1, AnnotatedMethod var2, String var3) {
        return this.translate(var3);
    }

    @Override
    public String nameForSetterMethod(MapperConfig<?> var1, AnnotatedMethod var2, String var3) {
        return this.translate(var3);
    }

    @Override
    public String nameForConstructorParameter(MapperConfig<?> var1, AnnotatedParameter var2, String var3) {
        return this.translate(var3);
    }

    public abstract String translate(String string);
}

