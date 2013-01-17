package com.fasterxml.jackson.annotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class ObjectIdGenerator {
    public abstract Class getScope();

    public abstract boolean canUseFor(ObjectIdGenerator objectIdGenerator);

    public abstract ObjectIdGenerator forScope(Class class_);

    public abstract ObjectIdGenerator newForSerialization(Object object);

    public abstract ObjectIdGenerator$IdKey key(Object object);

    public abstract Object generateId(Object object);
}

