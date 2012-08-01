package net.minecraft.network;

public class class_248 {
    protected byte[] field_768;
    protected int field_769;
    protected boolean field_770;
    protected class_247 field_771;
    protected boolean field_772;
    protected boolean field_773;

    protected class_248() {
    }

    public class_248(class_247 var1) {
        this.field_771 = var1;
        this.field_768 = new byte[var1.method_644()];
        this.field_769 = 0;
        String var2 = var1.method_641();
        int var3 = var2.indexOf(47) + 1;
        this.field_773 = var3 > 0 && var2.startsWith("PGP", var3);
        if (this.field_773) {
            this.field_772 = true;
        } else {
            this.field_772 = var3 > 0
                && (
                    var2.startsWith("CFB", var3)
                        || var2.startsWith("OFB", var3)
                        || var2.startsWith("OpenPGP", var3)
                        || var2.startsWith("SIC", var3)
                        || var2.startsWith("GCTR", var3)
                );
        }
    }

    public void method_648(boolean var1, class_250 var2) {
        this.field_770 = var1;
        this.method_651();
        this.field_771.method_642(var1, var2);
    }

    public int method_646() {
        return this.field_771.method_644();
    }

    public int method_647(int var1) {
        int var2 = var1 + this.field_769;
        int var3;
        if (this.field_773) {
            var3 = var2 % this.field_768.length - (this.field_771.method_644() + 2);
        } else {
            var3 = var2 % this.field_768.length;
        }

        return var2 - var3;
    }

    public int method_652(int var1) {
        return var1 + this.field_769;
    }

    public int method_650(byte[] var1, int var2, int var3, byte[] var4, int var5) {
        if (var3 < 0) {
            throw new IllegalArgumentException("Can't have a negative input length!");
        }

        int var6 = this.method_646();
        int var7 = this.method_647(var3);
        if (var7 > 0 && var5 + var7 > var4.length) {
            throw new class_251("output buffer too short");
        }

        int var8 = 0;
        int var9 = this.field_768.length - this.field_769;
        if (var3 > var9) {
            System.arraycopy(var1, var2, this.field_768, this.field_769, var9);
            var8 += this.field_771.method_643(this.field_768, 0, var4, var5);
            this.field_769 = 0;
            var3 -= var9;

            for (var2 += var9; var3 > this.field_768.length; var2 += var6) {
                var8 += this.field_771.method_643(var1, var2, var4, var5 + var8);
                var3 -= var6;
            }
        }

        System.arraycopy(var1, var2, this.field_768, this.field_769, var3);
        this.field_769 += var3;
        if (this.field_769 == this.field_768.length) {
            var8 += this.field_771.method_643(this.field_768, 0, var4, var5 + var8);
            this.field_769 = 0;
        }

        return var8;
    }

    public int method_649(byte[] var1, int var2) {
        try {
            int var3 = 0;
            if (var2 + this.field_769 > var1.length) {
                throw new class_251("output buffer too short for doFinal()");
            }

            if (this.field_769 != 0) {
                if (!this.field_772) {
                    throw new class_251("data not block size aligned");
                }

                this.field_771.method_643(this.field_768, 0, this.field_768, 0);
                var3 = this.field_769;
                this.field_769 = 0;
                System.arraycopy(this.field_768, 0, var1, var2, var3);
            }

            return var3;
        } finally {
            this.method_651();
        }
    }

    public void method_651() {
        for (int var1 = 0; var1 < this.field_768.length; var1++) {
            this.field_768[var1] = 0;
        }

        this.field_769 = 0;
        this.field_771.method_645();
    }
}

