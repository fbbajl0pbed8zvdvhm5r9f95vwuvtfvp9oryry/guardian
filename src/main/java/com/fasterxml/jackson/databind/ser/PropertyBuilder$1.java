package com.fasterxml.jackson.databind.ser;

import com.fasterxml.jackson.annotation.JsonInclude$Include;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class PropertyBuilder$1 {
    static {
        try {
            $SwitchMap$com$fasterxml$jackson$annotation$JsonInclude$Include[JsonInclude$Include.NON_DEFAULT.ordinal()] = 1;
        } catch (NoSuchFieldError var4) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$annotation$JsonInclude$Include[JsonInclude$Include.NON_EMPTY.ordinal()] = 2;
        } catch (NoSuchFieldError var3) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$annotation$JsonInclude$Include[JsonInclude$Include.NON_NULL.ordinal()] = 3;
        } catch (NoSuchFieldError var2) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$annotation$JsonInclude$Include[JsonInclude$Include.ALWAYS.ordinal()] = 4;
        } catch (NoSuchFieldError var1) {
        }
    }
}

