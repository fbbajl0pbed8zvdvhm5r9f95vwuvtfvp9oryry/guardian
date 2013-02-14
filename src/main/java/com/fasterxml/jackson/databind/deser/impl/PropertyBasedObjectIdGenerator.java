package com.fasterxml.jackson.databind.deser.impl;

import com.fasterxml.jackson.annotation.ObjectIdGenerator;
import com.fasterxml.jackson.annotation.ObjectIdGenerator$IdKey;
import com.fasterxml.jackson.annotation.ObjectIdGenerators$PropertyGenerator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class PropertyBasedObjectIdGenerator extends ObjectIdGenerators$PropertyGenerator {
    public PropertyBasedObjectIdGenerator(Class<?> var1) {
        super(var1);
    }

    @Override
    public Object generateId(Object var1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ObjectIdGenerator<Object> forScope(Class<?> var1) {
        return var1 == this._scope ? this : new PropertyBasedObjectIdGenerator(var1);
    }

    @Override
    public ObjectIdGenerator<Object> newForSerialization(Object var1) {
        return this;
    }

    @Override
    public ObjectIdGenerator$IdKey key(Object var1) {
        return new ObjectIdGenerator$IdKey(this.getClass(), this._scope, var1);
    }
}

