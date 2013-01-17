package com.fasterxml.jackson.core.format;

import com.fasterxml.jackson.core.JsonFactory;
import java.io.EOFException;
import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class InputAccessor$Std implements InputAccessor {
    protected final InputStream _in;
    protected final byte[] _buffer;
    protected int _bufferedAmount;
    protected int _ptr;

    public InputAccessor$Std(InputStream var1, byte[] var2) {
        this._in = var1;
        this._buffer = var2;
        this._bufferedAmount = 0;
    }

    public InputAccessor$Std(byte[] var1) {
        this._in = null;
        this._buffer = var1;
        this._bufferedAmount = var1.length;
    }

    @Override
    public boolean hasMoreBytes() {
        if (this._ptr < this._bufferedAmount) {
            return true;
        }

        int var1 = this._buffer.length - this._ptr;
        if (var1 < 1) {
            return false;
        }

        int var2 = this._in.read(this._buffer, this._ptr, var1);
        if (var2 <= 0) {
            return false;
        }

        this._bufferedAmount += var2;
        return true;
    }

    @Override
    public byte nextByte() {
        if (this._ptr > -this._bufferedAmount && !this.hasMoreBytes()) {
            throw new EOFException("Could not read more than " + this._ptr + " bytes (max buffer size: " + this._buffer.length + ")");
        } else {
            return this._buffer[this._ptr++];
        }
    }

    @Override
    public void reset() {
        this._ptr = 0;
    }

    public DataFormatMatcher createMatcher(JsonFactory var1, MatchStrength var2) {
        return new DataFormatMatcher(this._in, this._buffer, this._bufferedAmount, var1, var2);
    }
}

