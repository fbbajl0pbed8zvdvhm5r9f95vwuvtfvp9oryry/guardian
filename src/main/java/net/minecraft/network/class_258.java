package net.minecraft.network;

public class class_258 implements class_247 {
    private byte[] field_807;
    private byte[] field_808;
    private byte[] field_809;
    private int field_810;
    private class_247 field_811 = null;
    private boolean field_812;

    public class_258(class_247 var1, int var2) {
        this.field_811 = var1;
        this.field_810 = var2 / 8;
        this.field_807 = new byte[var1.method_644()];
        this.field_808 = new byte[var1.method_644()];
        this.field_809 = new byte[var1.method_644()];
    }

    @Override
    public void method_642(boolean var1, class_250 var2) {
        this.field_812 = var1;
        if (var2 instanceof class_260) {
            class_260 var3 = (class_260)var2;
            byte[] var4 = var3.method_672();
            if (var4.length < this.field_807.length) {
                System.arraycopy(var4, 0, this.field_807, this.field_807.length - var4.length, var4.length);

                for (int var5 = 0; var5 < this.field_807.length - var4.length; var5++) {
                    this.field_807[var5] = 0;
                }
            } else {
                System.arraycopy(var4, 0, this.field_807, 0, this.field_807.length);
            }

            this.method_645();
            if (var3.method_673() != null) {
                this.field_811.method_642(true, var3.method_673());
            }
        } else {
            this.method_645();
            this.field_811.method_642(true, var2);
        }
    }

    @Override
    public String method_641() {
        return this.field_811.method_641() + "/CFB" + this.field_810 * 8;
    }

    @Override
    public int method_644() {
        return this.field_810;
    }

    @Override
    public int method_643(byte[] var1, int var2, byte[] var3, int var4) {
        return this.field_812 ? this.method_669(var1, var2, var3, var4) : this.method_670(var1, var2, var3, var4);
    }

    public int method_669(byte[] var1, int var2, byte[] var3, int var4) {
        if (var2 + this.field_810 > var1.length) {
            throw new class_251("input buffer too short");
        }

        if (var4 + this.field_810 > var3.length) {
            throw new class_251("output buffer too short");
        }

        this.field_811.method_643(this.field_808, 0, this.field_809, 0);

        for (int var5 = 0; var5 < this.field_810; var5++) {
            var3[var4 + var5] = (byte)(this.field_809[var5] ^ var1[var2 + var5]);
        }

        System.arraycopy(this.field_808, this.field_810, this.field_808, 0, this.field_808.length - this.field_810);
        System.arraycopy(var3, var4, this.field_808, this.field_808.length - this.field_810, this.field_810);
        return this.field_810;
    }

    public int method_670(byte[] var1, int var2, byte[] var3, int var4) {
        if (var2 + this.field_810 > var1.length) {
            throw new class_251("input buffer too short");
        }

        if (var4 + this.field_810 > var3.length) {
            throw new class_251("output buffer too short");
        }

        this.field_811.method_643(this.field_808, 0, this.field_809, 0);
        System.arraycopy(this.field_808, this.field_810, this.field_808, 0, this.field_808.length - this.field_810);
        System.arraycopy(var1, var2, this.field_808, this.field_808.length - this.field_810, this.field_810);

        for (int var5 = 0; var5 < this.field_810; var5++) {
            var3[var4 + var5] = (byte)(this.field_809[var5] ^ var1[var2 + var5]);
        }

        return this.field_810;
    }

    @Override
    public void method_645() {
        System.arraycopy(this.field_807, 0, this.field_808, 0, this.field_807.length);
        this.field_811.method_645();
    }
}

