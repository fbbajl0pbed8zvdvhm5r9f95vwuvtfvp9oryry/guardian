public class xt extends xk {
    public xt(ahn var1) {
        super(var1);
    }

    public xt(ahn var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    public boolean c(zh var1) {
        if (this.l != null && this.l instanceof zh && this.l != var1) {
            return true;
        }

        if (this.l != null && this.l != var1) {
            return false;
        }

        if (!this.o.C) {
            var1.a(this);
        }

        return true;
    }

    @Override
    public xm r() {
        return xm.a;
    }
}

