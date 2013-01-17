package com.fasterxml.jackson.core.io;

import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class MergedStream extends InputStream {
    protected final IOContext _context;
    final InputStream _in;
    byte[] _buffer;
    int _ptr;
    final int _end;

    public MergedStream(IOContext var1, InputStream var2, byte[] var3, int var4, int var5) {
        this._context = var1;
        this._in = var2;
        this._buffer = var3;
        this._ptr = var4;
        this._end = var5;
    }

    @Override
    public int available() {
        return this._buffer != null ? this._end - this._ptr : this._in.available();
    }

    @Override
    public void close() {
        this.freeMergedBuffer();
        this._in.close();
    }

    @Override
    public void mark(int var1) {
        if (this._buffer == null) {
            this._in.mark(var1);
        }
    }

    @Override
    public boolean markSupported() {
        return this._buffer == null && this._in.markSupported();
    }

    @Override
    public int read() {
        if (this._buffer != null) {
            int var1 = this._buffer[this._ptr++] & 255;
            if (this._ptr >= this._end) {
                this.freeMergedBuffer();
            }

            return var1;
        } else {
            return this._in.read();
        }
    }

    @Override
    public int read(byte[] var1) {
        return this.read(var1, 0, var1.length);
    }

    @Override
    public int read(byte[] var1, int var2, int var3) {
        if (this._buffer != null) {
            int var4 = this._end - this._ptr;
            if (var3 > var4) {
                var3 = var4;
            }

            System.arraycopy(this._buffer, this._ptr, var1, var2, var3);
            this._ptr += var3;
            if (this._ptr >= this._end) {
                this.freeMergedBuffer();
            }

            return var3;
        } else {
            return this._in.read(var1, var2, var3);
        }
    }

    @Override
    public void reset() {
        if (this._buffer == null) {
            this._in.reset();
        }
    }

    @Override
    public long skip(long var1) {
        long var3 = 0L;
        if (this._buffer != null) {
            int var5 = this._end - this._ptr;
            if (var5 > var1) {
                this._ptr += (int)var1;
                return var1;
            }

            this.freeMergedBuffer();
            var3 += var5;
            var1 -= var5;
        }

        if (var1 > 0L) {
            var3 += this._in.skip(var1);
        }

        return var3;
    }

    private void freeMergedBuffer() {
        byte[] var1 = this._buffer;
        if (var1 != null) {
            this._buffer = null;
            if (this._context != null) {
                this._context.releaseReadIOBuffer(var1);
            }
        }
    }
}

