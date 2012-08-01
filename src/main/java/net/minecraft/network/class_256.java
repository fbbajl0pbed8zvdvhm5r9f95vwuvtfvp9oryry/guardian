package net.minecraft.network;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;

public class class_256 extends FilterInputStream {
    private class_248 field_796;
    private class_254 field_797;
    private byte[] field_798;
    private byte[] field_799;
    private int field_800;
    private int field_801;
    private boolean field_802;

    public class_256(InputStream var1, class_248 var2) {
        super(var1);
        this.field_796 = var2;
        this.field_798 = new byte[var2.method_652(2048)];
        this.field_799 = new byte[2048];
    }

    private int method_668() {
        int var1 = super.available();
        if (var1 <= 0) {
            var1 = 1;
        }

        if (var1 > this.field_799.length) {
            var1 = super.read(this.field_799, 0, this.field_799.length);
        } else {
            var1 = super.read(this.field_799, 0, var1);
        }

        if (var1 < 0) {
            if (this.field_802) {
                return -1;
            }

            try {
                if (this.field_796 != null) {
                    this.field_801 = this.field_796.method_649(this.field_798, 0);
                } else {
                    this.field_801 = 0;
                }
            } catch (Exception var4) {
                throw new IOException("error processing stream: " + var4.toString());
            }

            this.field_800 = 0;
            this.field_802 = true;
            if (this.field_800 == this.field_801) {
                return -1;
            }
        } else {
            this.field_800 = 0;

            try {
                if (this.field_796 != null) {
                    this.field_801 = this.field_796.method_650(this.field_799, 0, var1, this.field_798, 0);
                } else {
                    this.field_797.method_658(this.field_799, 0, var1, this.field_798, 0);
                    this.field_801 = var1;
                }
            } catch (Exception var3) {
                throw new IOException("error processing stream: " + var3.toString());
            }

            if (this.field_801 == 0) {
                return this.method_668();
            }
        }

        return this.field_801;
    }

    @Override
    public int read() {
        return this.field_800 == this.field_801 && this.method_668() < 0 ? -1 : this.field_798[this.field_800++] & 0xFF;
    }

    @Override
    public int read(byte[] var1) {
        return this.read(var1, 0, var1.length);
    }

    @Override
    public int read(byte[] var1, int var2, int var3) {
        if (this.field_800 == this.field_801 && this.method_668() < 0) {
            return -1;
        } else {
            int var4 = this.field_801 - this.field_800;
            if (var3 > var4) {
                System.arraycopy(this.field_798, this.field_800, var1, var2, var4);
                this.field_800 = this.field_801;
                return var4;
            } else {
                System.arraycopy(this.field_798, this.field_800, var1, var2, var3);
                this.field_800 += var3;
                return var3;
            }
        }
    }

    @Override
    public long skip(long var1) {
        if (var1 <= 0L) {
            return 0L;
        } else {
            int var3 = this.field_801 - this.field_800;
            if (var1 > var3) {
                this.field_800 = this.field_801;
                return var3;
            } else {
                this.field_800 += (int)var1;
                return (int)var1;
            }
        }
    }

    @Override
    public int available() {
        return this.field_801 - this.field_800;
    }

    @Override
    public void close() {
        super.close();
    }

    @Override
    public boolean markSupported() {
        return false;
    }
}

