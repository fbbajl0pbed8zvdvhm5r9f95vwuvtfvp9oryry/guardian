public class adu extends adm {
    private static final dc a = new adv();
    private final xm b;

    public adu(xm var1) {
        this.h = 1;
        this.b = var1;
        this.a(ace.e);
        ald.a.a(this, a);
    }

    @Override
    public boolean a(ado var1, zh var2, ahn var3, cw var4, de var5, float var6, float var7, float var8) {
        if (ajq.a(var3.c(var4))) {
            if (!var3.C) {
                xk var9 = xk.a(var3, var4.n() + 0.5F, var4.o() + 0.5F, var4.p() + 0.5F, this.b);
                if (var1.u()) {
                    var9.a(var1.s());
                }

                var3.d(var9);
            }

            var1.b--;
            return true;
        } else {
            return false;
        }
    }
}

