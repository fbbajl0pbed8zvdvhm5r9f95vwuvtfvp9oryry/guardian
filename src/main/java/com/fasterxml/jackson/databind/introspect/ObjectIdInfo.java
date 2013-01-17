package com.fasterxml.jackson.databind.introspect;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ObjectIdInfo {
    protected final String _propertyName;
    protected final Class _generator;
    protected final Class _scope;

    public ObjectIdInfo(String var1, Class var2, Class var3) {
        this._propertyName = var1;
        this._generator = var3;
        this._scope = var2;
    }

    public String getPropertyName() {
        return this._propertyName;
    }

    public Class getScope() {
        return this._scope;
    }

    public Class getGeneratorType() {
        return this._generator;
    }
}

