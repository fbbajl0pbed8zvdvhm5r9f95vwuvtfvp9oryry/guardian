package com.fasterxml.jackson.core;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum JsonParser$Feature {
    AUTO_CLOSE_SOURCE(true),
    ALLOW_COMMENTS(false),
    ALLOW_UNQUOTED_FIELD_NAMES(false),
    ALLOW_SINGLE_QUOTES(false),
    ALLOW_UNQUOTED_CONTROL_CHARS(false),
    ALLOW_BACKSLASH_ESCAPING_ANY_CHARACTER(false),
    ALLOW_NUMERIC_LEADING_ZEROS(false),
    ALLOW_NON_NUMERIC_NUMBERS(false);

    private final boolean _defaultState;

    public static int collectDefaults() {
        int var0 = 0;

        for (JsonParser$Feature var4 : values()) {
            if (var4.enabledByDefault()) {
                var0 |= var4.getMask();
            }
        }

        return var0;
    }

    JsonParser$Feature(boolean var3) {
        this._defaultState = var3;
    }

    public boolean enabledByDefault() {
        return this._defaultState;
    }

    public int getMask() {
        return 1 << this.ordinal();
    }
}

