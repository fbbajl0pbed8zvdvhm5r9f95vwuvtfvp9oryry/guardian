import java.util.Random;

public class ua extends ue {
    private sz a;
    private double b;
    private double c;
    private double d;
    private double e;
    private ahn f;

    public ua(sz var1, double var2) {
        this.a = var1;
        this.e = var2;
        this.f = var1.o;
        this.a(1);
    }

    @Override
    public boolean a() {
        if (!this.f.w()) {
            return false;
        }

        if (!this.a.am()) {
            return false;
        }

        if (!this.f.j(new cw(this.a.s, this.a.C.b, this.a.u))) {
            return false;
        }

        bbg var1 = this.f();
        if (var1 == null) {
            return false;
        }

        this.b = var1.a;
        this.c = var1.b;
        this.d = var1.c;
        return true;
    }

    @Override
    public boolean b() {
        return !this.a.o().g();
    }

    @Override
    public void c() {
        this.a.o().a(this.b, this.c, this.d, this.e);
    }

    private bbg f() {
        Random var1 = this.a.aK();
        cw var2 = new cw(this.a.s, this.a.C.b, this.a.u);

        for (int var3 = 0; var3 < 10; var3++) {
            cw var4 = var2.a(var1.nextInt(20) - 10, var1.nextInt(6) - 3, var1.nextInt(20) - 10);
            if (!this.f.j(var4) && this.a.a(var4) < 0.0F) {
                return new bbg(var4.n(), var4.o(), var4.p());
            }
        }

        return null;
    }
}

