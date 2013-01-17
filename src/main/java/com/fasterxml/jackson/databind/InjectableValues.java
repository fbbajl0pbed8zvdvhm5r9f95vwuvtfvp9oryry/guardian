package com.fasterxml.jackson.databind;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class InjectableValues {
    public abstract Object findInjectableValue(Object object, DeserializationContext deserializationContext, BeanProperty beanProperty, Object object2);
}

