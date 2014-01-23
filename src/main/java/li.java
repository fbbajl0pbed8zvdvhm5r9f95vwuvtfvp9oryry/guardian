final class li extends cz {
    private boolean b = true;

    @Override
    protected ado b(cx var1, ado var2) {
        if (var2.k() == 15) {
            ahn var3 = var1.i();
            cw var4 = var1.d().a(ald.b(var1.f()));
            if (acu.a(var2, var3, var4)) {
                if (!var3.C) {
                    var3.b(2005, var4, 0);
                }
            } else {
                this.b = false;
            }

            return var2;
        } else {
            return super.b(var1, var2);
        }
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

