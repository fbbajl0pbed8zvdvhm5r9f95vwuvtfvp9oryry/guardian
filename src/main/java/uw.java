public class uw extends ty {
    boolean g;
    int h;

    public uw(ss var1, boolean var2) {
        super(var1);
        this.a = var1;
        this.g = var2;
    }

    @Override
    public boolean b() {
        return this.g && this.h > 0 && super.b();
    }

    @Override
    public void c() {
        this.h = 20;
        this.c.b(this.a.o, this.b, true);
    }

    @Override
    public void d() {
        if (this.g) {
            this.c.b(this.a.o, this.b, false);
        }
    }

    @Override
    public void e() {
        this.h--;
        super.e();
    }
}

