import java.util.Random;

public class avj extends avm {
    private boolean[] e = new boolean[4];
    private static final qo[] i = new qo[]{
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

    public avj() {
    }

    public avj(Random var1, int var2, int var3) {
        super(var1, var2, 64, var3, 21, 15, 21);
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
        var1.a("hasPlacedChest0", this.e[0]);
        var1.a("hasPlacedChest1", this.e[1]);
        var1.a("hasPlacedChest2", this.e[2]);
        var1.a("hasPlacedChest3", this.e[3]);
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
        this.e[0] = var1.n("hasPlacedChest0");
        this.e[1] = var1.n("hasPlacedChest1");
        this.e[2] = var1.n("hasPlacedChest2");
        this.e[3] = var1.n("hasPlacedChest3");
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        this.a(var1, var3, 0, -4, 0, this.a - 1, 0, this.c - 1, ajz.A, ajz.A, false);

        for (int var4 = 1; var4 <= 9; var4++) {
            this.a(var1, var3, var4, var4, var4, this.a - 1 - var4, var4, this.c - 1 - var4, ajz.A, ajz.A, false);
            this.a(var1, var3, var4 + 1, var4, var4 + 1, this.a - 2 - var4, var4, this.c - 2 - var4, ajz.a, ajz.a, false);
        }

        for (int var14 = 0; var14 < this.a; var14++) {
            for (int var5 = 0; var5 < this.c; var5++) {
                byte var6 = -5;
                this.b(var1, ajz.A, 0, var14, var6, var5, var3);
            }
        }

        int var15 = this.a(ajz.bz, 3);
        int var16 = this.a(ajz.bz, 2);
        int var17 = this.a(ajz.bz, 0);
        int var7 = this.a(ajz.bz, 1);
        byte var8 = 1;
        byte var9 = 11;
        this.a(var1, var3, 0, 0, 0, 4, 9, 4, ajz.A, ajz.a, false);
        this.a(var1, var3, 1, 10, 1, 3, 10, 3, ajz.A, ajz.A, false);
        this.a(var1, ajz.bz, var15, 2, 10, 0, var3);
        this.a(var1, ajz.bz, var16, 2, 10, 4, var3);
        this.a(var1, ajz.bz, var17, 0, 10, 2, var3);
        this.a(var1, ajz.bz, var7, 4, 10, 2, var3);
        this.a(var1, var3, this.a - 5, 0, 0, this.a - 1, 9, 4, ajz.A, ajz.a, false);
        this.a(var1, var3, this.a - 4, 10, 1, this.a - 2, 10, 3, ajz.A, ajz.A, false);
        this.a(var1, ajz.bz, var15, this.a - 3, 10, 0, var3);
        this.a(var1, ajz.bz, var16, this.a - 3, 10, 4, var3);
        this.a(var1, ajz.bz, var17, this.a - 5, 10, 2, var3);
        this.a(var1, ajz.bz, var7, this.a - 1, 10, 2, var3);
        this.a(var1, var3, 8, 0, 0, 12, 4, 4, ajz.A, ajz.a, false);
        this.a(var1, var3, 9, 1, 0, 11, 3, 4, ajz.a, ajz.a, false);
        this.a(var1, ajz.A, 2, 9, 1, 1, var3);
        this.a(var1, ajz.A, 2, 9, 2, 1, var3);
        this.a(var1, ajz.A, 2, 9, 3, 1, var3);
        this.a(var1, ajz.A, 2, 10, 3, 1, var3);
        this.a(var1, ajz.A, 2, 11, 3, 1, var3);
        this.a(var1, ajz.A, 2, 11, 2, 1, var3);
        this.a(var1, ajz.A, 2, 11, 1, 1, var3);
        this.a(var1, var3, 4, 1, 1, 8, 3, 3, ajz.A, ajz.a, false);
        this.a(var1, var3, 4, 1, 2, 8, 2, 2, ajz.a, ajz.a, false);
        this.a(var1, var3, 12, 1, 1, 16, 3, 3, ajz.A, ajz.a, false);
        this.a(var1, var3, 12, 1, 2, 16, 2, 2, ajz.a, ajz.a, false);
        this.a(var1, var3, 5, 4, 5, this.a - 6, 4, this.c - 6, ajz.A, ajz.A, false);
        this.a(var1, var3, 9, 4, 9, 11, 4, 11, ajz.a, ajz.a, false);
        this.a(var1, var3, 8, 1, 8, 8, 3, 8, ajz.A, 2, ajz.A, 2, false);
        this.a(var1, var3, 12, 1, 8, 12, 3, 8, ajz.A, 2, ajz.A, 2, false);
        this.a(var1, var3, 8, 1, 12, 8, 3, 12, ajz.A, 2, ajz.A, 2, false);
        this.a(var1, var3, 12, 1, 12, 12, 3, 12, ajz.A, 2, ajz.A, 2, false);
        this.a(var1, var3, 1, 1, 5, 4, 4, 11, ajz.A, ajz.A, false);
        this.a(var1, var3, this.a - 5, 1, 5, this.a - 2, 4, 11, ajz.A, ajz.A, false);
        this.a(var1, var3, 6, 7, 9, 6, 7, 11, ajz.A, ajz.A, false);
        this.a(var1, var3, this.a - 7, 7, 9, this.a - 7, 7, 11, ajz.A, ajz.A, false);
        this.a(var1, var3, 5, 5, 9, 5, 7, 11, ajz.A, 2, ajz.A, 2, false);
        this.a(var1, var3, this.a - 6, 5, 9, this.a - 6, 7, 11, ajz.A, 2, ajz.A, 2, false);
        this.a(var1, ajz.a, 0, 5, 5, 10, var3);
        this.a(var1, ajz.a, 0, 5, 6, 10, var3);
        this.a(var1, ajz.a, 0, 6, 6, 10, var3);
        this.a(var1, ajz.a, 0, this.a - 6, 5, 10, var3);
        this.a(var1, ajz.a, 0, this.a - 6, 6, 10, var3);
        this.a(var1, ajz.a, 0, this.a - 7, 6, 10, var3);
        this.a(var1, var3, 2, 4, 4, 2, 6, 4, ajz.a, ajz.a, false);
        this.a(var1, var3, this.a - 3, 4, 4, this.a - 3, 6, 4, ajz.a, ajz.a, false);
        this.a(var1, ajz.bz, var15, 2, 4, 5, var3);
        this.a(var1, ajz.bz, var15, 2, 3, 4, var3);
        this.a(var1, ajz.bz, var15, this.a - 3, 4, 5, var3);
        this.a(var1, ajz.bz, var15, this.a - 3, 3, 4, var3);
        this.a(var1, var3, 1, 1, 3, 2, 2, 3, ajz.A, ajz.A, false);
        this.a(var1, var3, this.a - 3, 1, 3, this.a - 2, 2, 3, ajz.A, ajz.A, false);
        this.a(var1, ajz.bz, 0, 1, 1, 2, var3);
        this.a(var1, ajz.bz, 0, this.a - 2, 1, 2, var3);
        this.a(var1, ajz.U, 1, 1, 2, 2, var3);
        this.a(var1, ajz.U, 1, this.a - 2, 2, 2, var3);
        this.a(var1, ajz.bz, var7, 2, 1, 2, var3);
        this.a(var1, ajz.bz, var17, this.a - 3, 1, 2, var3);
        this.a(var1, var3, 4, 3, 5, 4, 3, 18, ajz.A, ajz.A, false);
        this.a(var1, var3, this.a - 5, 3, 5, this.a - 5, 3, 17, ajz.A, ajz.A, false);
        this.a(var1, var3, 3, 1, 5, 4, 2, 16, ajz.a, ajz.a, false);
        this.a(var1, var3, this.a - 6, 1, 5, this.a - 5, 2, 16, ajz.a, ajz.a, false);

        for (byte var10 = 5; var10 <= 17; var10 += 2) {
            this.a(var1, ajz.A, 2, 4, 1, var10, var3);
            this.a(var1, ajz.A, 1, 4, 2, var10, var3);
            this.a(var1, ajz.A, 2, this.a - 5, 1, var10, var3);
            this.a(var1, ajz.A, 1, this.a - 5, 2, var10, var3);
        }

        this.a(var1, ajz.ce, var8, 10, 0, 7, var3);
        this.a(var1, ajz.ce, var8, 10, 0, 8, var3);
        this.a(var1, ajz.ce, var8, 9, 0, 9, var3);
        this.a(var1, ajz.ce, var8, 11, 0, 9, var3);
        this.a(var1, ajz.ce, var8, 8, 0, 10, var3);
        this.a(var1, ajz.ce, var8, 12, 0, 10, var3);
        this.a(var1, ajz.ce, var8, 7, 0, 10, var3);
        this.a(var1, ajz.ce, var8, 13, 0, 10, var3);
        this.a(var1, ajz.ce, var8, 9, 0, 11, var3);
        this.a(var1, ajz.ce, var8, 11, 0, 11, var3);
        this.a(var1, ajz.ce, var8, 10, 0, 12, var3);
        this.a(var1, ajz.ce, var8, 10, 0, 13, var3);
        this.a(var1, ajz.ce, var9, 10, 0, 10, var3);

        for (int var18 = 0; var18 <= this.a - 1; var18 += this.a - 1) {
            this.a(var1, ajz.A, 2, var18, 2, 1, var3);
            this.a(var1, ajz.ce, var8, var18, 2, 2, var3);
            this.a(var1, ajz.A, 2, var18, 2, 3, var3);
            this.a(var1, ajz.A, 2, var18, 3, 1, var3);
            this.a(var1, ajz.ce, var8, var18, 3, 2, var3);
            this.a(var1, ajz.A, 2, var18, 3, 3, var3);
            this.a(var1, ajz.ce, var8, var18, 4, 1, var3);
            this.a(var1, ajz.A, 1, var18, 4, 2, var3);
            this.a(var1, ajz.ce, var8, var18, 4, 3, var3);
            this.a(var1, ajz.A, 2, var18, 5, 1, var3);
            this.a(var1, ajz.ce, var8, var18, 5, 2, var3);
            this.a(var1, ajz.A, 2, var18, 5, 3, var3);
            this.a(var1, ajz.ce, var8, var18, 6, 1, var3);
            this.a(var1, ajz.A, 1, var18, 6, 2, var3);
            this.a(var1, ajz.ce, var8, var18, 6, 3, var3);
            this.a(var1, ajz.ce, var8, var18, 7, 1, var3);
            this.a(var1, ajz.ce, var8, var18, 7, 2, var3);
            this.a(var1, ajz.ce, var8, var18, 7, 3, var3);
            this.a(var1, ajz.A, 2, var18, 8, 1, var3);
            this.a(var1, ajz.A, 2, var18, 8, 2, var3);
            this.a(var1, ajz.A, 2, var18, 8, 3, var3);
        }

        for (int var19 = 2; var19 <= this.a - 3; var19 += this.a - 3 - 2) {
            this.a(var1, ajz.A, 2, var19 - 1, 2, 0, var3);
            this.a(var1, ajz.ce, var8, var19, 2, 0, var3);
            this.a(var1, ajz.A, 2, var19 + 1, 2, 0, var3);
            this.a(var1, ajz.A, 2, var19 - 1, 3, 0, var3);
            this.a(var1, ajz.ce, var8, var19, 3, 0, var3);
            this.a(var1, ajz.A, 2, var19 + 1, 3, 0, var3);
            this.a(var1, ajz.ce, var8, var19 - 1, 4, 0, var3);
            this.a(var1, ajz.A, 1, var19, 4, 0, var3);
            this.a(var1, ajz.ce, var8, var19 + 1, 4, 0, var3);
            this.a(var1, ajz.A, 2, var19 - 1, 5, 0, var3);
            this.a(var1, ajz.ce, var8, var19, 5, 0, var3);
            this.a(var1, ajz.A, 2, var19 + 1, 5, 0, var3);
            this.a(var1, ajz.ce, var8, var19 - 1, 6, 0, var3);
            this.a(var1, ajz.A, 1, var19, 6, 0, var3);
            this.a(var1, ajz.ce, var8, var19 + 1, 6, 0, var3);
            this.a(var1, ajz.ce, var8, var19 - 1, 7, 0, var3);
            this.a(var1, ajz.ce, var8, var19, 7, 0, var3);
            this.a(var1, ajz.ce, var8, var19 + 1, 7, 0, var3);
            this.a(var1, ajz.A, 2, var19 - 1, 8, 0, var3);
            this.a(var1, ajz.A, 2, var19, 8, 0, var3);
            this.a(var1, ajz.A, 2, var19 + 1, 8, 0, var3);
        }

        this.a(var1, var3, 8, 4, 0, 12, 6, 0, ajz.A, 2, ajz.A, 2, false);
        this.a(var1, ajz.a, 0, 8, 6, 0, var3);
        this.a(var1, ajz.a, 0, 12, 6, 0, var3);
        this.a(var1, ajz.ce, var8, 9, 5, 0, var3);
        this.a(var1, ajz.A, 1, 10, 5, 0, var3);
        this.a(var1, ajz.ce, var8, 11, 5, 0, var3);
        this.a(var1, var3, 8, -14, 8, 12, -11, 12, ajz.A, 2, ajz.A, 2, false);
        this.a(var1, var3, 8, -10, 8, 12, -10, 12, ajz.A, 1, ajz.A, 1, false);
        this.a(var1, var3, 8, -9, 8, 12, -9, 12, ajz.A, 2, ajz.A, 2, false);
        this.a(var1, var3, 8, -8, 8, 12, -1, 12, ajz.A, ajz.A, false);
        this.a(var1, var3, 9, -11, 9, 11, -1, 11, ajz.a, ajz.a, false);
        this.a(var1, ajz.au, 0, 10, -11, 10, var3);
        this.a(var1, var3, 9, -13, 9, 11, -13, 11, ajz.W, ajz.a, false);
        this.a(var1, ajz.a, 0, 8, -11, 10, var3);
        this.a(var1, ajz.a, 0, 8, -10, 10, var3);
        this.a(var1, ajz.A, 1, 7, -10, 10, var3);
        this.a(var1, ajz.A, 2, 7, -11, 10, var3);
        this.a(var1, ajz.a, 0, 12, -11, 10, var3);
        this.a(var1, ajz.a, 0, 12, -10, 10, var3);
        this.a(var1, ajz.A, 1, 13, -10, 10, var3);
        this.a(var1, ajz.A, 2, 13, -11, 10, var3);
        this.a(var1, ajz.a, 0, 10, -11, 8, var3);
        this.a(var1, ajz.a, 0, 10, -10, 8, var3);
        this.a(var1, ajz.A, 1, 10, -10, 7, var3);
        this.a(var1, ajz.A, 2, 10, -11, 7, var3);
        this.a(var1, ajz.a, 0, 10, -11, 12, var3);
        this.a(var1, ajz.a, 0, 10, -10, 12, var3);
        this.a(var1, ajz.A, 1, 10, -10, 13, var3);
        this.a(var1, ajz.A, 2, 10, -11, 13, var3);

        for (int var20 = 0; var20 < 4; var20++) {
            de var11 = de.b(var20);
            if (!this.e[var20]) {
                int var12 = var11.f() * 2;
                int var13 = var11.h() * 2;
                this.e[var20] = this.a(var1, var3, var2, 10 + var12, -11, 10 + var13, qo.a(i, adp.bR.b(var2)), 2 + var2.nextInt(5));
            }
        }

        return true;
    }
}

