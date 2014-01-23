final class lh extends cz {
    private boolean b = true;

    @Override
    protected ado b(cx var1, ado var2) {
        ahn var3 = var1.i();
        cw var4 = var1.d().a(ald.b(var1.f()));
        if (var3.d(var4)) {
            var3.b(var4, ajz.ab);
            if (var2.a(1, var3.r)) {
                var2.b = 0;
            }
        } else if (var3.c(var4) == ajz.W) {
            ajz.W.b(var3, var4, 1);
            var3.h(var4);
        } else {
            this.b = false;
        }

        return var2;
    }

    @Override
    protected void a(cx var1) {
        if (this.b) {
            var1.i().b(1000, var1.d(), 0);
        } else {
            var1.i().b(1001, var1.d(), 0);
        }
    }
}

