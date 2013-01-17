package com.fasterxml.jackson.core.io;

import java.io.CharConversionException;
import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class UTF32Reader extends BaseReader {
    final boolean mBigEndian;
    char mSurrogate = 0;
    int mCharCount = 0;
    int mByteCount = 0;

    public UTF32Reader(IOContext var1, InputStream var2, byte[] var3, int var4, int var5, boolean var6) {
        super(var1, var2, var3, var4, var5);
        this.mBigEndian = var6;
    }

    @Override
    public int read(char[] var1, int var2, int var3) {
        if (this._buffer == null) {
            return -1;
        }

        if (var3 < 1) {
            return var3;
        }

        if (var2 < 0 || var2 + var3 > var1.length) {
            this.reportBounds(var1, var2, var3);
        }

        var3 += var2;
        int var4 = var2;
        if (this.mSurrogate != 0) {
            var1[var4++] = this.mSurrogate;
            this.mSurrogate = 0;
        } else {
            int var5 = this._length - this._ptr;
            if (var5 < 4 && !this.loadMore(var5)) {
                return -1;
            }
        }

        while (var4 < var3) {
            int var9 = this._ptr;
            int var6;
            if (this.mBigEndian) {
                var6 = this._buffer[var9] << 24 | (this._buffer[var9 + 1] & 255) << 16 | (this._buffer[var9 + 2] & 255) << 8 | this._buffer[var9 + 3] & 255;
            } else {
                var6 = this._buffer[var9] & 255 | (this._buffer[var9 + 1] & 255) << 8 | (this._buffer[var9 + 2] & 255) << 16 | this._buffer[var9 + 3] << 24;
            }

            this._ptr += 4;
            if (var6 > 65535) {
                if (var6 > 1114111) {
                    this.reportInvalid(var6, var4 - var2, "(above " + Integer.toHexString(1114111) + ") ");
                }

                var6 -= 65536;
                var1[var4++] = (char)(55296 + (var6 >> 10));
                var6 = 56320 | var6 & 1023;
                if (var4 >= var3) {
                    this.mSurrogate = (char)var6;
                    break;
                }
            }

            var1[var4++] = (char)var6;
            if (this._ptr >= this._length) {
                break;
            }
        }

        var3 = var4 - var2;
        this.mCharCount += var3;
        return var3;
    }

    private void reportUnexpectedEOF(int var1, int var2) {
        int var3 = this.mByteCount + var1;
        int var4 = this.mCharCount;
        throw new CharConversionException(
            "Unexpected EOF in the middle of a 4-byte UTF-32 char: got " + var1 + ", needed " + var2 + ", at char #" + var4 + ", byte #" + var3 + ")"
        );
    }

    private void reportInvalid(int var1, int var2, String var3) {
        int var4 = this.mByteCount + this._ptr - 1;
        int var5 = this.mCharCount + var2;
        throw new CharConversionException("Invalid UTF-32 character 0x" + Integer.toHexString(var1) + var3 + " at char #" + var5 + ", byte #" + var4 + ")");
    }

    private boolean loadMore(int var1) {
        this.mByteCount = this.mByteCount + (this._length - var1);
        if (var1 > 0) {
            if (this._ptr > 0) {
                for (int var2 = 0; var2 < var1; var2++) {
                    this._buffer[var2] = this._buffer[this._ptr + var2];
                }

                this._ptr = 0;
            }

            this._length = var1;
        } else {
            this._ptr = 0;
            int var3 = this._in.read(this._buffer);
            if (var3 < 1) {
                this._length = 0;
                if (var3 < 0) {
                    this.freeBuffers();
                    return false;
                }

                this.reportStrangeStream();
            }

            this._length = var3;
        }

        while (this._length < 4) {
            int var4 = this._in.read(this._buffer, this._length, this._buffer.length - this._length);
            if (var4 < 1) {
                if (var4 < 0) {
                    this.freeBuffers();
                    this.reportUnexpectedEOF(this._length, 4);
                }

                this.reportStrangeStream();
            }

            this._length += var4;
        }

        return true;
    }
}

