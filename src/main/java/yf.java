public class yf extends yh {
    public yf(ahn var1) {
        super(var1);
        this.L *= 6.0F;
        this.a((float)(this.M * 6.0F), this.N * 6.0F);
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.a).a(100.0);
        this.a(yk.d).a(0.5);
        this.a(yk.e).a(50.0);
    }

    @Override
    public float a(cw var1) {
        return this.o.o(var1) - 0.5F;
    }
}

