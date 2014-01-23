public class xz extends yo {
    public xz(ahn var1) {
        super(var1);
        this.a((float)0.7F, 0.5F);
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.a).a(12.0);
    }

    @Override
    public boolean o(ru var1) {
        if (super.o(var1)) {
            if (var1 instanceof sr) {
                byte var2 = 0;
                if (this.o.aa() == qs.c) {
                    var2 = 7;
                } else if (this.o.aa() == qs.d) {
                    var2 = 15;
                }

                if (var2 > 0) {
                    ((sr)var1).c(new rq(rp.u.H, var2 * 20, 0));
                }
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public su a(su var1) {
        return var1;
    }
}

