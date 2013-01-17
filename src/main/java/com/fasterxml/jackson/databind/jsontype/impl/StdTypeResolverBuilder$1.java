package com.fasterxml.jackson.databind.jsontype.impl;

import com.fasterxml.jackson.annotation.JsonTypeInfo$As;
import com.fasterxml.jackson.annotation.JsonTypeInfo$Id;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class StdTypeResolverBuilder$1 {
    static {
        try {
            $SwitchMap$com$fasterxml$jackson$annotation$JsonTypeInfo$Id[JsonTypeInfo$Id.CLASS.ordinal()] = 1;
        } catch (NoSuchFieldError var9) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$annotation$JsonTypeInfo$Id[JsonTypeInfo$Id.MINIMAL_CLASS.ordinal()] = 2;
        } catch (NoSuchFieldError var8) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$annotation$JsonTypeInfo$Id[JsonTypeInfo$Id.NAME.ordinal()] = 3;
        } catch (NoSuchFieldError var7) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$annotation$JsonTypeInfo$Id[JsonTypeInfo$Id.NONE.ordinal()] = 4;
        } catch (NoSuchFieldError var6) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$annotation$JsonTypeInfo$Id[JsonTypeInfo$Id.CUSTOM.ordinal()] = 5;
        } catch (NoSuchFieldError var5) {
        }

        $SwitchMap$com$fasterxml$jackson$annotation$JsonTypeInfo$As = new int[JsonTypeInfo$As.values().length];

        try {
            $SwitchMap$com$fasterxml$jackson$annotation$JsonTypeInfo$As[JsonTypeInfo$As.WRAPPER_ARRAY.ordinal()] = 1;
        } catch (NoSuchFieldError var4) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$annotation$JsonTypeInfo$As[JsonTypeInfo$As.PROPERTY.ordinal()] = 2;
        } catch (NoSuchFieldError var3) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$annotation$JsonTypeInfo$As[JsonTypeInfo$As.WRAPPER_OBJECT.ordinal()] = 3;
        } catch (NoSuchFieldError var2) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$annotation$JsonTypeInfo$As[JsonTypeInfo$As.EXTERNAL_PROPERTY.ordinal()] = 4;
        } catch (NoSuchFieldError var1) {
        }
    }
}

