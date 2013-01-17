package com.fasterxml.jackson.core.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BufferRecycler {
    public static final int DEFAULT_WRITE_CONCAT_BUFFER_LEN = 2000;
    protected final byte[][] _byteBuffers = new byte[BufferRecycler$ByteBufferType.values().length][];
    protected final char[][] _charBuffers = new char[BufferRecycler$CharBufferType.values().length][];

    public final byte[] allocByteBuffer(BufferRecycler$ByteBufferType var1) {
        int var2 = var1.ordinal();
        byte[] var3 = this._byteBuffers[var2];
        if (var3 == null) {
            var3 = this.balloc(BufferRecycler$ByteBufferType.access$000(var1));
        } else {
            this._byteBuffers[var2] = null;
        }

        return var3;
    }

    public final void releaseByteBuffer(BufferRecycler$ByteBufferType var1, byte[] var2) {
        this._byteBuffers[var1.ordinal()] = var2;
    }

    public final char[] allocCharBuffer(BufferRecycler$CharBufferType var1) {
        return this.allocCharBuffer(var1, 0);
    }

    public final char[] allocCharBuffer(BufferRecycler$CharBufferType var1, int var2) {
        if (BufferRecycler$CharBufferType.access$100(var1) > var2) {
            var2 = BufferRecycler$CharBufferType.access$100(var1);
        }

        int var3 = var1.ordinal();
        char[] var4 = this._charBuffers[var3];
        if (var4 != null && var4.length >= var2) {
            this._charBuffers[var3] = null;
        } else {
            var4 = this.calloc(var2);
        }

        return var4;
    }

    public final void releaseCharBuffer(BufferRecycler$CharBufferType var1, char[] var2) {
        this._charBuffers[var1.ordinal()] = var2;
    }

    private final byte[] balloc(int var1) {
        return new byte[var1];
    }

    private final char[] calloc(int var1) {
        return new char[var1];
    }
}

