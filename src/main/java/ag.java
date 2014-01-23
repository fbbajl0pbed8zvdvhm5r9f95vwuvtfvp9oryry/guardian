final class ag implements sf {
    ag(String var1, boolean var2) {
        this.a = var1;
        this.b = var2;
    }

    @Override
    public boolean a(ru var1) {
        if (!(var1 instanceof np)) {
            return false;
        }

        np var2 = (np)var1;
        bbo var3 = var2.bw();
        String var4 = var3 == null ? "" : var3.b();
        return var4.equals(this.a) != this.b;
    }
}

