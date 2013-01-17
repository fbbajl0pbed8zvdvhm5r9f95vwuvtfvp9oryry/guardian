package com.fasterxml.jackson.core.io;

import com.fasterxml.jackson.core.SerializableString;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SerializedString implements SerializableString {
    protected final String _value;
    protected byte[] _quotedUTF8Ref;
    protected byte[] _unquotedUTF8Ref;
    protected char[] _quotedChars;

    public SerializedString(String var1) {
        this._value = var1;
    }

    @Override
    public final String getValue() {
        return this._value;
    }

    @Override
    public final int charLength() {
        return this._value.length();
    }

    @Override
    public final char[] asQuotedChars() {
        char[] var1 = this._quotedChars;
        if (var1 == null) {
            var1 = JsonStringEncoder.getInstance().quoteAsString(this._value);
            this._quotedChars = var1;
        }

        return var1;
    }

    @Override
    public final byte[] asUnquotedUTF8() {
        byte[] var1 = this._unquotedUTF8Ref;
        if (var1 == null) {
            var1 = JsonStringEncoder.getInstance().encodeAsUTF8(this._value);
            this._unquotedUTF8Ref = var1;
        }

        return var1;
    }

    @Override
    public final byte[] asQuotedUTF8() {
        byte[] var1 = this._quotedUTF8Ref;
        if (var1 == null) {
            var1 = JsonStringEncoder.getInstance().quoteAsUTF8(this._value);
            this._quotedUTF8Ref = var1;
        }

        return var1;
    }

    @Override
    public int appendQuotedUTF8(byte[] var1, int var2) {
        byte[] var3 = this._quotedUTF8Ref;
        if (var3 == null) {
            var3 = JsonStringEncoder.getInstance().quoteAsUTF8(this._value);
            this._quotedUTF8Ref = var3;
        }

        int var4 = var3.length;
        if (var2 + var4 > var1.length) {
            return -1;
        }

        System.arraycopy(var3, 0, var1, var2, var4);
        return var4;
    }

    @Override
    public int appendQuoted(char[] var1, int var2) {
        char[] var3 = this._quotedChars;
        if (var3 == null) {
            var3 = JsonStringEncoder.getInstance().quoteAsString(this._value);
            this._quotedChars = var3;
        }

        int var4 = var3.length;
        if (var2 + var4 > var1.length) {
            return -1;
        }

        System.arraycopy(var3, 0, var1, var2, var4);
        return var4;
    }

    @Override
    public int appendUnquotedUTF8(byte[] var1, int var2) {
        byte[] var3 = this._unquotedUTF8Ref;
        if (var3 == null) {
            var3 = JsonStringEncoder.getInstance().encodeAsUTF8(this._value);
            this._unquotedUTF8Ref = var3;
        }

        int var4 = var3.length;
        if (var2 + var4 > var1.length) {
            return -1;
        }

        System.arraycopy(var3, 0, var1, var2, var4);
        return var4;
    }

    @Override
    public int appendUnquoted(char[] var1, int var2) {
        String var3 = this._value;
        int var4 = var3.length();
        if (var2 + var4 > var1.length) {
            return -1;
        }

        var3.getChars(0, var4, var1, var2);
        return var4;
    }

    @Override
    public int writeQuotedUTF8(OutputStream var1) {
        byte[] var2 = this._quotedUTF8Ref;
        if (var2 == null) {
            var2 = JsonStringEncoder.getInstance().quoteAsUTF8(this._value);
            this._quotedUTF8Ref = var2;
        }

        int var3 = var2.length;
        var1.write(var2, 0, var3);
        return var3;
    }

    @Override
    public int writeUnquotedUTF8(OutputStream var1) {
        byte[] var2 = this._unquotedUTF8Ref;
        if (var2 == null) {
            var2 = JsonStringEncoder.getInstance().encodeAsUTF8(this._value);
            this._unquotedUTF8Ref = var2;
        }

        int var3 = var2.length;
        var1.write(var2, 0, var3);
        return var3;
    }

    @Override
    public int putQuotedUTF8(ByteBuffer var1) {
        byte[] var2 = this._quotedUTF8Ref;
        if (var2 == null) {
            var2 = JsonStringEncoder.getInstance().quoteAsUTF8(this._value);
            this._quotedUTF8Ref = var2;
        }

        int var3 = var2.length;
        if (var3 > var1.remaining()) {
            return -1;
        }

        var1.put(var2, 0, var3);
        return var3;
    }

    @Override
    public int putUnquotedUTF8(ByteBuffer var1) {
        byte[] var2 = this._unquotedUTF8Ref;
        if (var2 == null) {
            var2 = JsonStringEncoder.getInstance().encodeAsUTF8(this._value);
            this._unquotedUTF8Ref = var2;
        }

        int var3 = var2.length;
        if (var3 > var1.remaining()) {
            return -1;
        }

        var1.put(var2, 0, var3);
        return var3;
    }

    @Override
    public final String toString() {
        return this._value;
    }

    @Override
    public final int hashCode() {
        return this._value.hashCode();
    }

    @Override
    public final boolean equals(Object var1) {
        if (var1 == this) {
            return true;
        } else if (var1 != null && var1.getClass() == this.getClass()) {
            SerializedString var2 = (SerializedString)var1;
            return this._value.equals(var2._value);
        } else {
            return false;
        }
    }
}

