import java.util.List;
import java.util.Random;

public class auw extends ava {
    private boolean b;

    public auw() {
    }

    public auw(int var1, Random var2, atz var3, de var4) {
        super(var1);
        this.g = var4;
        this.f = var3;
        this.b = var2.nextInt(3) == 0;
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
        this.b = var1.n("Chest");
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
        var1.a("Chest", this.b);
    }

    @Override
    public void a(awr var1, List var2, Random var3) {
        this.c((ave)var1, var2, var3, 0, 1, true);
    }

    public static auw a(List var0, Random var1, int var2, int var3, int var4, de var5, int var6) {
        atz var7 = atz.a(var2, var3, var4, -1, 0, 0, 5, 7, 5, var5);
        return a(var7) && awr.a(var0, var7) == null ? new auw(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        this.a(var1, var3, 0, 0, 0, 4, 1, 4, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 0, 2, 0, 4, 5, 4, ajz.a, ajz.a, false);
        this.a(var1, var3, 0, 2, 0, 0, 5, 4, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 0, 3, 1, 0, 4, 1, ajz.bk, ajz.bk, false);
        this.a(var1, var3, 0, 3, 3, 0, 4, 3, ajz.bk, ajz.bk, false);
        this.a(var1, var3, 4, 2, 0, 4, 5, 0, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 1, 2, 4, 4, 5, 4, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 1, 3, 4, 1, 4, 4, ajz.bk, ajz.bj, false);
        this.a(var1, var3, 3, 3, 4, 3, 4, 4, ajz.bk, ajz.bj, false);
        if (this.b && var3.b(new cw(this.a(1, 3), this.a(2), this.b(1, 3)))) {
            this.b = false;
            this.a(var1, var3, var2, 1, 2, 3, a, 2 + var2.nextInt(4));
        }

        this.a(var1, var3, 0, 6, 0, 4, 6, 4, ajz.bj, ajz.bj, false);

        for (int var4 = 0; var4 <= 4; var4++) {
            for (int var5 = 0; var5 <= 4; var5++) {
                this.b(var1, ajz.bj, 0, var4, -1, var5, var3);
            }
        }

        return true;
    }
}

