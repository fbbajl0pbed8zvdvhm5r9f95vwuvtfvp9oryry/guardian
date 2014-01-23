public class rj extends ri {
    protected ru p;

    public rj(String var1, ru var2) {
        super(var1);
        this.p = var2;
    }

    @Override
    public ru j() {
        return this.p;
    }

    @Override
    public fv b(sr var1) {
        ado var2 = this.p instanceof sr ? ((sr)this.p).bh() : null;
        String var3 = "death.attack." + this.o;
        String var4 = var3 + ".item";
        return var2 != null && var2.u() && dw.c(var4) ? new gd(var4, var1.c_(), this.p.c_(), var2.E()) : new gd(var3, var1.c_(), this.p.c_());
    }

    @Override
    public boolean r() {
        return this.p != null && this.p instanceof sr && !(this.p instanceof zh);
    }
}

