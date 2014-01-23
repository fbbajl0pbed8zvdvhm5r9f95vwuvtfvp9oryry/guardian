import java.util.List;
import java.util.Random;

public class axi extends axm {
    private static final qo[] a = new qo[]{
        new qo(adp.i, 0, 1, 3, 3),
        new qo(adp.j, 0, 1, 5, 10),
        new qo(adp.k, 0, 1, 3, 5),
        new qo(adp.P, 0, 1, 3, 15),
        new qo(adp.e, 0, 1, 3, 15),
        new qo(adp.b, 0, 1, 1, 5),
        new qo(adp.l, 0, 1, 1, 5),
        new qo(adp.Z, 0, 1, 1, 5),
        new qo(adp.Y, 0, 1, 1, 5),
        new qo(adp.aa, 0, 1, 1, 5),
        new qo(adp.ab, 0, 1, 1, 5),
        new qo(adm.a(ajz.Z), 0, 3, 7, 5),
        new qo(adm.a(ajz.g), 0, 3, 7, 5),
        new qo(adp.av, 0, 1, 1, 3),
        new qo(adp.bX, 0, 1, 1, 1),
        new qo(adp.bY, 0, 1, 1, 1),
        new qo(adp.bZ, 0, 1, 1, 1)
    };
    private boolean b;

    public axi() {
    }

    public axi(axj var1, int var2, Random var3, atz var4, de var5) {
        super(var1, var2);
        this.g = var5;
        this.f = var4;
    }

    public static axi a(axj var0, List var1, Random var2, int var3, int var4, int var5, de var6, int var7) {
        atz var8 = atz.a(var3, var4, var5, 0, 0, 0, 10, 6, 7, var6);
        return a(var8) && awr.a(var1, var8) == null ? new axi(var0, var7, var2, var8, var6) : null;
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
        var1.a("Chest", this.b);
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
        this.b = var1.n("Chest");
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (this.k < 0) {
            this.k = this.b(var1, var3);
            if (this.k < 0) {
                return true;
            }

            this.f.a(0, this.k - this.f.e + 6 - 1, 0);
        }

        this.a(var1, var3, 0, 1, 0, 9, 4, 6, ajz.a, ajz.a, false);
        this.a(var1, var3, 0, 0, 0, 9, 0, 6, ajz.e, ajz.e, false);
        this.a(var1, var3, 0, 4, 0, 9, 4, 6, ajz.e, ajz.e, false);
        this.a(var1, var3, 0, 5, 0, 9, 5, 6, ajz.U, ajz.U, false);
        this.a(var1, var3, 1, 5, 1, 8, 5, 5, ajz.a, ajz.a, false);
        this.a(var1, var3, 1, 1, 0, 2, 3, 0, ajz.f, ajz.f, false);
        this.a(var1, var3, 0, 1, 0, 0, 4, 0, ajz.r, ajz.r, false);
        this.a(var1, var3, 3, 1, 0, 3, 4, 0, ajz.r, ajz.r, false);
        this.a(var1, var3, 0, 1, 6, 0, 4, 6, ajz.r, ajz.r, false);
        this.a(var1, ajz.f, 0, 3, 3, 1, var3);
        this.a(var1, var3, 3, 1, 2, 3, 3, 2, ajz.f, ajz.f, false);
        this.a(var1, var3, 4, 1, 3, 5, 3, 3, ajz.f, ajz.f, false);
        this.a(var1, var3, 0, 1, 1, 0, 3, 5, ajz.f, ajz.f, false);
        this.a(var1, var3, 1, 1, 6, 5, 3, 6, ajz.f, ajz.f, false);
        this.a(var1, var3, 5, 1, 0, 5, 3, 0, ajz.aJ, ajz.aJ, false);
        this.a(var1, var3, 9, 1, 0, 9, 3, 0, ajz.aJ, ajz.aJ, false);
        this.a(var1, var3, 6, 1, 4, 9, 4, 6, ajz.e, ajz.e, false);
        this.a(var1, ajz.k, 0, 7, 1, 5, var3);
        this.a(var1, ajz.k, 0, 8, 1, 5, var3);
        this.a(var1, ajz.aY, 0, 9, 2, 5, var3);
        this.a(var1, ajz.aY, 0, 9, 2, 4, var3);
        this.a(var1, var3, 7, 2, 4, 8, 2, 5, ajz.a, ajz.a, false);
        this.a(var1, ajz.e, 0, 6, 1, 3, var3);
        this.a(var1, ajz.al, 0, 6, 2, 3, var3);
        this.a(var1, ajz.al, 0, 6, 3, 3, var3);
        this.a(var1, ajz.T, 0, 8, 1, 1, var3);
        this.a(var1, ajz.aZ, 0, 0, 2, 2, var3);
        this.a(var1, ajz.aZ, 0, 0, 2, 4, var3);
        this.a(var1, ajz.aZ, 0, 2, 2, 6, var3);
        this.a(var1, ajz.aZ, 0, 4, 2, 6, var3);
        this.a(var1, ajz.aJ, 0, 2, 1, 4, var3);
        this.a(var1, ajz.aw, 0, 2, 2, 4, var3);
        this.a(var1, ajz.f, 0, 1, 1, 5, var3);
        this.a(var1, ajz.ad, this.a(ajz.ad, 3), 2, 1, 5, var3);
        this.a(var1, ajz.ad, this.a(ajz.ad, 1), 1, 1, 4, var3);
        if (!this.b && var3.b(new cw(this.a(5, 5), this.a(1), this.b(5, 5)))) {
            this.b = true;
            this.a(var1, var3, var2, 5, 1, 5, a, 3 + var2.nextInt(6));
        }

        for (int var4 = 6; var4 <= 8; var4++) {
            if (this.a(var1, var4, 0, -1, var3).o() == ayc.a && this.a(var1, var4, -1, -1, var3).o() != ayc.a) {
                this.a(var1, ajz.ar, this.a(ajz.ar, 3), var4, 0, -1, var3);
            }
        }

        for (int var6 = 0; var6 < 7; var6++) {
            for (int var5 = 0; var5 < 10; var5++) {
                this.b(var1, var5, 6, var6, var3);
                this.b(var1, ajz.e, 0, var5, -1, var6, var3);
            }
        }

        this.a(var1, var3, 7, 1, 1, 1);
        return true;
    }

    @Override
    protected int c(int var1, int var2) {
        return 3;
    }
}

