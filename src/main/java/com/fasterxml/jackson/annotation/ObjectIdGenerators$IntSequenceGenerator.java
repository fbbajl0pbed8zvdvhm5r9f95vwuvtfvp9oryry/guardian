package com.fasterxml.jackson.annotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ObjectIdGenerators$IntSequenceGenerator extends ObjectIdGenerators$Base<Integer> {
    protected int _nextValue;

    public ObjectIdGenerators$IntSequenceGenerator() {
        this(Object.class, -1);
    }

    public ObjectIdGenerators$IntSequenceGenerator(Class<?> var1, int var2) {
        super(var1);
        this._nextValue = var2;
    }

    protected int initialValue() {
        return 1;
    }

    @Override
    public ObjectIdGenerator<Integer> forScope(Class<?> var1) {
        return this._scope == var1 ? this : new ObjectIdGenerators$IntSequenceGenerator(var1, this._nextValue);
    }

    @Override
    public ObjectIdGenerator<Integer> newForSerialization(Object var1) {
        return new ObjectIdGenerators$IntSequenceGenerator(this._scope, this.initialValue());
    }

    @Override
    public ObjectIdGenerator$IdKey key(Object var1) {
        return new ObjectIdGenerator$IdKey(this.getClass(), this._scope, var1);
    }

    public Integer generateId(Object var1) {
        int var2 = this._nextValue++;
        return var2;
    }
}

