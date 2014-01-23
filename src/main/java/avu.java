import java.util.List;
import java.util.Random;

public class avu extends awj {
    private static final qo[] a = new qo[]{
        new qo(adp.bi, 0, 1, 1, 10),
        new qo(adp.i, 0, 1, 3, 3),
        new qo(adp.j, 0, 1, 5, 10),
        new qo(adp.k, 0, 1, 3, 5),
        new qo(adp.ax, 0, 4, 9, 5),
        new qo(adp.P, 0, 1, 3, 15),
        new qo(adp.e, 0, 1, 3, 15),
        new qo(adp.b, 0, 1, 1, 5),
        new qo(adp.l, 0, 1, 1, 5),
        new qo(adp.Z, 0, 1, 1, 5),
        new qo(adp.Y, 0, 1, 1, 5),
        new qo(adp.aa, 0, 1, 1, 5),
        new qo(adp.ab, 0, 1, 1, 5),
        new qo(adp.ao, 0, 1, 1, 1),
        new qo(adp.av, 0, 1, 1, 1),
        new qo(adp.bX, 0, 1, 1, 1),
        new qo(adp.bY, 0, 1, 1, 1),
        new qo(adp.bZ, 0, 1, 1, 1)
    };
    private boolean b;

    public avu() {
    }

    public avu(int var1, Random var2, atz var3, de var4) {
        super(var1);
        this.g = var4;
        this.d = this.a(var2);
        this.f = var3;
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
    public void a(awr var1, List var2, Random var3) {
        this.a((awg)var1, var2, var3, 1, 1);
    }

    public static avu a(List var0, Random var1, int var2, int var3, int var4, de var5, int var6) {
        atz var7 = atz.a(var2, var3, var4, -1, -1, 0, 5, 5, 7, var5);
        return a(var7) && awr.a(var0, var7) == null ? new avu(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (this.a(var1, var3)) {
            return false;
        }

        this.a(var1, var3, 0, 0, 0, 4, 4, 6, true, var2, avq.c());
        this.a(var1, var2, var3, this.d, 1, 1, 0);
        this.a(var1, var2, var3, awk.a, 1, 1, 6);
        this.a(var1, var3, 3, 1, 2, 3, 1, 4, ajz.aV, ajz.aV, false);
        this.a(var1, ajz.U, 5, 3, 1, 1, var3);
        this.a(var1, ajz.U, 5, 3, 1, 5, var3);
        this.a(var1, ajz.U, 5, 3, 2, 2, var3);
        this.a(var1, ajz.U, 5, 3, 2, 4, var3);

        for (int var4 = 2; var4 <= 4; var4++) {
            this.a(var1, ajz.U, 5, 2, 1, var4, var3);
        }

        if (!this.b && var3.b(new cw(this.a(3, 3), this.a(2), this.b(3, 3)))) {
            this.b = true;
            this.a(var1, var3, var2, 3, 2, 3, qo.a(a, adp.bR.b(var2)), 2 + var2.nextInt(2));
        }

        return true;
    }
}

