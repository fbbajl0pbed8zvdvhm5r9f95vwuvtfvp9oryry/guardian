package com.fasterxml.jackson.annotation;

import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ObjectIdGenerators$UUIDGenerator extends ObjectIdGenerators$Base {
    public ObjectIdGenerators$UUIDGenerator() {
        this(Object.class);
    }

    private ObjectIdGenerators$UUIDGenerator(Class var1) {
        super(Object.class);
    }

    @Override
    public ObjectIdGenerator forScope(Class var1) {
        return this;
    }

    @Override
    public ObjectIdGenerator newForSerialization(Object var1) {
        return this;
    }

    public UUID generateId(Object var1) {
        return UUID.randomUUID();
    }

    @Override
    public ObjectIdGenerator$IdKey key(Object var1) {
        return new ObjectIdGenerator$IdKey(this.getClass(), null, var1);
    }

    @Override
    public boolean canUseFor(ObjectIdGenerator var1) {
        return var1.getClass() == this.getClass();
    }
}

