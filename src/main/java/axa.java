import java.util.List;
import java.util.Random;

public class axa extends axm {
    private aju a;
    private aju b;
    private aju c;
    private aju d;

    public axa() {
    }

    public axa(axj var1, int var2, Random var3, atz var4, de var5) {
        super(var1, var2);
        this.g = var5;
        this.f = var4;
        this.a = this.a(var3);
        this.b = this.a(var3);
        this.c = this.a(var3);
        this.d = this.a(var3);
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
        var1.a("CA", aju.c.b(this.a));
        var1.a("CB", aju.c.b(this.b));
        var1.a("CC", aju.c.b(this.c));
        var1.a("CD", aju.c.b(this.d));
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
        this.a = aju.e(var1.f("CA"));
        this.b = aju.e(var1.f("CB"));
        this.c = aju.e(var1.f("CC"));
        this.d = aju.e(var1.f("CD"));
    }

    private aju a(Random var1) {
        switch (var1.nextInt(5)) {
            case 0:
                return ajz.bM;
            case 1:
                return ajz.bN;
            default:
                return ajz.aj;
        }
    }

    public static axa a(axj var0, List var1, Random var2, int var3, int var4, int var5, de var6, int var7) {
        atz var8 = atz.a(var3, var4, var5, 0, 0, 0, 13, 4, 9, var6);
        return a(var8) && awr.a(var1, var8) == null ? new axa(var0, var7, var2, var8, var6) : null;
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (this.k < 0) {
            this.k = this.b(var1, var3);
            if (this.k < 0) {
                return true;
            }

            this.f.a(0, this.k - this.f.e + 4 - 1, 0);
        }

        this.a(var1, var3, 0, 1, 0, 12, 4, 8, ajz.a, ajz.a, false);
        this.a(var1, var3, 1, 0, 1, 2, 0, 7, ajz.ak, ajz.ak, false);
        this.a(var1, var3, 4, 0, 1, 5, 0, 7, ajz.ak, ajz.ak, false);
        this.a(var1, var3, 7, 0, 1, 8, 0, 7, ajz.ak, ajz.ak, false);
        this.a(var1, var3, 10, 0, 1, 11, 0, 7, ajz.ak, ajz.ak, false);
        this.a(var1, var3, 0, 0, 0, 0, 0, 8, ajz.r, ajz.r, false);
        this.a(var1, var3, 6, 0, 0, 6, 0, 8, ajz.r, ajz.r, false);
        this.a(var1, var3, 12, 0, 0, 12, 0, 8, ajz.r, ajz.r, false);
        this.a(var1, var3, 1, 0, 0, 11, 0, 0, ajz.r, ajz.r, false);
        this.a(var1, var3, 1, 0, 8, 11, 0, 8, ajz.r, ajz.r, false);
        this.a(var1, var3, 3, 0, 1, 3, 0, 7, ajz.j, ajz.j, false);
        this.a(var1, var3, 9, 0, 1, 9, 0, 7, ajz.j, ajz.j, false);

        for (int var4 = 1; var4 <= 7; var4++) {
            this.a(var1, this.a, py.a(var2, 2, 7), 1, 1, var4, var3);
            this.a(var1, this.a, py.a(var2, 2, 7), 2, 1, var4, var3);
            this.a(var1, this.b, py.a(var2, 2, 7), 4, 1, var4, var3);
            this.a(var1, this.b, py.a(var2, 2, 7), 5, 1, var4, var3);
            this.a(var1, this.c, py.a(var2, 2, 7), 7, 1, var4, var3);
            this.a(var1, this.c, py.a(var2, 2, 7), 8, 1, var4, var3);
            this.a(var1, this.d, py.a(var2, 2, 7), 10, 1, var4, var3);
            this.a(var1, this.d, py.a(var2, 2, 7), 11, 1, var4, var3);
        }

        for (int var6 = 0; var6 < 9; var6++) {
            for (int var5 = 0; var5 < 13; var5++) {
                this.b(var1, var5, 4, var6, var3);
                this.b(var1, ajz.d, 0, var5, -1, var6, var3);
            }
        }

        return true;
    }
}

