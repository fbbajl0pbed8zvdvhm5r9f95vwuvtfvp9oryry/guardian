public class ayn extends ayw {
    public ayn(long var1, ayw var3) {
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
                if (!this.a(var5, var6, var8, var7, var3, var9, aif.r.az, aif.I.az)
                    && !this.b(var5, var6, var8, var7, var3, var9, aif.aa.az, aif.Z.az)
                    && !this.b(var5, var6, var8, var7, var3, var9, aif.ab.az, aif.Z.az)
                    && !this.b(var5, var6, var8, var7, var3, var9, aif.U.az, aif.t.az)) {
                    if (var9 == aif.q.az) {
                        int var10 = var5[var8 + 1 + (var7 + 1 - 1) * (var3 + 2)];
                        int var11 = var5[var8 + 1 + 1 + (var7 + 1) * (var3 + 2)];
                        int var12 = var5[var8 + 1 - 1 + (var7 + 1) * (var3 + 2)];
                        int var13 = var5[var8 + 1 + (var7 + 1 + 1) * (var3 + 2)];
                        if (var10 != aif.A.az && var11 != aif.A.az && var12 != aif.A.az && var13 != aif.A.az) {
                            var6[var8 + var7 * var3] = var9;
                        } else {
                            var6[var8 + var7 * var3] = aif.W.az;
                        }
                    } else if (var9 == aif.u.az) {
                        int var14 = var5[var8 + 1 + (var7 + 1 - 1) * (var3 + 2)];
                        int var15 = var5[var8 + 1 + 1 + (var7 + 1) * (var3 + 2)];
                        int var16 = var5[var8 + 1 - 1 + (var7 + 1) * (var3 + 2)];
                        int var17 = var5[var8 + 1 + (var7 + 1 + 1) * (var3 + 2)];
                        if (var14 == aif.q.az
                            || var15 == aif.q.az
                            || var16 == aif.q.az
                            || var17 == aif.q.az
                            || var14 == aif.S.az
                            || var15 == aif.S.az
                            || var16 == aif.S.az
                            || var17 == aif.S.az
                            || var14 == aif.A.az
                            || var15 == aif.A.az
                            || var16 == aif.A.az
                            || var17 == aif.A.az) {
                            var6[var8 + var7 * var3] = aif.p.az;
                        } else if (var14 != aif.J.az && var17 != aif.J.az && var15 != aif.J.az && var16 != aif.J.az) {
                            var6[var8 + var7 * var3] = var9;
                        } else {
                            var6[var8 + var7 * var3] = aif.L.az;
                        }
                    } else {
                        var6[var8 + var7 * var3] = var9;
                    }
                }
            }
        }

        return var6;
    }

    private boolean a(int[] var1, int[] var2, int var3, int var4, int var5, int var6, int var7, int var8) {
        if (!a(var6, var7)) {
            return false;
        }

        int var9 = var1[var3 + 1 + (var4 + 1 - 1) * (var5 + 2)];
        int var10 = var1[var3 + 1 + 1 + (var4 + 1) * (var5 + 2)];
        int var11 = var1[var3 + 1 - 1 + (var4 + 1) * (var5 + 2)];
        int var12 = var1[var3 + 1 + (var4 + 1 + 1) * (var5 + 2)];
        if (this.b(var9, var7) && this.b(var10, var7) && this.b(var11, var7) && this.b(var12, var7)) {
            var2[var3 + var4 * var5] = var6;
        } else {
            var2[var3 + var4 * var5] = var8;
        }

        return true;
    }

    private boolean b(int[] var1, int[] var2, int var3, int var4, int var5, int var6, int var7, int var8) {
        if (var6 != var7) {
            return false;
        }

        int var9 = var1[var3 + 1 + (var4 + 1 - 1) * (var5 + 2)];
        int var10 = var1[var3 + 1 + 1 + (var4 + 1) * (var5 + 2)];
        int var11 = var1[var3 + 1 - 1 + (var4 + 1) * (var5 + 2)];
        int var12 = var1[var3 + 1 + (var4 + 1 + 1) * (var5 + 2)];
        if (a(var9, var7) && a(var10, var7) && a(var11, var7) && a(var12, var7)) {
            var2[var3 + var4 * var5] = var6;
        } else {
            var2[var3 + var4 * var5] = var8;
        }

        return true;
    }

    private boolean b(int var1, int var2) {
        if (a(var1, var2)) {
            return true;
        } else {
            aif var3 = aif.d(var1);
            aif var4 = aif.d(var2);
            if (var3 != null && var4 != null) {
                aih var5 = var3.m();
                aih var6 = var4.m();
                return var5 == var6 || var5 == aih.c || var6 == aih.c;
            } else {
                return false;
            }
        }
    }
}

