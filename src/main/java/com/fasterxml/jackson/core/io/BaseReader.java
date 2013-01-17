package com.fasterxml.jackson.core.io;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
abstract class BaseReader extends Reader {
    protected static final int LAST_VALID_UNICODE_CHAR = 1114111;
    protected static final char NULL_CHAR = '\u0000';
    protected static final char NULL_BYTE = '\u0000';
    protected final IOContext _context;
    protected InputStream _in;
    protected byte[] _buffer;
    protected int _ptr;
    protected int _length;
    protected char[] _tmpBuf = null;

    protected BaseReader(IOContext var1, InputStream var2, byte[] var3, int var4, int var5) {
        this._context = var1;
        this._in = var2;
        this._buffer = var3;
        this._ptr = var4;
        this._length = var5;
    }

    @Override
    public void close() {
        InputStream var1 = this._in;
        if (var1 != null) {
            this._in = null;
            this.freeBuffers();
            var1.close();
        }
    }

    @Override
    public int read() {
        if (this._tmpBuf == null) {
            this._tmpBuf = new char[1];
        }

        return this.read(this._tmpBuf, 0, 1) < 1 ? -1 : this._tmpBuf[0];
    }

    public final void freeBuffers() {
        byte[] var1 = this._buffer;
        if (var1 != null) {
            this._buffer = null;
            this._context.releaseReadIOBuffer(var1);
        }
    }

    protected void reportBounds(char[] var1, int var2, int var3) {
        throw new ArrayIndexOutOfBoundsException("read(buf," + var2 + "," + var3 + "), cbuf[" + var1.length + "]");
    }

    protected void reportStrangeStream() {
        throw new IOException("Strange I/O stream, returned 0 bytes on read");
    }
}

