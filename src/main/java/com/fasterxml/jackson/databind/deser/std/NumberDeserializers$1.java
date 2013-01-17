package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser$NumberType;
import com.fasterxml.jackson.core.JsonToken;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class NumberDeserializers$1 {
    static {
        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonParser$NumberType[JsonParser$NumberType.INT.ordinal()] = 1;
        } catch (NoSuchFieldError var5) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonParser$NumberType[JsonParser$NumberType.LONG.ordinal()] = 2;
        } catch (NoSuchFieldError var4) {
        }

        $SwitchMap$com$fasterxml$jackson$core$JsonToken = new int[JsonToken.values().length];

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.VALUE_NUMBER_INT.ordinal()] = 1;
        } catch (NoSuchFieldError var3) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.VALUE_NUMBER_FLOAT.ordinal()] = 2;
        } catch (NoSuchFieldError var2) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonToken[JsonToken.VALUE_STRING.ordinal()] = 3;
        } catch (NoSuchFieldError var1) {
        }
    }
}

