package com.fasterxml.jackson.jaxrs.json.cfg;

import com.fasterxml.jackson.jaxrs.json.Annotations;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class MapperConfigurator$1 {
    static {
        try {
            $SwitchMap$com$fasterxml$jackson$jaxrs$json$Annotations[Annotations.JACKSON.ordinal()] = 1;
        } catch (NoSuchFieldError var2) {
        }

        try {
            $SwitchMap$com$fasterxml$jackson$jaxrs$json$Annotations[Annotations.JAXB.ordinal()] = 2;
        } catch (NoSuchFieldError var1) {
        }
    }
}

