public class azs {
    public final zh a;
    public int[] b;
    public int[] c;
    private int f;
    private int g;
    private byte[] h;
    public int d;
    private boolean i;

    public azs(azr var1, zh var2) {
        this.e = var1;
        this.b = new int[128];
        this.c = new int[128];
        this.a = var2;

        for (int var3 = 0; var3 < this.b.length; var3++) {
            this.b[var3] = 0;
            this.c[var3] = 127;
        }
    }

    public byte[] a(ado var1) {
        if (!this.i) {
            byte[] var9 = new byte[]{2, this.e.d};
            this.i = true;
            return var9;
        }

        if (--this.g < 0) {
            this.g = 4;
            byte[] var2 = new byte[this.e.g.size() * 3 + 1];
            var2[0] = 1;
            int var3 = 0;

            for (azt var5 : this.e.g.values()) {
                var2[var3 * 3 + 1] = (byte)(var5.a << 4 | var5.d & 15);
                var2[var3 * 3 + 2] = var5.b;
                var2[var3 * 3 + 3] = var5.c;
                var3++;
            }

            boolean var11 = !var1.A();
            if (this.h != null && this.h.length == var2.length) {
                for (int var13 = 0; var13 < var2.length; var13++) {
                    if (var2[var13] != this.h[var13]) {
                        var11 = false;
                        break;
                    }
                }
            } else {
                var11 = false;
            }

            if (!var11) {
                this.h = var2;
                return var2;
            }
        }

        for (int var8 = 0; var8 < 1; var8++) {
            int var10 = this.f++ * 11 % 128;
            if (this.b[var10] >= 0) {
                int var12 = this.c[var10] - this.b[var10] + 1;
                int var14 = this.b[var10];
                byte[] var6 = new byte[var12 + 3];
                var6[0] = 0;
                var6[1] = (byte)var10;
                var6[2] = (byte)var14;

                for (int var7 = 0; var7 < var6.length - 3; var7++) {
                    var6[var7 + 3] = this.e.e[(var7 + var14) * 128 + var10];
                }

                this.c[var10] = -1;
                this.b[var10] = -1;
                return var6;
            }
        }

        return null;
    }
}

