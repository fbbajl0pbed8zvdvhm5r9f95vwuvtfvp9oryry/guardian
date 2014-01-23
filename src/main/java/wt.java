public abstract class wt extends sz implements rs {
    public wt(ahn var1) {
        super(var1);
    }

    @Override
    public boolean aG() {
        return true;
    }

    @Override
    public boolean bz() {
        return this.o.b(this.C);
    }

    @Override
    public int s() {
        return 120;
    }

    @Override
    protected boolean x() {
        return true;
    }

    @Override
    protected int e(zh var1) {
        return 1 + this.o.r.nextInt(3);
    }

    @Override
    public void F() {
        int var1 = this.as();
        super.F();
        if (this.aa() && !this.P()) {
            this.h(--var1);
            if (this.as() == -20) {
                this.h(0);
                this.a(ri.e, 2.0F);
            }
        } else {
            this.h(300);
        }
    }
}

