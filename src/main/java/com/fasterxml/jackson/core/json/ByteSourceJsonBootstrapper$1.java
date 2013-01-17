package com.fasterxml.jackson.core.json;

import com.fasterxml.jackson.core.JsonEncoding;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class ByteSourceJsonBootstrapper$1 {
    static {
        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonEncoding[JsonEncoding.UTF32_BE.ordinal()] = 1;
        } catch (NoSuchFieldError var5) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonEncoding[JsonEncoding.UTF32_LE.ordinal()] = 2;
        } catch (NoSuchFieldError var4) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonEncoding[JsonEncoding.UTF16_BE.ordinal()] = 3;
        } catch (NoSuchFieldError var3) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonEncoding[JsonEncoding.UTF16_LE.ordinal()] = 4;
        } catch (NoSuchFieldError var2) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$core$JsonEncoding[JsonEncoding.UTF8.ordinal()] = 5;
        } catch (NoSuchFieldError var1) {
        }
    }
}

