class pv {
    final long a;
    Object b;
    pv c;
    final int d;

    pv(int var1, long var2, Object var4, pv var5) {
        this.b = var4;
        this.c = var5;
        this.a = var2;
        this.d = var1;
    }

    public final long a() {
        return this.a;
    }

    public final Object b() {
        return this.b;
    }

    @Override
    public final boolean equals(Object var1) {
        if (!(var1 instanceof pv)) {
            return false;
        }

        pv var2 = (pv)var1;
        Long var3 = this.a();
        Long var4 = var2.a();
        if (var3 == var4 || var3 != null && var3.equals(var4)) {
            Object var5 = this.b();
            Object var6 = var2.b();
            if (var5 == var6 || var5 != null && var5.equals(var6)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public final int hashCode() {
        return pu.f(this.a);
    }

    @Override
    public final String toString() {
        return this.a() + "=" + this.b();
    }
}

