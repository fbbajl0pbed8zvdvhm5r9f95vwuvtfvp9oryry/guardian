package com.fasterxml.jackson.core.io;

import com.fasterxml.jackson.core.util.ByteArrayBuilder;
import com.fasterxml.jackson.core.util.TextBuffer;
import java.lang.ref.SoftReference;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class JsonStringEncoder {
    private static final char[] HEX_CHARS = CharTypes.copyHexChars();
    private static final byte[] HEX_BYTES = CharTypes.copyHexBytes();
    private static final int SURR1_FIRST = 55296;
    private static final int SURR1_LAST = 56319;
    private static final int SURR2_FIRST = 56320;
    private static final int SURR2_LAST = 57343;
    private static final int INT_BACKSLASH = 92;
    private static final int INT_U = 117;
    private static final int INT_0 = 48;
    protected static final ThreadLocal<SoftReference<JsonStringEncoder>> _threadEncoder = new ThreadLocal<>();
    protected TextBuffer _textBuffer;
    protected ByteArrayBuilder _byteBuilder;
    protected final char[] _quoteBuffer = new char[6];

    public JsonStringEncoder() {
        this._quoteBuffer[0] = '\\';
        this._quoteBuffer[2] = '0';
        this._quoteBuffer[3] = '0';
    }

    public static JsonStringEncoder getInstance() {
        SoftReference var0 = _threadEncoder.get();
        JsonStringEncoder var1 = var0 == null ? null : (JsonStringEncoder)var0.get();
        if (var1 == null) {
            var1 = new JsonStringEncoder();
            _threadEncoder.set(new SoftReference<>(var1));
        }

        return var1;
    }

    public char[] quoteAsString(String var1) {
        TextBuffer var2 = this._textBuffer;
        if (var2 == null) {
            this._textBuffer = var2 = new TextBuffer(null);
        }

        char[] var3 = var2.emptyAndGetCurrentSegment();
        int[] var4 = CharTypes.get7BitOutputEscapes();
        int var5 = var4.length;
        int var6 = 0;
        int var7 = var1.length();
        int var8 = 0;

        label40:
        while (var6 < var7) {
            while (true) {
                int var9 = var1.charAt(var6);
                if (var9 < var5 && var4[var9] != 0) {
                    var9 = var4[var1.charAt(var6++)];
                    int var10 = this._appendSingleEscape(var9, this._quoteBuffer);
                    if (var8 + var10 > var3.length) {
                        int var11 = var3.length - var8;
                        if (var11 > 0) {
                            System.arraycopy(this._quoteBuffer, 0, var3, var8, var11);
                        }

                        var3 = var2.finishCurrentSegment();
                        int var12 = var10 - var11;
                        System.arraycopy(this._quoteBuffer, var11, var3, 0, var12);
                        var8 = var12;
                    } else {
                        System.arraycopy(this._quoteBuffer, 0, var3, var8, var10);
                        var8 += var10;
                    }
                    break;
                }

                if (var8 >= var3.length) {
                    var3 = var2.finishCurrentSegment();
                    var8 = 0;
                }

                var3[var8++] = (char)var9;
                if (++var6 >= var7) {
                    break label40;
                }
            }
        }

        var2.setCurrentLength(var8);
        return var2.contentsAsArray();
    }

    public byte[] quoteAsUTF8(String var1) {
        ByteArrayBuilder var2 = this._byteBuilder;
        if (var2 == null) {
            this._byteBuilder = var2 = new ByteArrayBuilder(null);
        }

        int var3 = 0;
        int var4 = var1.length();
        int var5 = 0;
        byte[] var6 = var2.resetAndGetFirstSegment();

        label83:
        while (var3 < var4) {
            int[] var7 = CharTypes.get7BitOutputEscapes();

            do {
                int var8 = var1.charAt(var3);
                if (var8 > 127 || var7[var8] != 0) {
                    if (var5 >= var6.length) {
                        var6 = var2.finishCurrentSegment();
                        var5 = 0;
                    }

                    var8 = var1.charAt(var3++);
                    if (var8 <= 127) {
                        int var9 = var7[var8];
                        var5 = this._appendByteEscape(var8, var9, var2, var5);
                        var6 = var2.getCurrentSegment();
                    } else {
                        if (var8 <= 2047) {
                            var6[var5++] = (byte)(192 | var8 >> 6);
                            var8 = 128 | var8 & '?';
                        } else if (var8 >= '\ud800' && var8 <= '\udfff') {
                            if (var8 > '\udbff') {
                                this._throwIllegalSurrogate(var8);
                            }

                            if (var3 >= var4) {
                                this._throwIllegalSurrogate(var8);
                            }

                            var8 = this._convertSurrogate(var8, var1.charAt(var3++));
                            if (var8 > 1114111) {
                                this._throwIllegalSurrogate(var8);
                            }

                            var6[var5++] = (byte)(240 | var8 >> 18);
                            if (var5 >= var6.length) {
                                var6 = var2.finishCurrentSegment();
                                var5 = 0;
                            }

                            var6[var5++] = (byte)(128 | var8 >> 12 & 63);
                            if (var5 >= var6.length) {
                                var6 = var2.finishCurrentSegment();
                                var5 = 0;
                            }

                            var6[var5++] = (byte)(128 | var8 >> 6 & 63);
                            var8 = 128 | var8 & 63;
                        } else {
                            var6[var5++] = (byte)(224 | var8 >> '\f');
                            if (var5 >= var6.length) {
                                var6 = var2.finishCurrentSegment();
                                var5 = 0;
                            }

                            var6[var5++] = (byte)(128 | var8 >> 6 & 63);
                            var8 = 128 | var8 & '?';
                        }

                        if (var5 >= var6.length) {
                            var6 = var2.finishCurrentSegment();
                            var5 = 0;
                        }

                        var6[var5++] = (byte)var8;
                    }
                    continue label83;
                }

                if (var5 >= var6.length) {
                    var6 = var2.finishCurrentSegment();
                    var5 = 0;
                }

                var6[var5++] = (byte)var8;
            } while (++var3 < var4);

            return this._byteBuilder.completeAndCoalesce(var5);
        }

        return this._byteBuilder.completeAndCoalesce(var5);
    }

    public byte[] encodeAsUTF8(String var1) {
        ByteArrayBuilder var2 = this._byteBuilder;
        if (var2 == null) {
            this._byteBuilder = var2 = new ByteArrayBuilder(null);
        }

        int var3 = 0;
        int var4 = var1.length();
        int var5 = 0;
        byte[] var6 = var2.resetAndGetFirstSegment();
        int var7 = var6.length;

        while (var3 < var4) {
            int var8;
            for (var8 = var1.charAt(var3++); var8 <= 127; var8 = var1.charAt(var3++)) {
                if (var5 >= var7) {
                    var6 = var2.finishCurrentSegment();
                    var7 = var6.length;
                    var5 = 0;
                }

                var6[var5++] = (byte)var8;
                if (var3 >= var4) {
                    return this._byteBuilder.completeAndCoalesce(var5);
                }
            }

            if (var5 >= var7) {
                var6 = var2.finishCurrentSegment();
                var7 = var6.length;
                var5 = 0;
            }

            if (var8 < 2048) {
                var6[var5++] = (byte)(192 | var8 >> 6);
            } else if (var8 >= 55296 && var8 <= 57343) {
                if (var8 > 56319) {
                    this._throwIllegalSurrogate(var8);
                }

                if (var3 >= var4) {
                    this._throwIllegalSurrogate(var8);
                }

                var8 = this._convertSurrogate(var8, var1.charAt(var3++));
                if (var8 > 1114111) {
                    this._throwIllegalSurrogate(var8);
                }

                var6[var5++] = (byte)(240 | var8 >> 18);
                if (var5 >= var7) {
                    var6 = var2.finishCurrentSegment();
                    var7 = var6.length;
                    var5 = 0;
                }

                var6[var5++] = (byte)(128 | var8 >> 12 & 63);
                if (var5 >= var7) {
                    var6 = var2.finishCurrentSegment();
                    var7 = var6.length;
                    var5 = 0;
                }

                var6[var5++] = (byte)(128 | var8 >> 6 & 63);
            } else {
                var6[var5++] = (byte)(224 | var8 >> 12);
                if (var5 >= var7) {
                    var6 = var2.finishCurrentSegment();
                    var7 = var6.length;
                    var5 = 0;
                }

                var6[var5++] = (byte)(128 | var8 >> 6 & 63);
            }

            if (var5 >= var7) {
                var6 = var2.finishCurrentSegment();
                var7 = var6.length;
                var5 = 0;
            }

            var6[var5++] = (byte)(128 | var8 & 63);
        }

        return this._byteBuilder.completeAndCoalesce(var5);
    }

    private int _appendSingleEscape(int var1, char[] var2) {
        if (var1 < 0) {
            int var3 = -(var1 + 1);
            var2[1] = 'u';
            var2[4] = HEX_CHARS[var3 >> 4];
            var2[5] = HEX_CHARS[var3 & 15];
            return 6;
        } else {
            var2[1] = (char)var1;
            return 2;
        }
    }

    private int _appendByteEscape(int var1, int var2, ByteArrayBuilder var3, int var4) {
        var3.setCurrentSegmentLength(var4);
        var3.append(92);
        if (var2 < 0) {
            var3.append(117);
            if (var1 > 255) {
                int var5 = var1 >> 8;
                var3.append(HEX_BYTES[var5 >> 4]);
                var3.append(HEX_BYTES[var5 & 15]);
                var1 &= 255;
            } else {
                var3.append(48);
                var3.append(48);
            }

            var3.append(HEX_BYTES[var1 >> 4]);
            var3.append(HEX_BYTES[var1 & 15]);
        } else {
            var3.append((byte)var2);
        }

        return var3.getCurrentSegmentLength();
    }

    private int _convertSurrogate(int var1, int var2) {
        if (var2 >= 56320 && var2 <= 57343) {
            return 65536 + (var1 - 55296 << 10) + (var2 - 56320);
        } else {
            throw new IllegalArgumentException(
                "Broken surrogate pair: first char 0x" + Integer.toHexString(var1) + ", second 0x" + Integer.toHexString(var2) + "; illegal combination"
            );
        }
    }

    private void _throwIllegalSurrogate(int var1) {
        if (var1 > 1114111) {
            throw new IllegalArgumentException("Illegal character point (0x" + Integer.toHexString(var1) + ") to output; max is 0x10FFFF as per RFC 4627");
        }

        if (var1 >= 55296) {
            if (var1 <= 56319) {
                throw new IllegalArgumentException("Unmatched first part of surrogate pair (0x" + Integer.toHexString(var1) + ")");
            } else {
                throw new IllegalArgumentException("Unmatched second part of surrogate pair (0x" + Integer.toHexString(var1) + ")");
            }
        } else {
            throw new IllegalArgumentException("Illegal character point (0x" + Integer.toHexString(var1) + ") to output");
        }
    }
}

