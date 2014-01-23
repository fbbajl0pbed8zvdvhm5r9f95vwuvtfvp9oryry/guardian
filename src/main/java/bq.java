public class bq extends v {
    @Override
    public String c() {
        return "playsound";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.playsound.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length < 2) {
            throw new cu(this.c(var1));
        }

        int var3 = 0;
        String var4 = var2[var3++];
        np var5 = a(var1, var2[var3++]);
        double var6 = var5.e_().n();
        if (var2.length > var3) {
            var6 = b(var6, var2[var3++], true);
        }

        double var8 = var5.e_().o();
        if (var2.length > var3) {
            var8 = b(var8, var2[var3++], 0, 0, false);
        }

        double var10 = var5.e_().p();
        if (var2.length > var3) {
            var10 = b(var10, var2[var3++], true);
        }

        double var12 = 1.0;
        if (var2.length > var3) {
            var12 = a(var2[var3++], (double)0.0, (double)Float.MAX_VALUE);
        }

        double var14 = 1.0;
        if (var2.length > var3) {
            var14 = a(var2[var3++], (double)0.0, (double)2.0);
        }

        double var16 = 0.0;
        if (var2.length > var3) {
            var16 = a(var2[var3++], (double)0.0, (double)1.0);
        }

        double var18 = var12 > 1.0 ? var12 * 16.0 : 16.0;
        double var20 = var5.f(var6, var8, var10);
        if (var20 > var18) {
            if (var16 <= 0.0) {
                throw new co("commands.playsound.playerTooFar", var5.b_());
            }

            double var22 = var6 - var5.s;
            double var24 = var8 - var5.t;
            double var26 = var10 - var5.u;
            double var28 = Math.sqrt(var22 * var22 + var24 * var24 + var26 * var26);
            if (var28 > 0.0) {
                var6 = var5.s + var22 / var28 * 2.0;
                var8 = var5.t + var24 / var28 * 2.0;
                var10 = var5.u + var26 / var28 * 2.0;
            }

            var12 = var16;
        }

        var5.a.a(new hq(var4, var6, var8, var10, (float)var12, (float)var14));
        a(var1, "commands.playsound.success", var4, var5.b_());
    }

    @Override
    public boolean b(String[] var1, int var2) {
        return var2 == 1;
    }
}

