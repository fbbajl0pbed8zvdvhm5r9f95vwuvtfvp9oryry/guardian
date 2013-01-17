package com.fasterxml.jackson.core.sym;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class Name {
    protected final String _name;
    protected final int _hashCode;

    protected Name(String var1, int var2) {
        this._name = var1;
        this._hashCode = var2;
    }

    public String getName() {
        return this._name;
    }

    public abstract boolean equals(int i);

    public abstract boolean equals(int i, int j);

    public abstract boolean equals(int[] is, int i);

    @Override
    public String toString() {
        return this._name;
    }

    @Override
    public final int hashCode() {
        return this._hashCode;
    }

    @Override
    public boolean equals(Object var1) {
        return var1 == this;
    }
}

