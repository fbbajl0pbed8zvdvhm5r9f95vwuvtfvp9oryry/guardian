package com.fasterxml.jackson.databind.ser;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class FilterProvider {
    public abstract BeanPropertyFilter findFilter(Object object);
}

