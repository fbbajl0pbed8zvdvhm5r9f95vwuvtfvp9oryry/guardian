import java.util.List;
import java.util.Random;

public class awd extends awj {
    private static final qo[] b = new qo[]{
        new qo(adp.j, 0, 1, 5, 10),
        new qo(adp.k, 0, 1, 3, 5),
        new qo(adp.ax, 0, 4, 9, 5),
        new qo(adp.h, 0, 3, 8, 10),
        new qo(adp.P, 0, 1, 3, 15),
        new qo(adp.e, 0, 1, 3, 15),
        new qo(adp.b, 0, 1, 1, 1)
    };
    protected int a;

    public awd() {
    }

    public awd(int var1, Random var2, atz var3, de var4) {
        super(var1);
        this.g = var4;
        this.d = this.a(var2);
        this.f = var3;
        this.a = var2.nextInt(5);
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
        var1.a("Type", this.a);
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
        this.a = var1.f("Type");
    }

    @Override
    public void a(awr var1, List var2, Random var3) {
        this.a((awg)var1, var2, var3, 4, 1);
        this.b((awg)var1, var2, var3, 1, 4);
        this.c((awg)var1, var2, var3, 1, 4);
    }

    public static awd a(List var0, Random var1, int var2, int var3, int var4, de var5, int var6) {
        atz var7 = atz.a(var2, var3, var4, -4, -1, 0, 11, 7, 11, var5);
        return a(var7) && awr.a(var0, var7) == null ? new awd(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (this.a(var1, var3)) {
            return false;
        }

        this.a(var1, var3, 0, 0, 0, 10, 6, 10, true, var2, avq.c());
        this.a(var1, var2, var3, this.d, 4, 1, 0);
        this.a(var1, var3, 4, 1, 10, 6, 3, 10, ajz.a, ajz.a, false);
        this.a(var1, var3, 0, 1, 4, 0, 3, 6, ajz.a, ajz.a, false);
        this.a(var1, var3, 10, 1, 4, 10, 3, 6, ajz.a, ajz.a, false);
        switch (this.a) {
            case 0:
                this.a(var1, ajz.aV, 0, 5, 1, 5, var3);
                this.a(var1, ajz.aV, 0, 5, 2, 5, var3);
                this.a(var1, ajz.aV, 0, 5, 3, 5, var3);
                this.a(var1, ajz.aa, 0, 4, 3, 5, var3);
                this.a(var1, ajz.aa, 0, 6, 3, 5, var3);
                this.a(var1, ajz.aa, 0, 5, 3, 4, var3);
                this.a(var1, ajz.aa, 0, 5, 3, 6, var3);
                this.a(var1, ajz.U, 0, 4, 1, 4, var3);
                this.a(var1, ajz.U, 0, 4, 1, 5, var3);
                this.a(var1, ajz.U, 0, 4, 1, 6, var3);
                this.a(var1, ajz.U, 0, 6, 1, 4, var3);
                this.a(var1, ajz.U, 0, 6, 1, 5, var3);
                this.a(var1, ajz.U, 0, 6, 1, 6, var3);
                this.a(var1, ajz.U, 0, 5, 1, 4, var3);
                this.a(var1, ajz.U, 0, 5, 1, 6, var3);
                break;
            case 1:
                for (int var8 = 0; var8 < 5; var8++) {
                    this.a(var1, ajz.aV, 0, 3, 1, 3 + var8, var3);
                    this.a(var1, ajz.aV, 0, 7, 1, 3 + var8, var3);
                    this.a(var1, ajz.aV, 0, 3 + var8, 1, 3, var3);
                    this.a(var1, ajz.aV, 0, 3 + var8, 1, 7, var3);
                }

                this.a(var1, ajz.aV, 0, 5, 1, 5, var3);
                this.a(var1, ajz.aV, 0, 5, 2, 5, var3);
                this.a(var1, ajz.aV, 0, 5, 3, 5, var3);
                this.a(var1, ajz.i, 0, 5, 4, 5, var3);
                break;
            case 2:
                for (int var4 = 1; var4 <= 9; var4++) {
                    this.a(var1, ajz.e, 0, 1, 3, var4, var3);
                    this.a(var1, ajz.e, 0, 9, 3, var4, var3);
                }

                for (int var5 = 1; var5 <= 9; var5++) {
                    this.a(var1, ajz.e, 0, var5, 3, 1, var3);
                    this.a(var1, ajz.e, 0, var5, 3, 9, var3);
                }

                this.a(var1, ajz.e, 0, 5, 1, 4, var3);
                this.a(var1, ajz.e, 0, 5, 1, 6, var3);
                this.a(var1, ajz.e, 0, 5, 3, 4, var3);
                this.a(var1, ajz.e, 0, 5, 3, 6, var3);
                this.a(var1, ajz.e, 0, 4, 1, 5, var3);
                this.a(var1, ajz.e, 0, 6, 1, 5, var3);
                this.a(var1, ajz.e, 0, 4, 3, 5, var3);
                this.a(var1, ajz.e, 0, 6, 3, 5, var3);

                for (int var6 = 1; var6 <= 3; var6++) {
                    this.a(var1, ajz.e, 0, 4, var6, 4, var3);
                    this.a(var1, ajz.e, 0, 6, var6, 4, var3);
                    this.a(var1, ajz.e, 0, 4, var6, 6, var3);
                    this.a(var1, ajz.e, 0, 6, var6, 6, var3);
                }

                this.a(var1, ajz.aa, 0, 5, 3, 5, var3);

                for (int var7 = 2; var7 <= 8; var7++) {
                    this.a(var1, ajz.f, 0, 2, 3, var7, var3);
                    this.a(var1, ajz.f, 0, 3, 3, var7, var3);
                    if (var7 <= 3 || var7 >= 7) {
                        this.a(var1, ajz.f, 0, 4, 3, var7, var3);
                        this.a(var1, ajz.f, 0, 5, 3, var7, var3);
                        this.a(var1, ajz.f, 0, 6, 3, var7, var3);
                    }

                    this.a(var1, ajz.f, 0, 7, 3, var7, var3);
                    this.a(var1, ajz.f, 0, 8, 3, var7, var3);
                }

                this.a(var1, ajz.ap, this.a(ajz.ap, de.e.a()), 9, 1, 3, var3);
                this.a(var1, ajz.ap, this.a(ajz.ap, de.e.a()), 9, 2, 3, var3);
                this.a(var1, ajz.ap, this.a(ajz.ap, de.e.a()), 9, 3, 3, var3);
                this.a(var1, var3, var2, 3, 4, 8, qo.a(b, adp.bR.b(var2)), 1 + var2.nextInt(4));
        }

        return true;
    }
}

