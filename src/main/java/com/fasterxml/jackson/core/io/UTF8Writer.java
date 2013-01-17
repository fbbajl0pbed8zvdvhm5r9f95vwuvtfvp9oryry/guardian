package com.fasterxml.jackson.core.io;

import java.io.IOException;
import java.io.OutputStream;
import java.io.Writer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class UTF8Writer extends Writer {
    static final int SURR1_FIRST = 55296;
    static final int SURR1_LAST = 56319;
    static final int SURR2_FIRST = 56320;
    static final int SURR2_LAST = 57343;
    protected final IOContext _context;
    OutputStream _out;
    byte[] _outBuffer;
    final int _outBufferEnd;
    int _outPtr;
    int _surrogate = 0;

    public UTF8Writer(IOContext var1, OutputStream var2) {
        this._context = var1;
        this._out = var2;
        this._outBuffer = var1.allocWriteEncodingBuffer();
        this._outBufferEnd = this._outBuffer.length - 4;
        this._outPtr = 0;
    }

    @Override
    public Writer append(char var1) {
        this.write(var1);
        return this;
    }

    @Override
    public void close() {
        if (this._out != null) {
            if (this._outPtr > 0) {
                this._out.write(this._outBuffer, 0, this._outPtr);
                this._outPtr = 0;
            }

            OutputStream var1 = this._out;
            this._out = null;
            byte[] var2 = this._outBuffer;
            if (var2 != null) {
                this._outBuffer = null;
                this._context.releaseWriteEncodingBuffer(var2);
            }

            var1.close();
            int var3 = this._surrogate;
            this._surrogate = 0;
            if (var3 > 0) {
                this.throwIllegal(var3);
            }
        }
    }

    @Override
    public void flush() {
        if (this._out != null) {
            if (this._outPtr > 0) {
                this._out.write(this._outBuffer, 0, this._outPtr);
                this._outPtr = 0;
            }

            this._out.flush();
        }
    }

    @Override
    public void write(char[] var1) {
        this.write(var1, 0, var1.length);
    }

    @Override
    public void write(char[] var1, int var2, int var3) {
        if (var3 < 2) {
            if (var3 == 1) {
                this.write(var1[var2]);
            }
        } else {
            if (this._surrogate > 0) {
                char var4 = var1[var2++];
                var3--;
                this.write(this.convertSurrogate(var4));
            }

            int var11 = this._outPtr;
            byte[] var5 = this._outBuffer;
            int var6 = this._outBufferEnd;
            var3 += var2;

            while (var2 < var3) {
                if (var11 >= var6) {
                    this._out.write(var5, 0, var11);
                    var11 = 0;
                }

                char var7;
                var7 = var1[var2++];
                label67:
                if (var7 < 128) {
                    var5[var11++] = (byte)var7;
                    int var8 = var3 - var2;
                    int var9 = var6 - var11;
                    if (var8 > var9) {
                        var8 = var9;
                    }

                    for (int var19 = var8 + var2; var2 < var19; var5[var11++] = (byte)var7) {
                        var7 = var1[var2++];
                        if (var7 >= 128) {
                            break label67;
                        }
                    }
                    continue;
                }

                if (var7 < 2048) {
                    var5[var11++] = (byte)(192 | var7 >> 6);
                    var5[var11++] = (byte)(128 | var7 & 63);
                } else if (var7 >= 55296 && var7 <= 57343) {
                    if (var7 > 56319) {
                        this._outPtr = var11;
                        this.throwIllegal(var7);
                    }

                    this._surrogate = var7;
                    if (var2 >= var3) {
                        break;
                    }

                    var7 = this.convertSurrogate(var1[var2++]);
                    if (var7 > 1114111) {
                        this._outPtr = var11;
                        this.throwIllegal(var7);
                    }

                    var5[var11++] = (byte)(240 | var7 >> 18);
                    var5[var11++] = (byte)(128 | var7 >> 12 & 63);
                    var5[var11++] = (byte)(128 | var7 >> 6 & 63);
                    var5[var11++] = (byte)(128 | var7 & 63);
                } else {
                    var5[var11++] = (byte)(224 | var7 >> 12);
                    var5[var11++] = (byte)(128 | var7 >> 6 & 63);
                    var5[var11++] = (byte)(128 | var7 & 63);
                }
            }

            this._outPtr = var11;
        }
    }

    @Override
    public void write(int var1) {
        if (this._surrogate > 0) {
            var1 = this.convertSurrogate(var1);
        } else if (var1 >= 55296 && var1 <= 57343) {
            if (var1 > 56319) {
                this.throwIllegal(var1);
            }

            this._surrogate = var1;
            return;
        }

        if (this._outPtr >= this._outBufferEnd) {
            this._out.write(this._outBuffer, 0, this._outPtr);
            this._outPtr = 0;
        }

        if (var1 < 128) {
            this._outBuffer[this._outPtr++] = (byte)var1;
        } else {
            int var2 = this._outPtr;
            if (var1 < 2048) {
                this._outBuffer[var2++] = (byte)(192 | var1 >> 6);
                this._outBuffer[var2++] = (byte)(128 | var1 & 63);
            } else if (var1 <= 65535) {
                this._outBuffer[var2++] = (byte)(224 | var1 >> 12);
                this._outBuffer[var2++] = (byte)(128 | var1 >> 6 & 63);
                this._outBuffer[var2++] = (byte)(128 | var1 & 63);
            } else {
                if (var1 > 1114111) {
                    this.throwIllegal(var1);
                }

                this._outBuffer[var2++] = (byte)(240 | var1 >> 18);
                this._outBuffer[var2++] = (byte)(128 | var1 >> 12 & 63);
                this._outBuffer[var2++] = (byte)(128 | var1 >> 6 & 63);
                this._outBuffer[var2++] = (byte)(128 | var1 & 63);
            }

            this._outPtr = var2;
        }
    }

    @Override
    public void write(String var1) {
        this.write(var1, 0, var1.length());
    }

    @Override
    public void write(String var1, int var2, int var3) {
        if (var3 < 2) {
            if (var3 == 1) {
                this.write(var1.charAt(var2));
            }
        } else {
            if (this._surrogate > 0) {
                char var4 = var1.charAt(var2++);
                var3--;
                this.write(this.convertSurrogate(var4));
            }

            int var11 = this._outPtr;
            byte[] var5 = this._outBuffer;
            int var6 = this._outBufferEnd;
            var3 += var2;

            while (var2 < var3) {
                if (var11 >= var6) {
                    this._out.write(var5, 0, var11);
                    var11 = 0;
                }

                char var7;
                var7 = var1.charAt(var2++);
                label67:
                if (var7 < 128) {
                    var5[var11++] = (byte)var7;
                    int var8 = var3 - var2;
                    int var9 = var6 - var11;
                    if (var8 > var9) {
                        var8 = var9;
                    }

                    for (int var19 = var8 + var2; var2 < var19; var5[var11++] = (byte)var7) {
                        var7 = var1.charAt(var2++);
                        if (var7 >= 128) {
                            break label67;
                        }
                    }
                    continue;
                }

                if (var7 < 2048) {
                    var5[var11++] = (byte)(192 | var7 >> 6);
                    var5[var11++] = (byte)(128 | var7 & 63);
                } else if (var7 >= 55296 && var7 <= 57343) {
                    if (var7 > 56319) {
                        this._outPtr = var11;
                        this.throwIllegal(var7);
                    }

                    this._surrogate = var7;
                    if (var2 >= var3) {
                        break;
                    }

                    var7 = this.convertSurrogate(var1.charAt(var2++));
                    if (var7 > 1114111) {
                        this._outPtr = var11;
                        this.throwIllegal(var7);
                    }

                    var5[var11++] = (byte)(240 | var7 >> 18);
                    var5[var11++] = (byte)(128 | var7 >> 12 & 63);
                    var5[var11++] = (byte)(128 | var7 >> 6 & 63);
                    var5[var11++] = (byte)(128 | var7 & 63);
                } else {
                    var5[var11++] = (byte)(224 | var7 >> 12);
                    var5[var11++] = (byte)(128 | var7 >> 6 & 63);
                    var5[var11++] = (byte)(128 | var7 & 63);
                }
            }

            this._outPtr = var11;
        }
    }

    private int convertSurrogate(int var1) {
        int var2 = this._surrogate;
        this._surrogate = 0;
        if (var1 >= 56320 && var1 <= 57343) {
            return 65536 + (var2 - 55296 << 10) + (var1 - 56320);
        } else {
            throw new IOException(
                "Broken surrogate pair: first char 0x" + Integer.toHexString(var2) + ", second 0x" + Integer.toHexString(var1) + "; illegal combination"
            );
        }
    }

    private void throwIllegal(int var1) {
        if (var1 > 1114111) {
            throw new IOException("Illegal character point (0x" + Integer.toHexString(var1) + ") to output; max is 0x10FFFF as per RFC 4627");
        }

        if (var1 >= 55296) {
            if (var1 <= 56319) {
                throw new IOException("Unmatched first part of surrogate pair (0x" + Integer.toHexString(var1) + ")");
            } else {
                throw new IOException("Unmatched second part of surrogate pair (0x" + Integer.toHexString(var1) + ")");
            }
        } else {
            throw new IOException("Illegal character point (0x" + Integer.toHexString(var1) + ") to output");
        }
    }
}

