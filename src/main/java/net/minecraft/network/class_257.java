package net.minecraft.network;

import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class class_257 extends FilterOutputStream {
    private class_248 field_803;
    private class_254 field_804;
    private byte[] field_805 = new byte[1];
    private byte[] field_806;

    public class_257(OutputStream var1, class_248 var2) {
        super(var1);
        this.field_803 = var2;
        this.field_806 = new byte[var2.method_646()];
    }

    @Override
    public void write(int var1) {
        this.field_805[0] = (byte)var1;
        if (this.field_803 != null) {
            int var2 = this.field_803.method_650(this.field_805, 0, 1, this.field_806, 0);
            if (var2 != 0) {
                this.out.write(this.field_806, 0, var2);
            }
        } else {
            this.out.write(this.field_804.method_657((byte)var1));
        }
    }

    @Override
    public void write(byte[] var1) {
        this.write(var1, 0, var1.length);
    }

    @Override
    public void write(byte[] var1, int var2, int var3) {
        if (this.field_803 != null) {
            byte[] var4 = new byte[this.field_803.method_652(var3)];
            int var5 = this.field_803.method_650(var1, var2, var3, var4, 0);
            if (var5 != 0) {
                this.out.write(var4, 0, var5);
            }
        } else {
            byte[] var6 = new byte[var3];
            this.field_804.method_658(var1, var2, var3, var6, 0);
            this.out.write(var6, 0, var3);
        }
    }

    @Override
    public void flush() {
        super.flush();
    }

    @Override
    public void close() {
        try {
            if (this.field_803 != null) {
                byte[] var1 = new byte[this.field_803.method_652(0)];
                int var2 = this.field_803.method_649(var1, 0);
                if (var2 != 0) {
                    this.out.write(var1, 0, var2);
                }
            }
        } catch (Exception var3) {
            throw new IOException("Error closing stream: " + var3.toString());
        }

        this.flush();
        super.close();
    }
}

