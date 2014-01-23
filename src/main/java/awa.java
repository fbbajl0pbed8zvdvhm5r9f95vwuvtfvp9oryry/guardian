import java.util.List;
import java.util.Random;

public class awa extends awj {
    private boolean a;

    public awa() {
    }

    public awa(int var1, Random var2, atz var3, de var4) {
        super(var1);
        this.g = var4;
        this.f = var3;
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
        var1.a("Mob", this.a);
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
        this.a = var1.n("Mob");
    }

    @Override
    public void a(awr var1, List var2, Random var3) {
        if (var1 != null) {
            ((awg)var1).b = this;
        }
    }

    public static awa a(List var0, Random var1, int var2, int var3, int var4, de var5, int var6) {
        atz var7 = atz.a(var2, var3, var4, -4, -1, 0, 11, 8, 16, var5);
        return a(var7) && awr.a(var0, var7) == null ? new awa(var6, var1, var7, var5) : null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        this.a(var1, var3, 0, 0, 0, 10, 7, 15, false, var2, avq.c());
        this.a(var1, var2, var3, awk.c, 4, 1, 0);
        int var4 = 6;
        this.a(var1, var3, 1, var4, 1, 1, var4, 14, false, var2, avq.c());
        this.a(var1, var3, 9, var4, 1, 9, var4, 14, false, var2, avq.c());
        this.a(var1, var3, 2, var4, 1, 8, var4, 2, false, var2, avq.c());
        this.a(var1, var3, 2, var4, 14, 8, var4, 14, false, var2, avq.c());
        this.a(var1, var3, 1, 1, 1, 2, 1, 4, false, var2, avq.c());
        this.a(var1, var3, 8, 1, 1, 9, 1, 4, false, var2, avq.c());
        this.a(var1, var3, 1, 1, 1, 1, 1, 3, ajz.k, ajz.k, false);
        this.a(var1, var3, 9, 1, 1, 9, 1, 3, ajz.k, ajz.k, false);
        this.a(var1, var3, 3, 1, 8, 7, 1, 12, false, var2, avq.c());
        this.a(var1, var3, 4, 1, 9, 6, 1, 11, ajz.k, ajz.k, false);

        for (byte var5 = 3; var5 < 14; var5 += 2) {
            this.a(var1, var3, 0, 3, var5, 0, 4, var5, ajz.aY, ajz.aY, false);
            this.a(var1, var3, 10, 3, var5, 10, 4, var5, ajz.aY, ajz.aY, false);
        }

        for (byte var13 = 2; var13 < 9; var13 += 2) {
            this.a(var1, var3, var13, 3, 15, var13, 4, 15, ajz.aY, ajz.aY, false);
        }

        int var14 = this.a(ajz.bg, 3);
        this.a(var1, var3, 4, 1, 5, 6, 1, 7, false, var2, avq.c());
        this.a(var1, var3, 4, 2, 6, 6, 2, 7, false, var2, avq.c());
        this.a(var1, var3, 4, 3, 7, 6, 3, 7, false, var2, avq.c());

        for (int var6 = 4; var6 <= 6; var6++) {
            this.a(var1, ajz.bg, var14, var6, 1, 4, var3);
            this.a(var1, ajz.bg, var14, var6, 2, 5, var3);
            this.a(var1, ajz.bg, var14, var6, 3, 6, var3);
        }

        int var15 = de.c.b();
        int var7 = de.d.b();
        int var8 = de.f.b();
        int var9 = de.e.b();
        if (this.g != null) {
            switch (this.g) {
                case d:
                    var15 = de.d.b();
                    var7 = de.c.b();
                    break;
                case e:
                    var15 = de.e.b();
                    var7 = de.f.b();
                    var8 = de.d.b();
                    var9 = de.c.b();
                    break;
                case f:
                    var15 = de.f.b();
                    var7 = de.e.b();
                    var8 = de.d.b();
                    var9 = de.c.b();
            }
        }

        this.a(var1, ajz.br, var15 + (var2.nextFloat() > 0.9F ? 4 : 0), 4, 3, 8, var3);
        this.a(var1, ajz.br, var15 + (var2.nextFloat() > 0.9F ? 4 : 0), 5, 3, 8, var3);
        this.a(var1, ajz.br, var15 + (var2.nextFloat() > 0.9F ? 4 : 0), 6, 3, 8, var3);
        this.a(var1, ajz.br, var7 + (var2.nextFloat() > 0.9F ? 4 : 0), 4, 3, 12, var3);
        this.a(var1, ajz.br, var7 + (var2.nextFloat() > 0.9F ? 4 : 0), 5, 3, 12, var3);
        this.a(var1, ajz.br, var7 + (var2.nextFloat() > 0.9F ? 4 : 0), 6, 3, 12, var3);
        this.a(var1, ajz.br, var8 + (var2.nextFloat() > 0.9F ? 4 : 0), 3, 3, 9, var3);
        this.a(var1, ajz.br, var8 + (var2.nextFloat() > 0.9F ? 4 : 0), 3, 3, 10, var3);
        this.a(var1, ajz.br, var8 + (var2.nextFloat() > 0.9F ? 4 : 0), 3, 3, 11, var3);
        this.a(var1, ajz.br, var9 + (var2.nextFloat() > 0.9F ? 4 : 0), 7, 3, 9, var3);
        this.a(var1, ajz.br, var9 + (var2.nextFloat() > 0.9F ? 4 : 0), 7, 3, 10, var3);
        this.a(var1, ajz.br, var9 + (var2.nextFloat() > 0.9F ? 4 : 0), 7, 3, 11, var3);
        if (!this.a) {
            var4 = this.a(3);
            cw var10 = new cw(this.a(5, 6), var4, this.b(5, 6));
            if (var3.b(var10)) {
                this.a = true;
                var1.d(var10, ajz.ac, 0, 2);
                aqj var11 = (aqj)var1.r(var10);
                if (var11 != null) {
                    var11.a().a("Silverfish");
                }
            }
        }

        return true;
    }
}

