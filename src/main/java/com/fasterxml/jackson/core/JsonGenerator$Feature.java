package com.fasterxml.jackson.core;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum JsonGenerator$Feature {
    AUTO_CLOSE_TARGET(true),
    AUTO_CLOSE_JSON_CONTENT(true),
    QUOTE_FIELD_NAMES(true),
    QUOTE_NON_NUMERIC_NUMBERS(true),
    WRITE_NUMBERS_AS_STRINGS(false),
    FLUSH_PASSED_TO_STREAM(true),
    ESCAPE_NON_ASCII(false);

    private final boolean _defaultState;
    private final int _mask = 1 << this.ordinal();

    public static int collectDefaults() {
        int var0 = 0;

        for (JsonGenerator$Feature var4 : values()) {
            if (var4.enabledByDefault()) {
                var0 |= var4.getMask();
            }
        }

        return var0;
    }

    JsonGenerator$Feature(boolean var3) {
        this._defaultState = var3;
    }

    public boolean enabledByDefault() {
        return this._defaultState;
    }

    public int getMask() {
        return this._mask;
    }
}

