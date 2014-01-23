import java.util.Random;

public class avk extends avm {
    private boolean e;
    private boolean i;
    private boolean j;
    private boolean k;
    private static final qo[] l = new qo[]{
        new qo(adp.i, 0, 1, 3, 3),
        new qo(adp.j, 0, 1, 5, 10),
        new qo(adp.k, 0, 2, 7, 15),
        new qo(adp.bC, 0, 1, 3, 2),
        new qo(adp.aS, 0, 4, 6, 20),
        new qo(adp.bh, 0, 3, 7, 16),
        new qo(adp.av, 0, 1, 1, 3),
        new qo(adp.bX, 0, 1, 1, 1),
        new qo(adp.bY, 0, 1, 1, 1),
        new qo(adp.bZ, 0, 1, 1, 1)
    };
    private static final qo[] m = new qo[]{new qo(adp.g, 0, 2, 7, 30)};
    private static avl n = new avl(null);

    public avk() {
    }

    public avk(Random var1, int var2, int var3) {
        super(var1, var2, 64, var3, 12, 10, 15);
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
        var1.a("placedMainChest", this.e);
        var1.a("placedHiddenChest", this.i);
        var1.a("placedTrap1", this.j);
        var1.a("placedTrap2", this.k);
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
        this.e = var1.n("placedMainChest");
        this.i = var1.n("placedHiddenChest");
        this.j = var1.n("placedTrap1");
        this.k = var1.n("placedTrap2");
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (!this.a(var1, var3, 0)) {
            return false;
        }

        int var4 = this.a(ajz.ar, 3);
        int var5 = this.a(ajz.ar, 2);
        int var6 = this.a(ajz.ar, 0);
        int var7 = this.a(ajz.ar, 1);
        this.a(var1, var3, 0, -4, 0, this.a - 1, 0, this.c - 1, false, var2, n);
        this.a(var1, var3, 2, 1, 2, 9, 2, 2, false, var2, n);
        this.a(var1, var3, 2, 1, 12, 9, 2, 12, false, var2, n);
        this.a(var1, var3, 2, 1, 3, 2, 2, 11, false, var2, n);
        this.a(var1, var3, 9, 1, 3, 9, 2, 11, false, var2, n);
        this.a(var1, var3, 1, 3, 1, 10, 6, 1, false, var2, n);
        this.a(var1, var3, 1, 3, 13, 10, 6, 13, false, var2, n);
        this.a(var1, var3, 1, 3, 2, 1, 6, 12, false, var2, n);
        this.a(var1, var3, 10, 3, 2, 10, 6, 12, false, var2, n);
        this.a(var1, var3, 2, 3, 2, 9, 3, 12, false, var2, n);
        this.a(var1, var3, 2, 6, 2, 9, 6, 12, false, var2, n);
        this.a(var1, var3, 3, 7, 3, 8, 7, 11, false, var2, n);
        this.a(var1, var3, 4, 8, 4, 7, 8, 10, false, var2, n);
        this.a(var1, var3, 3, 1, 3, 8, 2, 11);
        this.a(var1, var3, 4, 3, 6, 7, 3, 9);
        this.a(var1, var3, 2, 4, 2, 9, 5, 12);
        this.a(var1, var3, 4, 6, 5, 7, 6, 9);
        this.a(var1, var3, 5, 7, 6, 6, 7, 8);
        this.a(var1, var3, 5, 1, 2, 6, 2, 2);
        this.a(var1, var3, 5, 2, 12, 6, 2, 12);
        this.a(var1, var3, 5, 5, 1, 6, 5, 1);
        this.a(var1, var3, 5, 5, 13, 6, 5, 13);
        this.a(var1, ajz.a, 0, 1, 5, 5, var3);
        this.a(var1, ajz.a, 0, 10, 5, 5, var3);
        this.a(var1, ajz.a, 0, 1, 5, 9, var3);
        this.a(var1, ajz.a, 0, 10, 5, 9, var3);

        for (byte var8 = 0; var8 <= 14; var8 += 14) {
            this.a(var1, var3, 2, 4, var8, 2, 5, var8, false, var2, n);
            this.a(var1, var3, 4, 4, var8, 4, 5, var8, false, var2, n);
            this.a(var1, var3, 7, 4, var8, 7, 5, var8, false, var2, n);
            this.a(var1, var3, 9, 4, var8, 9, 5, var8, false, var2, n);
        }

        this.a(var1, var3, 5, 6, 0, 6, 6, 0, false, var2, n);

        for (byte var10 = 0; var10 <= 11; var10 += 11) {
            for (byte var9 = 2; var9 <= 12; var9 += 2) {
                this.a(var1, var3, var10, 4, var9, var10, 5, var9, false, var2, n);
            }

            this.a(var1, var3, var10, 6, 5, var10, 6, 5, false, var2, n);
            this.a(var1, var3, var10, 6, 9, var10, 6, 9, false, var2, n);
        }

        this.a(var1, var3, 2, 7, 2, 2, 9, 2, false, var2, n);
        this.a(var1, var3, 9, 7, 2, 9, 9, 2, false, var2, n);
        this.a(var1, var3, 2, 7, 12, 2, 9, 12, false, var2, n);
        this.a(var1, var3, 9, 7, 12, 9, 9, 12, false, var2, n);
        this.a(var1, var3, 4, 9, 4, 4, 9, 4, false, var2, n);
        this.a(var1, var3, 7, 9, 4, 7, 9, 4, false, var2, n);
        this.a(var1, var3, 4, 9, 10, 4, 9, 10, false, var2, n);
        this.a(var1, var3, 7, 9, 10, 7, 9, 10, false, var2, n);
        this.a(var1, var3, 5, 9, 7, 6, 9, 7, false, var2, n);
        this.a(var1, ajz.ar, var4, 5, 9, 6, var3);
        this.a(var1, ajz.ar, var4, 6, 9, 6, var3);
        this.a(var1, ajz.ar, var5, 5, 9, 8, var3);
        this.a(var1, ajz.ar, var5, 6, 9, 8, var3);
        this.a(var1, ajz.ar, var4, 4, 0, 0, var3);
        this.a(var1, ajz.ar, var4, 5, 0, 0, var3);
        this.a(var1, ajz.ar, var4, 6, 0, 0, var3);
        this.a(var1, ajz.ar, var4, 7, 0, 0, var3);
        this.a(var1, ajz.ar, var4, 4, 1, 8, var3);
        this.a(var1, ajz.ar, var4, 4, 2, 9, var3);
        this.a(var1, ajz.ar, var4, 4, 3, 10, var3);
        this.a(var1, ajz.ar, var4, 7, 1, 8, var3);
        this.a(var1, ajz.ar, var4, 7, 2, 9, var3);
        this.a(var1, ajz.ar, var4, 7, 3, 10, var3);
        this.a(var1, var3, 4, 1, 9, 4, 1, 9, false, var2, n);
        this.a(var1, var3, 7, 1, 9, 7, 1, 9, false, var2, n);
        this.a(var1, var3, 4, 1, 10, 7, 2, 10, false, var2, n);
        this.a(var1, var3, 5, 4, 5, 6, 4, 5, false, var2, n);
        this.a(var1, ajz.ar, var6, 4, 4, 5, var3);
        this.a(var1, ajz.ar, var7, 7, 4, 5, var3);

        for (int var11 = 0; var11 < 4; var11++) {
            this.a(var1, ajz.ar, var5, 5, 0 - var11, 6 + var11, var3);
            this.a(var1, ajz.ar, var5, 6, 0 - var11, 6 + var11, var3);
            this.a(var1, var3, 5, 0 - var11, 7 + var11, 6, 0 - var11, 9 + var11);
        }

        this.a(var1, var3, 1, -3, 12, 10, -1, 13);
        this.a(var1, var3, 1, -3, 1, 3, -1, 13);
        this.a(var1, var3, 1, -3, 1, 9, -1, 5);

        for (byte var12 = 1; var12 <= 13; var12 += 2) {
            this.a(var1, var3, 1, -3, var12, 1, -2, var12, false, var2, n);
        }

        for (byte var13 = 2; var13 <= 12; var13 += 2) {
            this.a(var1, var3, 1, -1, var13, 3, -1, var13, false, var2, n);
        }

        this.a(var1, var3, 2, -2, 1, 5, -2, 1, false, var2, n);
        this.a(var1, var3, 7, -2, 1, 9, -2, 1, false, var2, n);
        this.a(var1, var3, 6, -3, 1, 6, -3, 1, false, var2, n);
        this.a(var1, var3, 6, -1, 1, 6, -1, 1, false, var2, n);
        this.a(var1, ajz.bC, this.a(ajz.bC, de.f.b()) | 4, 1, -3, 8, var3);
        this.a(var1, ajz.bC, this.a(ajz.bC, de.e.b()) | 4, 4, -3, 8, var3);
        this.a(var1, ajz.bD, 4, 2, -3, 8, var3);
        this.a(var1, ajz.bD, 4, 3, -3, 8, var3);
        this.a(var1, ajz.af, 0, 5, -3, 7, var3);
        this.a(var1, ajz.af, 0, 5, -3, 6, var3);
        this.a(var1, ajz.af, 0, 5, -3, 5, var3);
        this.a(var1, ajz.af, 0, 5, -3, 4, var3);
        this.a(var1, ajz.af, 0, 5, -3, 3, var3);
        this.a(var1, ajz.af, 0, 5, -3, 2, var3);
        this.a(var1, ajz.af, 0, 5, -3, 1, var3);
        this.a(var1, ajz.af, 0, 4, -3, 1, var3);
        this.a(var1, ajz.Y, 0, 3, -3, 1, var3);
        if (!this.j) {
            this.j = this.a(var1, var3, var2, 3, -2, 1, de.c.a(), m, 2);
        }

        this.a(var1, ajz.bd, 15, 3, -2, 2, var3);
        this.a(var1, ajz.bC, this.a(ajz.bC, de.c.b()) | 4, 7, -3, 1, var3);
        this.a(var1, ajz.bC, this.a(ajz.bC, de.d.b()) | 4, 7, -3, 5, var3);
        this.a(var1, ajz.bD, 4, 7, -3, 2, var3);
        this.a(var1, ajz.bD, 4, 7, -3, 3, var3);
        this.a(var1, ajz.bD, 4, 7, -3, 4, var3);
        this.a(var1, ajz.af, 0, 8, -3, 6, var3);
        this.a(var1, ajz.af, 0, 9, -3, 6, var3);
        this.a(var1, ajz.af, 0, 9, -3, 5, var3);
        this.a(var1, ajz.Y, 0, 9, -3, 4, var3);
        this.a(var1, ajz.af, 0, 9, -2, 4, var3);
        if (!this.k) {
            this.k = this.a(var1, var3, var2, 9, -2, 3, de.e.a(), m, 2);
        }

        this.a(var1, ajz.bd, 15, 8, -1, 3, var3);
        this.a(var1, ajz.bd, 15, 8, -2, 3, var3);
        if (!this.e) {
            this.e = this.a(var1, var3, var2, 8, -3, 3, qo.a(l, adp.bR.b(var2)), 2 + var2.nextInt(5));
        }

        this.a(var1, ajz.Y, 0, 9, -3, 2, var3);
        this.a(var1, ajz.Y, 0, 8, -3, 1, var3);
        this.a(var1, ajz.Y, 0, 4, -3, 5, var3);
        this.a(var1, ajz.Y, 0, 5, -2, 5, var3);
        this.a(var1, ajz.Y, 0, 5, -1, 5, var3);
        this.a(var1, ajz.Y, 0, 6, -3, 5, var3);
        this.a(var1, ajz.Y, 0, 7, -2, 5, var3);
        this.a(var1, ajz.Y, 0, 7, -1, 5, var3);
        this.a(var1, ajz.Y, 0, 8, -3, 5, var3);
        this.a(var1, var3, 9, -1, 1, 9, -1, 5, false, var2, n);
        this.a(var1, var3, 8, -3, 8, 10, -1, 10);
        this.a(var1, ajz.aV, 3, 8, -2, 11, var3);
        this.a(var1, ajz.aV, 3, 9, -2, 11, var3);
        this.a(var1, ajz.aV, 3, 10, -2, 11, var3);
        this.a(var1, ajz.at, amm.d(de.a(this.a(ajz.at, de.c.a()))), 8, -2, 12, var3);
        this.a(var1, ajz.at, amm.d(de.a(this.a(ajz.at, de.c.a()))), 9, -2, 12, var3);
        this.a(var1, ajz.at, amm.d(de.a(this.a(ajz.at, de.c.a()))), 10, -2, 12, var3);
        this.a(var1, var3, 8, -3, 8, 8, -3, 10, false, var2, n);
        this.a(var1, var3, 10, -3, 8, 10, -3, 10, false, var2, n);
        this.a(var1, ajz.Y, 0, 10, -2, 9, var3);
        this.a(var1, ajz.af, 0, 8, -2, 9, var3);
        this.a(var1, ajz.af, 0, 8, -2, 10, var3);
        this.a(var1, ajz.af, 0, 10, -1, 9, var3);
        this.a(var1, ajz.F, de.b.a(), 9, -2, 8, var3);
        this.a(var1, ajz.F, this.a(ajz.F, de.e.a()), 10, -2, 8, var3);
        this.a(var1, ajz.F, this.a(ajz.F, de.e.a()), 10, -1, 8, var3);
        this.a(var1, ajz.aR, this.a(ajz.aR, de.c.b()), 10, -2, 10, var3);
        if (!this.i) {
            this.i = this.a(var1, var3, var2, 9, -3, 10, qo.a(l, adp.bR.b(var2)), 2 + var2.nextInt(5));
        }

        return true;
    }
}

