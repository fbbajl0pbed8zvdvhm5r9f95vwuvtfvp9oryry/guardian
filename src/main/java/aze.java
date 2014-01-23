public class aze extends ayw {
    private ayw c;
    private ayw d;

    public aze(long var1, ayw var3, ayw var4) {
        super(var1);
        this.c = var3;
        this.d = var4;
    }

    @Override
    public void a(long var1) {
        this.c.a(var1);
        this.d.a(var1);
        super.a(var1);
    }

    @Override
    public int[] a(int var1, int var2, int var3, int var4) {
        int[] var5 = this.c.a(var1, var2, var3, var4);
        int[] var6 = this.d.a(var1, var2, var3, var4);
        int[] var7 = ayu.a(var3 * var4);

        for (int var8 = 0; var8 < var3 * var4; var8++) {
            if (var5[var8] == aif.o.az || var5[var8] == aif.M.az) {
                var7[var8] = var5[var8];
            } else if (var6[var8] == aif.v.az) {
                if (var5[var8] == aif.A.az) {
                    var7[var8] = aif.z.az;
                } else if (var5[var8] != aif.C.az && var5[var8] != aif.D.az) {
                    var7[var8] = var6[var8] & 0xFF;
                } else {
                    var7[var8] = aif.D.az;
                }
            } else {
                var7[var8] = var5[var8];
            }
        }

        return var7;
    }
}

