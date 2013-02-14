package com.fasterxml.jackson.annotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class ObjectIdGenerator<T> {
    public abstract Class<?> getScope();

    public abstract boolean canUseFor(ObjectIdGenerator<?> objectIdGenerator);

    public abstract ObjectIdGenerator<T> forScope(Class<?> class_);

    public abstract ObjectIdGenerator<T> newForSerialization(Object object);

    public abstract ObjectIdGenerator$IdKey key(Object object);

    public abstract T generateId(Object object);
}

