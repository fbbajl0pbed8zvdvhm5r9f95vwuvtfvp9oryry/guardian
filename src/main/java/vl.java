public class vl extends vt {
    ws a;
    sr b;

    public vl(ws var1) {
        super(var1, false, true);
        this.a = var1;
        this.a(1);
    }

    @Override
    public boolean a() {
        vy var1 = this.a.ca();
        if (var1 == null) {
            return false;
        }

        this.b = var1.b(this.a);
        if (!this.a(this.b, false)) {
            if (this.c.aK().nextInt(20) == 0) {
                this.b = var1.c(this.a);
                return this.a(this.b, false);
            } else {
                return false;
            }
        } else {
            return true;
        }
    }

    @Override
    public void c() {
        this.a.d(this.b);
        super.c();
    }
}

