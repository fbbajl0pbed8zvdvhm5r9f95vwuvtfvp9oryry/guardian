public class ani {
    private final ahn a;
    private final dg b;
    private final de c;
    private final de d;
    private int e = 0;
    private cw f;
    private int g;
    private int h;

    public ani(ahn var1, cw var2, dg var3) {
        this.a = var1;
        this.b = var3;
        if (var3 == dg.a) {
            this.d = de.f;
            this.c = de.e;
        } else {
            this.d = de.c;
            this.c = de.d;
        }

        cw var4 = var2;

        while (var2.o() > var4.o() - 21 && var2.o() > 0 && this.a(var1.c(var2.b()))) {
            var2 = var2.b();
        }

        int var5 = this.a(var2, this.d) - 1;
        if (var5 >= 0) {
            this.f = var2.a(this.d, var5);
            this.h = this.a(this.f, this.c);
            if (this.h < 2 || this.h > 21) {
                this.f = null;
                this.h = 0;
            }
        }

        if (this.f != null) {
            this.g = this.a();
        }
    }

    protected int a(cw var1, de var2) {
        int var3;
        for (var3 = 0; var3 < 22; var3++) {
            cw var4 = var1.a(var2, var3);
            if (!this.a(this.a.c(var4)) || this.a.c(var4.b()) != ajz.Z) {
                break;
            }
        }

        aju var5 = this.a.c(var1.a(var2, var3));
        return var5 == ajz.Z ? var3 : 0;
    }

    protected int a() {
        label56:
        for (this.g = 0; this.g < 21; this.g++) {
            for (int var1 = 0; var1 < this.h; var1++) {
                cw var2 = this.f.a(this.c, var1).b(this.g);
                aju var3 = this.a.c(var2);
                if (!this.a(var3)) {
                    break label56;
                }

                if (var3 == ajz.aO) {
                    this.e++;
                }

                if (var1 == 0) {
                    var3 = this.a.c(var2.a(this.d));
                    if (var3 != ajz.Z) {
                        break label56;
                    }
                } else if (var1 == this.h - 1) {
                    var3 = this.a.c(var2.a(this.c));
                    if (var3 != ajz.Z) {
                        break label56;
                    }
                }
            }
        }

        for (int var4 = 0; var4 < this.h; var4++) {
            if (this.a.c(this.f.a(this.c, var4).b(this.g)) != ajz.Z) {
                this.g = 0;
                break;
            }
        }

        if (this.g <= 21 && this.g >= 3) {
            return this.g;
        }

        this.f = null;
        this.h = 0;
        this.g = 0;
        return 0;
    }

    protected boolean a(aju var1) {
        return var1.J == ayc.a || var1 == ajz.ab || var1 == ajz.aO;
    }

    public boolean b() {
        return this.f != null && this.h >= 2 && this.h <= 21 && this.g >= 3 && this.g <= 21;
    }

    public void c() {
        for (int var1 = 0; var1 < this.h; var1++) {
            cw var2 = this.f.a(this.c, var1);

            for (int var3 = 0; var3 < this.g; var3++) {
                this.a.d(var2.b(var3), ajz.aO, anh.a(this.b), 2);
            }
        }
    }
}

