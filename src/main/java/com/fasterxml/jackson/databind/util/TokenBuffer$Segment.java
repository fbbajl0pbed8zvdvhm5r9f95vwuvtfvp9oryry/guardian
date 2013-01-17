package com.fasterxml.jackson.databind.util;

import com.fasterxml.jackson.core.JsonToken;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class TokenBuffer$Segment {
    public static final int TOKENS_PER_SEGMENT = 16;
    private static final JsonToken[] TOKEN_TYPES_BY_INDEX = new JsonToken[16];
    protected TokenBuffer$Segment _next;
    protected long _tokenTypes;
    protected final Object[] _tokens = new Object[16];

    public JsonToken type(int var1) {
        long var2 = this._tokenTypes;
        if (var1 > 0) {
            var2 >>= var1 << 2;
        }

        int var4 = (int)var2 & 15;
        return TOKEN_TYPES_BY_INDEX[var4];
    }

    public int rawType(int var1) {
        long var2 = this._tokenTypes;
        if (var1 > 0) {
            var2 >>= var1 << 2;
        }

        return (int)var2 & 15;
    }

    public Object get(int var1) {
        return this._tokens[var1];
    }

    public TokenBuffer$Segment next() {
        return this._next;
    }

    public TokenBuffer$Segment append(int var1, JsonToken var2) {
        if (var1 < 16) {
            this.set(var1, var2);
            return null;
        } else {
            this._next = new TokenBuffer$Segment();
            this._next.set(0, var2);
            return this._next;
        }
    }

    public TokenBuffer$Segment append(int var1, JsonToken var2, Object var3) {
        if (var1 < 16) {
            this.set(var1, var2, var3);
            return null;
        } else {
            this._next = new TokenBuffer$Segment();
            this._next.set(0, var2, var3);
            return this._next;
        }
    }

    public TokenBuffer$Segment appendRaw(int var1, int var2, Object var3) {
        if (var1 < 16) {
            this.set(var1, var2, var3);
            return null;
        } else {
            this._next = new TokenBuffer$Segment();
            this._next.set(0, var2, var3);
            return this._next;
        }
    }

    public void set(int var1, JsonToken var2) {
        long var3 = var2.ordinal();
        if (var1 > 0) {
            var3 <<= var1 << 2;
        }

        this._tokenTypes |= var3;
    }

    public void set(int var1, JsonToken var2, Object var3) {
        this._tokens[var1] = var3;
        long var4 = var2.ordinal();
        if (var1 > 0) {
            var4 <<= var1 << 2;
        }

        this._tokenTypes |= var4;
    }

    private void set(int var1, int var2, Object var3) {
        this._tokens[var1] = var3;
        long var4 = var2;
        if (var1 > 0) {
            var4 <<= var1 << 2;
        }

        this._tokenTypes |= var4;
    }

    static {
        JsonToken[] var0 = JsonToken.values();
        System.arraycopy(var0, 1, TOKEN_TYPES_BY_INDEX, 1, Math.min(15, var0.length - 1));
    }
}

