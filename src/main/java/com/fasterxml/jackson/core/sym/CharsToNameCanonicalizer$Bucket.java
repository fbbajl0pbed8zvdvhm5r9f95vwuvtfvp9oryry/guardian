package com.fasterxml.jackson.core.sym;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class CharsToNameCanonicalizer$Bucket {
    private final String _symbol;
    private final CharsToNameCanonicalizer$Bucket _next;
    private final int _length;

    public CharsToNameCanonicalizer$Bucket(String var1, CharsToNameCanonicalizer$Bucket var2) {
        this._symbol = var1;
        this._next = var2;
        this._length = var2 == null ? 1 : var2._length + 1;
    }

    public String getSymbol() {
        return this._symbol;
    }

    public CharsToNameCanonicalizer$Bucket getNext() {
        return this._next;
    }

    public int length() {
        return this._length;
    }

    public String find(char[] var1, int var2, int var3) {
        String var4 = this._symbol;
        CharsToNameCanonicalizer$Bucket var5 = this._next;

        while (true) {
            if (var4.length() == var3) {
                int var6 = 0;

                while (var4.charAt(var6) == var1[var2 + var6] && ++var6 < var3) {
                }

                if (var6 == var3) {
                    return var4;
                }
            }

            if (var5 == null) {
                return null;
            }

            var4 = var5.getSymbol();
            var5 = var5.getNext();
        }
    }
}

