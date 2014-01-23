import java.util.List;
import java.util.Random;

public class auz extends ava {
    private boolean b;

    public auz() {
    }

    public auz(int var1, Random var2, atz var3, de var4) {
        super(var1);
        this.g = var4;
        this.f = var3;
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
        this.b = var1.n("Mob");
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
        var1.a("Mob", this.b);
    }

    public static auz a(List var0, Random var1, int var2, int var3, int var4, int var5, de var6) {
        atz var7 = atz.a(var2, var3, var4, -2, 0, 0, 7, 8, 9, var6);
        return a(var7) && awr.a(var0, var7) == null ? new auz(var5, var1, var7, var6) : null;
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        this.a(var1, var3, 0, 2, 0, 6, 7, 7, ajz.a, ajz.a, false);
        this.a(var1, var3, 1, 0, 0, 5, 1, 7, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 1, 2, 1, 5, 2, 7, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 1, 3, 2, 5, 3, 7, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 1, 4, 3, 5, 4, 7, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 1, 2, 0, 1, 4, 2, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 5, 2, 0, 5, 4, 2, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 1, 5, 2, 1, 5, 3, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 5, 5, 2, 5, 5, 3, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 0, 5, 3, 0, 5, 8, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 6, 5, 3, 6, 5, 8, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 1, 5, 8, 5, 5, 8, ajz.bj, ajz.bj, false);
        this.a(var1, ajz.bk, 0, 1, 6, 3, var3);
        this.a(var1, ajz.bk, 0, 5, 6, 3, var3);
        this.a(var1, var3, 0, 6, 3, 0, 6, 8, ajz.bk, ajz.bk, false);
        this.a(var1, var3, 6, 6, 3, 6, 6, 8, ajz.bk, ajz.bk, false);
        this.a(var1, var3, 1, 6, 8, 5, 7, 8, ajz.bk, ajz.bk, false);
        this.a(var1, var3, 2, 8, 8, 4, 8, 8, ajz.bk, ajz.bk, false);
        if (!this.b) {
            cw var4 = new cw(this.a(3, 5), this.a(5), this.b(3, 5));
            if (var3.b(var4)) {
                this.b = true;
                var1.d(var4, ajz.ac, 0, 2);
                aqj var5 = (aqj)var1.r(var4);
                if (var5 != null) {
                    var5.a().a("Blaze");
                }
            }
        }

        for (int var6 = 0; var6 <= 6; var6++) {
            for (int var7 = 0; var7 <= 6; var7++) {
                this.b(var1, ajz.bj, 0, var6, -1, var7, var3);
            }
        }

        return true;
    }
}

