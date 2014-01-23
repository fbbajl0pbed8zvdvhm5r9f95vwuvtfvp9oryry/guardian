class lq extends la {
    lq(lp var1, ado var2) {
        this.c = var1;
        this.b = var2;
    }

    @Override
    protected zr a(ahn var1, dp var2) {
        return new zy(var1, var2.a(), var2.b(), var2.c(), this.b.m());
    }

    @Override
    protected float a() {
        return super.a() * 0.5F;
    }

    @Override
    protected float b() {
        return super.b() * 1.25F;
    }
}

