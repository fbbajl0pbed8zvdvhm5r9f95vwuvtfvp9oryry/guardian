import java.util.List;
import java.util.Random;

public class auf extends awr {
    private de a;
    private boolean b;

    public auf() {
    }

    @Override
    protected void a(ea var1) {
        var1.a("tf", this.b);
        var1.a("D", this.a.b());
    }

    @Override
    protected void b(ea var1) {
        this.b = var1.n("tf");
        this.a = de.b(var1.f("D"));
    }

    public auf(int var1, Random var2, atz var3, de var4) {
        super(var1);
        this.a = var4;
        this.f = var3;
        this.b = var3.d() > 3;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public static atz a(List var0, Random var1, int var2, int var3, int var4, de var5) {
        atz var6 = new atz(var2, var3, var4, var2, var3 + 2, var4);
        if (var1.nextInt(4) == 0) {
            var6.e += 4;
        }

        switch (var5) {
            case c:
                var6.a = var2 - 1;
                var6.d = var2 + 3;
                var6.c = var4 - 4;
                break;
            case d:
                var6.a = var2 - 1;
                var6.d = var2 + 3;
                var6.f = var4 + 4;
                break;
            case e:
                var6.a = var2 - 4;
                var6.c = var4 - 1;
                var6.f = var4 + 3;
                break;
            case f:
                var6.d = var2 + 4;
                var6.c = var4 - 1;
                var6.f = var4 + 3;
        }

        return awr.a(var0, var6) != null ? null : var6;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public void a(awr var1, List var2, Random var3) {
        int var4 = this.d();
        switch (this.a) {
            case c:
                auc.a(var1, var2, var3, this.f.a + 1, this.f.b, this.f.c - 1, de.c, var4);
                auc.a(var1, var2, var3, this.f.a - 1, this.f.b, this.f.c + 1, de.e, var4);
                auc.a(var1, var2, var3, this.f.d + 1, this.f.b, this.f.c + 1, de.f, var4);
                break;
            case d:
                auc.a(var1, var2, var3, this.f.a + 1, this.f.b, this.f.f + 1, de.d, var4);
                auc.a(var1, var2, var3, this.f.a - 1, this.f.b, this.f.c + 1, de.e, var4);
                auc.a(var1, var2, var3, this.f.d + 1, this.f.b, this.f.c + 1, de.f, var4);
                break;
            case e:
                auc.a(var1, var2, var3, this.f.a + 1, this.f.b, this.f.c - 1, de.c, var4);
                auc.a(var1, var2, var3, this.f.a + 1, this.f.b, this.f.f + 1, de.d, var4);
                auc.a(var1, var2, var3, this.f.a - 1, this.f.b, this.f.c + 1, de.e, var4);
                break;
            case f:
                auc.a(var1, var2, var3, this.f.a + 1, this.f.b, this.f.c - 1, de.c, var4);
                auc.a(var1, var2, var3, this.f.a + 1, this.f.b, this.f.f + 1, de.d, var4);
                auc.a(var1, var2, var3, this.f.d + 1, this.f.b, this.f.c + 1, de.f, var4);
        }

        if (this.b) {
            if (var3.nextBoolean()) {
                auc.a(var1, var2, var3, this.f.a + 1, this.f.b + 3 + 1, this.f.c - 1, de.c, var4);
            }

            if (var3.nextBoolean()) {
                auc.a(var1, var2, var3, this.f.a - 1, this.f.b + 3 + 1, this.f.c + 1, de.e, var4);
            }

            if (var3.nextBoolean()) {
                auc.a(var1, var2, var3, this.f.d + 1, this.f.b + 3 + 1, this.f.c + 1, de.f, var4);
            }

            if (var3.nextBoolean()) {
                auc.a(var1, var2, var3, this.f.a + 1, this.f.b + 3 + 1, this.f.f + 1, de.d, var4);
            }
        }
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (this.a(var1, var3)) {
            return false;
        }

        if (this.b) {
            this.a(var1, var3, this.f.a + 1, this.f.b, this.f.c, this.f.d - 1, this.f.b + 3 - 1, this.f.f, ajz.a, ajz.a, false);
            this.a(var1, var3, this.f.a, this.f.b, this.f.c + 1, this.f.d, this.f.b + 3 - 1, this.f.f - 1, ajz.a, ajz.a, false);
            this.a(var1, var3, this.f.a + 1, this.f.e - 2, this.f.c, this.f.d - 1, this.f.e, this.f.f, ajz.a, ajz.a, false);
            this.a(var1, var3, this.f.a, this.f.e - 2, this.f.c + 1, this.f.d, this.f.e, this.f.f - 1, ajz.a, ajz.a, false);
            this.a(var1, var3, this.f.a + 1, this.f.b + 3, this.f.c + 1, this.f.d - 1, this.f.b + 3, this.f.f - 1, ajz.a, ajz.a, false);
        } else {
            this.a(var1, var3, this.f.a + 1, this.f.b, this.f.c, this.f.d - 1, this.f.e, this.f.f, ajz.a, ajz.a, false);
            this.a(var1, var3, this.f.a, this.f.b, this.f.c + 1, this.f.d, this.f.e, this.f.f - 1, ajz.a, ajz.a, false);
        }

        this.a(var1, var3, this.f.a + 1, this.f.b, this.f.c + 1, this.f.a + 1, this.f.e, this.f.c + 1, ajz.f, ajz.a, false);
        this.a(var1, var3, this.f.a + 1, this.f.b, this.f.f - 1, this.f.a + 1, this.f.e, this.f.f - 1, ajz.f, ajz.a, false);
        this.a(var1, var3, this.f.d - 1, this.f.b, this.f.c + 1, this.f.d - 1, this.f.e, this.f.c + 1, ajz.f, ajz.a, false);
        this.a(var1, var3, this.f.d - 1, this.f.b, this.f.f - 1, this.f.d - 1, this.f.e, this.f.f - 1, ajz.f, ajz.a, false);

        for (int var4 = this.f.a; var4 <= this.f.d; var4++) {
            for (int var5 = this.f.c; var5 <= this.f.f; var5++) {
                if (this.a(var1, var4, this.f.b - 1, var5, var3).o() == ayc.a) {
                    this.a(var1, ajz.f, 0, var4, this.f.b - 1, var5, var3);
                }
            }
        }

        return true;
    }
}

