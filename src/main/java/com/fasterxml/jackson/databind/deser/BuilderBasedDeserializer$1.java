package com.fasterxml.jackson.databind.deser;

import com.fasterxml.jackson.core.JsonParser$NumberType;
import com.fasterxml.jackson.core.JsonToken;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class BuilderBasedDeserializer$1 {
    static {
        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonParser$NumberType[JsonParser$NumberType.INT.ordinal()] = 1;
        } catch (NoSuchFieldError var13) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonParser$NumberType[JsonParser$NumberType.LONG.ordinal()] = 2;
        } catch (NoSuchFieldError var12) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonParser$NumberType[JsonParser$NumberType.FLOAT.ordinal()] = 3;
        } catch (NoSuchFieldError var11) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonParser$NumberType[JsonParser$NumberType.DOUBLE.ordinal()] = 4;
        } catch (NoSuchFieldError var10) {
        }

        $SwitchMap$com$fasterxml$jackson$core$JsonToken = new int[JsonToken.values().length];

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.VALUE_STRING.ordinal()] = 1;
        } catch (NoSuchFieldError var9) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.VALUE_NUMBER_INT.ordinal()] = 2;
        } catch (NoSuchFieldError var8) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.VALUE_NUMBER_FLOAT.ordinal()] = 3;
        } catch (NoSuchFieldError var7) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.VALUE_EMBEDDED_OBJECT.ordinal()] = 4;
        } catch (NoSuchFieldError var6) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.VALUE_TRUE.ordinal()] = 5;
        } catch (NoSuchFieldError var5) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.VALUE_FALSE.ordinal()] = 6;
        } catch (NoSuchFieldError var4) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.START_ARRAY.ordinal()] = 7;
        } catch (NoSuchFieldError var3) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.FIELD_NAME.ordinal()] = 8;
        } catch (NoSuchFieldError var2) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.END_OBJECT.ordinal()] = 9;
        } catch (NoSuchFieldError var1) {
        }
    }
}

