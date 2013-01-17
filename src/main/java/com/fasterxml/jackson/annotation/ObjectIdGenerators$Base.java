package com.fasterxml.jackson.annotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
abstract class ObjectIdGenerators$Base extends ObjectIdGenerator {
    protected final Class _scope;

    protected ObjectIdGenerators$Base(Class var1) {
        this._scope = var1;
    }

    @Override
    public final Class getScope() {
        return this._scope;
    }

    @Override
    public boolean canUseFor(ObjectIdGenerator var1) {
        return var1.getClass() == this.getClass() && var1.getScope() == this._scope;
    }

    @Override
    public abstract Object generateId(Object object);
}

