package com.fasterxml.jackson.databind.deser.impl;

import com.fasterxml.jackson.databind.deser.SettableBeanProperty;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class ExternalTypeHandler$ExtTypedProperty {
    private final SettableBeanProperty _property;
    private final String _typePropertyName;

    public ExternalTypeHandler$ExtTypedProperty(SettableBeanProperty var1, String var2) {
        this._property = var1;
        this._typePropertyName = var2;
    }

    public boolean hasTypePropertyName(String var1) {
        return var1.equals(this._typePropertyName);
    }

    public String getTypePropertyName() {
        return this._typePropertyName;
    }

    public SettableBeanProperty getProperty() {
        return this._property;
    }
}

