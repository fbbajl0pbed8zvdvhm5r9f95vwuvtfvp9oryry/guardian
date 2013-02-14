package com.fasterxml.jackson.databind.util;

import java.lang.reflect.Array;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ObjectBuffer {
    static final int INITIAL_CHUNK_SIZE = 12;
    static final int SMALL_CHUNK_SIZE = 16384;
    static final int MAX_CHUNK_SIZE = 262144;
    private ObjectBuffer$Node _bufferHead;
    private ObjectBuffer$Node _bufferTail;
    private int _bufferedEntryCount;
    private Object[] _freeBuffer;

    public Object[] resetAndStart() {
        this._reset();
        return this._freeBuffer == null ? new Object[12] : this._freeBuffer;
    }

    public Object[] appendCompletedChunk(Object[] var1) {
        ObjectBuffer$Node var2 = new ObjectBuffer$Node(var1);
        if (this._bufferHead == null) {
            this._bufferHead = this._bufferTail = var2;
        } else {
            this._bufferTail.linkNext(var2);
            this._bufferTail = var2;
        }

        int var3 = var1.length;
        this._bufferedEntryCount += var3;
        if (var3 < 16384) {
            var3 += var3;
        } else {
            var3 += var3 >> 2;
        }

        return new Object[var3];
    }

    public Object[] completeAndClearBuffer(Object[] var1, int var2) {
        int var3 = var2 + this._bufferedEntryCount;
        Object[] var4 = new Object[var3];
        this._copyTo(var4, var3, var1, var2);
        return var4;
    }

    public <T> T[] completeAndClearBuffer(Object[] var1, int var2, Class<T> var3) {
        int var4 = var2 + this._bufferedEntryCount;
        Object[] var5 = (Object[])Array.newInstance(var3, var4);
        this._copyTo(var5, var4, var1, var2);
        this._reset();
        return (T[])var5;
    }

    public void completeAndClearBuffer(Object[] var1, int var2, List<Object> var3) {
        for (ObjectBuffer$Node var4 = this._bufferHead; var4 != null; var4 = var4.next()) {
            Object[] var5 = var4.getData();
            int var6 = 0;

            for (int var7 = var5.length; var6 < var7; var6++) {
                var3.add(var5[var6]);
            }
        }

        for (int var8 = 0; var8 < var2; var8++) {
            var3.add(var1[var8]);
        }
    }

    public int initialCapacity() {
        return this._freeBuffer == null ? 0 : this._freeBuffer.length;
    }

    public int bufferedSize() {
        return this._bufferedEntryCount;
    }

    protected void _reset() {
        if (this._bufferTail != null) {
            this._freeBuffer = this._bufferTail.getData();
        }

        this._bufferHead = this._bufferTail = null;
        this._bufferedEntryCount = 0;
    }

    protected final void _copyTo(Object var1, int var2, Object[] var3, int var4) {
        int var5 = 0;

        for (ObjectBuffer$Node var6 = this._bufferHead; var6 != null; var6 = var6.next()) {
            Object[] var7 = var6.getData();
            int var8 = var7.length;
            System.arraycopy(var7, 0, var1, var5, var8);
            var5 += var8;
        }

        System.arraycopy(var3, 0, var1, var5, var4);
        var5 += var4;
        if (var5 != var2) {
            throw new IllegalStateException("Should have gotten " + var2 + " entries, got " + var5);
        }
    }
}

