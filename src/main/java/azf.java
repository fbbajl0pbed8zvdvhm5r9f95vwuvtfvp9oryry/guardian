public class azf extends ayw {
    public azf(long var1, ayw var3) {
        super(var1);
        this.a = var3;
    }

    @Override
    public int[] a(int var1, int var2, int var3, int var4) {
        int[] var5 = this.a.a(var1 - 1, var2 - 1, var3 + 2, var4 + 2);
        int[] var6 = ayu.a(var3 * var4);

        for (int var7 = 0; var7 < var4; var7++) {
            for (int var8 = 0; var8 < var3; var8++) {
                this.a((long)(var8 + var1), (long)(var7 + var2));
                int var9 = var5[var8 + 1 + (var7 + 1) * (var3 + 2)];
                aif var10 = aif.d(var9);
                if (var9 == aif.C.az) {
                    int var11 = var5[var8 + 1 + (var7 + 1 - 1) * (var3 + 2)];
                    int var12 = var5[var8 + 1 + 1 + (var7 + 1) * (var3 + 2)];
                    int var13 = var5[var8 + 1 - 1 + (var7 + 1) * (var3 + 2)];
                    int var14 = var5[var8 + 1 + (var7 + 1 + 1) * (var3 + 2)];
                    if (var11 != aif.o.az && var12 != aif.o.az && var13 != aif.o.az && var14 != aif.o.az) {
                        var6[var8 + var7 * var3] = var9;
                    } else {
                        var6[var8 + var7 * var3] = aif.D.az;
                    }
                } else if (var10 != null && var10.l() == aiv.class) {
                    int var17 = var5[var8 + 1 + (var7 + 1 - 1) * (var3 + 2)];
                    int var20 = var5[var8 + 1 + 1 + (var7 + 1) * (var3 + 2)];
                    int var23 = var5[var8 + 1 - 1 + (var7 + 1) * (var3 + 2)];
                    int var26 = var5[var8 + 1 + (var7 + 1 + 1) * (var3 + 2)];
                    if (!this.c(var17) || !this.c(var20) || !this.c(var23) || !this.c(var26)) {
                        var6[var8 + var7 * var3] = aif.L.az;
                    } else if (!b(var17) && !b(var20) && !b(var23) && !b(var26)) {
                        var6[var8 + var7 * var3] = var9;
                    } else {
                        var6[var8 + var7 * var3] = aif.E.az;
                    }
                } else if (var9 == aif.r.az || var9 == aif.W.az || var9 == aif.I.az) {
                    this.a(var5, var6, var8, var7, var3, var9, aif.N.az);
                } else if (var10 != null && var10.j()) {
                    this.a(var5, var6, var8, var7, var3, var9, aif.O.az);
                } else if (var9 == aif.Z.az || var9 == aif.aa.az) {
                    int var16 = var5[var8 + 1 + (var7 + 1 - 1) * (var3 + 2)];
                    int var19 = var5[var8 + 1 + 1 + (var7 + 1) * (var3 + 2)];
                    int var22 = var5[var8 + 1 - 1 + (var7 + 1) * (var3 + 2)];
                    int var25 = var5[var8 + 1 + (var7 + 1 + 1) * (var3 + 2)];
                    if (b(var16) || b(var19) || b(var22) || b(var25)) {
                        var6[var8 + var7 * var3] = var9;
                    } else if (this.d(var16) && this.d(var19) && this.d(var22) && this.d(var25)) {
                        var6[var8 + var7 * var3] = var9;
                    } else {
                        var6[var8 + var7 * var3] = aif.q.az;
                    }
                } else if (var9 != aif.o.az && var9 != aif.M.az && var9 != aif.v.az && var9 != aif.u.az) {
                    int var15 = var5[var8 + 1 + (var7 + 1 - 1) * (var3 + 2)];
                    int var18 = var5[var8 + 1 + 1 + (var7 + 1) * (var3 + 2)];
                    int var21 = var5[var8 + 1 - 1 + (var7 + 1) * (var3 + 2)];
                    int var24 = var5[var8 + 1 + (var7 + 1 + 1) * (var3 + 2)];
                    if (!b(var15) && !b(var18) && !b(var21) && !b(var24)) {
                        var6[var8 + var7 * var3] = var9;
                    } else {
                        var6[var8 + var7 * var3] = aif.E.az;
                    }
                } else {
                    var6[var8 + var7 * var3] = var9;
                }
            }
        }

        return var6;
    }

    private void a(int[] var1, int[] var2, int var3, int var4, int var5, int var6, int var7) {
        if (b(var6)) {
            var2[var3 + var4 * var5] = var6;
        } else {
            int var8 = var1[var3 + 1 + (var4 + 1 - 1) * (var5 + 2)];
            int var9 = var1[var3 + 1 + 1 + (var4 + 1) * (var5 + 2)];
            int var10 = var1[var3 + 1 - 1 + (var4 + 1) * (var5 + 2)];
            int var11 = var1[var3 + 1 + (var4 + 1 + 1) * (var5 + 2)];
            if (!b(var8) && !b(var9) && !b(var10) && !b(var11)) {
                var2[var3 + var4 * var5] = var6;
            } else {
                var2[var3 + var4 * var5] = var7;
            }
        }
    }

    private boolean c(int var1) {
        return aif.d(var1) != null && aif.d(var1).l() == aiv.class
            ? true
            : var1 == aif.L.az || var1 == aif.J.az || var1 == aif.K.az || var1 == aif.s.az || var1 == aif.t.az || b(var1);
    }

    private boolean d(int var1) {
        return aif.d(var1) != null && aif.d(var1) instanceof aiw;
    }
}

