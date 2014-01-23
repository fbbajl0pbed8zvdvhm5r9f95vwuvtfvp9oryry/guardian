public abstract class aqi extends app implements qw, qz {
    private qy a = null;

    @Override
    public void a(ea var1) {
        super.a(var1);
        this.a = qy.b(var1);
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        if (this.a != null) {
            this.a.a(var1);
        }
    }

    @Override
    public boolean j() {
        return this.a != null && !this.a.a();
    }

    @Override
    public qy k() {
        return this.a;
    }

    @Override
    public void a(qy var1) {
        this.a = var1;
    }

    @Override
    public fv c_() {
        return this.d() ? new gc(this.b_()) : new gd(this.b_());
    }
}

