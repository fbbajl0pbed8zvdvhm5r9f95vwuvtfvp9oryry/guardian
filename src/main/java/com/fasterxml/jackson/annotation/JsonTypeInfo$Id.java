package com.fasterxml.jackson.annotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum JsonTypeInfo$Id {
    NONE(null),
    CLASS("@class"),
    MINIMAL_CLASS("@c"),
    NAME("@type"),
    CUSTOM(null);

    private final String _defaultPropertyName;

    JsonTypeInfo$Id(String var3) {
        this._defaultPropertyName = var3;
    }

    public String getDefaultPropertyName() {
        return this._defaultPropertyName;
    }
}

