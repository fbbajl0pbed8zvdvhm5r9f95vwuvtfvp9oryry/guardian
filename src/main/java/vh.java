import java.util.List;

public class vh extends ue {
    private yw a;
    private ws b;
    private int c;
    private boolean d;

    public vh(yw var1) {
        this.a = var1;
        this.a(3);
    }

    @Override
    public boolean a() {
        if (this.a.d() >= 0) {
            return false;
        }

        if (!this.a.o.w()) {
            return false;
        }

        List var1 = this.a.o.a(ws.class, this.a.C.b(6.0, 2.0, 6.0));
        if (var1.isEmpty()) {
            return false;
        }

        for (ws var3 : var1) {
            if (var3.cc() > 0) {
                this.b = var3;
                break;
            }
        }

        return this.b != null;
    }

    @Override
    public boolean b() {
        return this.b.cc() > 0;
    }

    @Override
    public void c() {
        this.c = this.a.aK().nextInt(320);
        this.d = false;
        this.b.o().h();
    }

    @Override
    public void d() {
        this.b = null;
        this.a.o().h();
    }

    @Override
    public void e() {
        this.a.l().a(this.b, 30.0F, 30.0F);
        if (this.b.cc() == this.c) {
            this.a.o().a(this.b, 0.5);
            this.d = true;
        }

        if (this.d && this.a.f(this.b) < 4.0) {
            this.b.a(false);
            this.a.o().h();
        }
    }
}

