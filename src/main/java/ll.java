final class ll extends cz {
    private boolean b = true;

    @Override
    protected ado b(cx var1, ado var2) {
        ahn var3 = var1.i();
        cw var4 = var1.d().a(ald.b(var1.f()));
        ano var5 = (ano)ajz.aK;
        if (var3.d(var4) && var5.l(var3, var4)) {
            if (!var3.C) {
                var3.d(var4, var5, 0, 3);
            }

            var2.b--;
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

