package com.fasterxml.jackson.annotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ObjectIdGenerator$IdKey {
    private final Class<?> type;
    private final Class<?> scope;
    private final Object key;
    private final int hashCode;

    public ObjectIdGenerator$IdKey(Class<?> var1, Class<?> var2, Object var3) {
        this.type = var1;
        this.scope = var2;
        this.key = var3;
        int var4 = var3.hashCode() + var1.getName().hashCode();
        if (var2 != null) {
            var4 ^= var2.getName().hashCode();
        }

        this.hashCode = var4;
    }

    @Override
    public int hashCode() {
        return this.hashCode;
    }

    @Override
    public boolean equals(Object var1) {
        if (var1 == this) {
            return true;
        }

        if (var1 == null) {
            return false;
        }

        if (var1.getClass() != this.getClass()) {
            return false;
        }

        ObjectIdGenerator$IdKey var2 = (ObjectIdGenerator$IdKey)var1;
        return var2.key.equals(this.key) && var2.type == this.type && var2.scope == this.scope;
    }
}

