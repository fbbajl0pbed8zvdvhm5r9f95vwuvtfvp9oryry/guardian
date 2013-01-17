package com.fasterxml.jackson.core;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum JsonFactory$Feature {
    INTERN_FIELD_NAMES(true),
    CANONICALIZE_FIELD_NAMES(true);

    private final boolean _defaultState;

    public static int collectDefaults() {
        int var0 = 0;

        for (JsonFactory$Feature var4 : values()) {
            if (var4.enabledByDefault()) {
                var0 |= var4.getMask();
            }
        }

        return var0;
    }

    JsonFactory$Feature(boolean var3) {
        this._defaultState = var3;
    }

    public boolean enabledByDefault() {
        return this._defaultState;
    }

    public boolean enabledIn(int var1) {
        return (var1 & this.getMask()) != 0;
    }

    public int getMask() {
        return 1 << this.ordinal();
    }
}

