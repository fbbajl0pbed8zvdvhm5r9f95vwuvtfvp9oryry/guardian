import java.util.List;
import java.util.Random;

public class avy extends awj {
    private static final qo[] a = new qo[]{new qo(adp.aG, 0, 1, 3, 20), new qo(adp.aF, 0, 2, 7, 20), new qo(adp.bJ, 0, 1, 1, 1), new qo(adp.aL, 0, 1, 1, 1)};
    private boolean b;

    public avy() {
    }

    public avy(int var1, Random var2, atz var3, de var4) {
        super(var1);
        this.g = var4;
        this.d = this.a(var2);
        this.f = var3;
        this.b = var3.d() > 6;
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
        var1.a("Tall", this.b);
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
        this.b = var1.n("Tall");
    }

    public static avy a(List var0, Random var1, int var2, int var3, int var4, de var5, int var6) {
        atz var7 = atz.a(var2, var3, var4, -4, -1, 0, 14, 11, 15, var5);
        if (!a(var7) || awr.a(var0, var7) != null) {
            var7 = atz.a(var2, var3, var4, -4, -1, 0, 14, 6, 15, var5);
            if (!a(var7) || awr.a(var0, var7) != null) {
                return null;
            }
        }

        return new avy(var6, var1, var7, var5);
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (this.a(var1, var3)) {
            return false;
        }

        byte var4 = 11;
        if (!this.b) {
            var4 = 6;
        }

        this.a(var1, var3, 0, 0, 0, 13, var4 - 1, 14, true, var2, avq.c());
        this.a(var1, var2, var3, this.d, 4, 1, 0);
        this.a(var1, var3, var2, 0.07F, 2, 1, 1, 11, 4, 13, ajz.G, ajz.G, false);
        boolean var5 = true;
        byte var6 = 12;

        for (int var7 = 1; var7 <= 13; var7++) {
            if ((var7 - 1) % 4 == 0) {
                this.a(var1, var3, 1, 1, var7, 1, 4, var7, ajz.f, ajz.f, false);
                this.a(var1, var3, 12, 1, var7, 12, 4, var7, ajz.f, ajz.f, false);
                this.a(var1, ajz.aa, 0, 2, 3, var7, var3);
                this.a(var1, ajz.aa, 0, 11, 3, var7, var3);
                if (this.b) {
                    this.a(var1, var3, 1, 6, var7, 1, 9, var7, ajz.f, ajz.f, false);
                    this.a(var1, var3, 12, 6, var7, 12, 9, var7, ajz.f, ajz.f, false);
                }
            } else {
                this.a(var1, var3, 1, 1, var7, 1, 4, var7, ajz.X, ajz.X, false);
                this.a(var1, var3, 12, 1, var7, 12, 4, var7, ajz.X, ajz.X, false);
                if (this.b) {
                    this.a(var1, var3, 1, 6, var7, 1, 9, var7, ajz.X, ajz.X, false);
                    this.a(var1, var3, 12, 6, var7, 12, 9, var7, ajz.X, ajz.X, false);
                }
            }
        }

        for (byte var10 = 3; var10 < 12; var10 += 2) {
            this.a(var1, var3, 3, 1, var10, 4, 3, var10, ajz.X, ajz.X, false);
            this.a(var1, var3, 6, 1, var10, 7, 3, var10, ajz.X, ajz.X, false);
            this.a(var1, var3, 9, 1, var10, 10, 3, var10, ajz.X, ajz.X, false);
        }

        if (this.b) {
            this.a(var1, var3, 1, 5, 1, 3, 5, 13, ajz.f, ajz.f, false);
            this.a(var1, var3, 10, 5, 1, 12, 5, 13, ajz.f, ajz.f, false);
            this.a(var1, var3, 4, 5, 1, 9, 5, 2, ajz.f, ajz.f, false);
            this.a(var1, var3, 4, 5, 12, 9, 5, 13, ajz.f, ajz.f, false);
            this.a(var1, ajz.f, 0, 9, 5, 11, var3);
            this.a(var1, ajz.f, 0, 8, 5, 11, var3);
            this.a(var1, ajz.f, 0, 9, 5, 10, var3);
            this.a(var1, var3, 3, 6, 2, 3, 6, 12, ajz.aJ, ajz.aJ, false);
            this.a(var1, var3, 10, 6, 2, 10, 6, 10, ajz.aJ, ajz.aJ, false);
            this.a(var1, var3, 4, 6, 2, 9, 6, 2, ajz.aJ, ajz.aJ, false);
            this.a(var1, var3, 4, 6, 12, 8, 6, 12, ajz.aJ, ajz.aJ, false);
            this.a(var1, ajz.aJ, 0, 9, 6, 11, var3);
            this.a(var1, ajz.aJ, 0, 8, 6, 11, var3);
            this.a(var1, ajz.aJ, 0, 9, 6, 10, var3);
            int var11 = this.a(ajz.ap, 3);
            this.a(var1, ajz.ap, var11, 10, 1, 13, var3);
            this.a(var1, ajz.ap, var11, 10, 2, 13, var3);
            this.a(var1, ajz.ap, var11, 10, 3, 13, var3);
            this.a(var1, ajz.ap, var11, 10, 4, 13, var3);
            this.a(var1, ajz.ap, var11, 10, 5, 13, var3);
            this.a(var1, ajz.ap, var11, 10, 6, 13, var3);
            this.a(var1, ajz.ap, var11, 10, 7, 13, var3);
            byte var8 = 7;
            byte var9 = 7;
            this.a(var1, ajz.aJ, 0, var8 - 1, 9, var9, var3);
            this.a(var1, ajz.aJ, 0, var8, 9, var9, var3);
            this.a(var1, ajz.aJ, 0, var8 - 1, 8, var9, var3);
            this.a(var1, ajz.aJ, 0, var8, 8, var9, var3);
            this.a(var1, ajz.aJ, 0, var8 - 1, 7, var9, var3);
            this.a(var1, ajz.aJ, 0, var8, 7, var9, var3);
            this.a(var1, ajz.aJ, 0, var8 - 2, 7, var9, var3);
            this.a(var1, ajz.aJ, 0, var8 + 1, 7, var9, var3);
            this.a(var1, ajz.aJ, 0, var8 - 1, 7, var9 - 1, var3);
            this.a(var1, ajz.aJ, 0, var8 - 1, 7, var9 + 1, var3);
            this.a(var1, ajz.aJ, 0, var8, 7, var9 - 1, var3);
            this.a(var1, ajz.aJ, 0, var8, 7, var9 + 1, var3);
            this.a(var1, ajz.aa, 0, var8 - 2, 8, var9, var3);
            this.a(var1, ajz.aa, 0, var8 + 1, 8, var9, var3);
            this.a(var1, ajz.aa, 0, var8 - 1, 8, var9 - 1, var3);
            this.a(var1, ajz.aa, 0, var8 - 1, 8, var9 + 1, var3);
            this.a(var1, ajz.aa, 0, var8, 8, var9 - 1, var3);
            this.a(var1, ajz.aa, 0, var8, 8, var9 + 1, var3);
        }

        this.a(var1, var3, var2, 3, 3, 5, qo.a(a, adp.bR.a(var2, 1, 5, 2)), 1 + var2.nextInt(4));
        if (this.b) {
            this.a(var1, ajz.a, 0, 12, 9, 1, var3);
            this.a(var1, var3, var2, 12, 8, 1, qo.a(a, adp.bR.a(var2, 1, 5, 2)), 1 + var2.nextInt(4));
        }

        return true;
    }
}

