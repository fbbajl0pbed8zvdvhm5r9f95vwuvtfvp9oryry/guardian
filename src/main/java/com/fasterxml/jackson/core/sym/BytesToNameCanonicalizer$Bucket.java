package com.fasterxml.jackson.core.sym;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class BytesToNameCanonicalizer$Bucket {
    protected final Name _name;
    protected final BytesToNameCanonicalizer$Bucket _next;
    private final int _length;

    BytesToNameCanonicalizer$Bucket(Name var1, BytesToNameCanonicalizer$Bucket var2) {
        this._name = var1;
        this._next = var2;
        this._length = var2 == null ? 1 : var2._length + 1;
    }

    public int length() {
        return this._length;
    }

    public Name find(int var1, int var2, int var3) {
        if (this._name.hashCode() == var1 && this._name.equals(var2, var3)) {
            return this._name;
        }

        for (BytesToNameCanonicalizer$Bucket var4 = this._next; var4 != null; var4 = var4._next) {
            Name var5 = var4._name;
            if (var5.hashCode() == var1 && var5.equals(var2, var3)) {
                return var5;
            }
        }

        return null;
    }

    public Name find(int var1, int[] var2, int var3) {
        if (this._name.hashCode() == var1 && this._name.equals(var2, var3)) {
            return this._name;
        }

        for (BytesToNameCanonicalizer$Bucket var4 = this._next; var4 != null; var4 = var4._next) {
            Name var5 = var4._name;
            if (var5.hashCode() == var1 && var5.equals(var2, var3)) {
                return var5;
            }
        }

        return null;
    }
}

