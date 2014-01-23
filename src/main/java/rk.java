public class rk extends rj {
    private ru q;

    public rk(String var1, ru var2, ru var3) {
        super(var1, var2);
        this.q = var3;
    }

    @Override
    public ru i() {
        return this.p;
    }

    @Override
    public ru j() {
        return this.q;
    }

    @Override
    public fv b(sr var1) {
        fv var2 = this.q == null ? this.p.c_() : this.q.c_();
        ado var3 = this.q instanceof sr ? ((sr)this.q).bh() : null;
        String var4 = "death.attack." + this.o;
        String var5 = var4 + ".item";
        return var3 != null && var3.u() && dw.c(var5) ? new gd(var5, var1.c_(), var2, var3.E()) : new gd(var4, var1.c_(), var2);
    }
}

