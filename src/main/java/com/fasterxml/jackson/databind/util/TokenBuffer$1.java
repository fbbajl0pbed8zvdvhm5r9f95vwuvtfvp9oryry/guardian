package com.fasterxml.jackson.databind.util;

import com.fasterxml.jackson.core.JsonParser$NumberType;
import com.fasterxml.jackson.core.JsonToken;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class TokenBuffer$1 {
    static {
        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonParser$NumberType[JsonParser$NumberType.INT.ordinal()] = 1;
        } catch (NoSuchFieldError var17) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonParser$NumberType[JsonParser$NumberType.BIG_INTEGER.ordinal()] = 2;
        } catch (NoSuchFieldError var16) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonParser$NumberType[JsonParser$NumberType.BIG_DECIMAL.ordinal()] = 3;
        } catch (NoSuchFieldError var15) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonParser$NumberType[JsonParser$NumberType.FLOAT.ordinal()] = 4;
        } catch (NoSuchFieldError var14) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonParser$NumberType[JsonParser$NumberType.LONG.ordinal()] = 5;
        } catch (NoSuchFieldError var13) {
        }

        $SwitchMap$com$fasterxml$jackson$core$JsonToken = new int[JsonToken.values().length];

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.START_OBJECT.ordinal()] = 1;
        } catch (NoSuchFieldError var12) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.END_OBJECT.ordinal()] = 2;
        } catch (NoSuchFieldError var11) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.START_ARRAY.ordinal()] = 3;
        } catch (NoSuchFieldError var10) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.END_ARRAY.ordinal()] = 4;
        } catch (NoSuchFieldError var9) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.FIELD_NAME.ordinal()] = 5;
        } catch (NoSuchFieldError var8) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.VALUE_STRING.ordinal()] = 6;
        } catch (NoSuchFieldError var7) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.VALUE_NUMBER_INT.ordinal()] = 7;
        } catch (NoSuchFieldError var6) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.VALUE_NUMBER_FLOAT.ordinal()] = 8;
        } catch (NoSuchFieldError var5) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.VALUE_TRUE.ordinal()] = 9;
        } catch (NoSuchFieldError var4) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.VALUE_FALSE.ordinal()] = 10;
        } catch (NoSuchFieldError var3) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.VALUE_NULL.ordinal()] = 11;
        } catch (NoSuchFieldError var2) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.VALUE_EMBEDDED_OBJECT.ordinal()] = 12;
        } catch (NoSuchFieldError var1) {
        }
    }
}

