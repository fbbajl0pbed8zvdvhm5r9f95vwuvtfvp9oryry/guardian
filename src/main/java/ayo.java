public class ayo extends ayw {
    private aif[] c = new aif[]{aif.q, aif.q, aif.q, aif.X, aif.X, aif.p};
    private aif[] d = new aif[]{aif.s, aif.R, aif.r, aif.p, aif.P, aif.u};
    private aif[] e = new aif[]{aif.s, aif.r, aif.t, aif.p};
    private aif[] f = new aif[]{aif.A, aif.A, aif.A, aif.S};

    public ayo(long var1, ayw var3, ahx var4) {
        super(var1);
        this.a = var3;
        if (var4 == ahx.f) {
            this.c = new aif[]{aif.q, aif.s, aif.r, aif.u, aif.p, aif.t};
        }
    }

    @Override
    public int[] a(int var1, int var2, int var3, int var4) {
        int[] var5 = this.a.a(var1, var2, var3, var4);
        int[] var6 = ayu.a(var3 * var4);

        for (int var7 = 0; var7 < var4; var7++) {
            for (int var8 = 0; var8 < var3; var8++) {
                this.a((long)(var8 + var1), (long)(var7 + var2));
                int var9 = var5[var8 + var7 * var3];
                int var10 = (var9 & 3840) >> 8;
                var9 &= -3841;
                if (b(var9)) {
                    var6[var8 + var7 * var3] = var9;
                } else if (var9 == aif.C.az) {
                    var6[var8 + var7 * var3] = var9;
                } else if (var9 == 1) {
                    if (var10 > 0) {
                        if (this.a(3) == 0) {
                            var6[var8 + var7 * var3] = aif.ab.az;
                        } else {
                            var6[var8 + var7 * var3] = aif.aa.az;
                        }
                    } else {
                        var6[var8 + var7 * var3] = this.c[this.a(this.c.length)].az;
                    }
                } else if (var9 == 2) {
                    if (var10 > 0) {
                        var6[var8 + var7 * var3] = aif.J.az;
                    } else {
                        var6[var8 + var7 * var3] = this.d[this.a(this.d.length)].az;
                    }
                } else if (var9 == 3) {
                    if (var10 > 0) {
                        var6[var8 + var7 * var3] = aif.U.az;
                    } else {
                        var6[var8 + var7 * var3] = this.e[this.a(this.e.length)].az;
                    }
                } else if (var9 == 4) {
                    var6[var8 + var7 * var3] = this.f[this.a(this.f.length)].az;
                } else {
                    var6[var8 + var7 * var3] = aif.C.az;
                }
            }
        }

        return var6;
    }
}

