import java.util.List;
import java.util.Random;

public class avv extends awj {
    private int a;

    public avv() {
    }

    public avv(int var1, Random var2, atz var3, de var4) {
        super(var1);
        this.g = var4;
        this.f = var3;
        this.a = var4 != de.c && var4 != de.d ? var3.c() : var3.e();
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
        var1.a("Steps", this.a);
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
        this.a = var1.f("Steps");
    }

    public static atz a(List var0, Random var1, int var2, int var3, int var4, de var5) {
        byte var6 = 3;
        atz var7 = atz.a(var2, var3, var4, -1, -1, 0, 5, 5, 4, var5);
        awr var8 = awr.a(var0, var7);
        if (var8 == null) {
            return null;
        }

        if (var8.c().b == var7.b) {
            for (int var9 = 3; var9 >= 1; var9--) {
                var7 = atz.a(var2, var3, var4, -1, -1, 0, 5, 5, var9 - 1, var5);
                if (!var8.c().a(var7)) {
                    return atz.a(var2, var3, var4, -1, -1, 0, 5, 5, var9, var5);
                }
            }
        }

        return null;
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (this.a(var1, var3)) {
            return false;
        }

        for (int var4 = 0; var4 < this.a; var4++) {
            this.a(var1, ajz.aV, 0, 0, 0, var4, var3);
            this.a(var1, ajz.aV, 0, 1, 0, var4, var3);
            this.a(var1, ajz.aV, 0, 2, 0, var4, var3);
            this.a(var1, ajz.aV, 0, 3, 0, var4, var3);
            this.a(var1, ajz.aV, 0, 4, 0, var4, var3);

            for (int var5 = 1; var5 <= 3; var5++) {
                this.a(var1, ajz.aV, 0, 0, var5, var4, var3);
                this.a(var1, ajz.a, 0, 1, var5, var4, var3);
                this.a(var1, ajz.a, 0, 2, var5, var4, var3);
                this.a(var1, ajz.a, 0, 3, var5, var4, var3);
                this.a(var1, ajz.aV, 0, 4, var5, var4, var3);
            }

            this.a(var1, ajz.aV, 0, 0, 4, var4, var3);
            this.a(var1, ajz.aV, 0, 1, 4, var4, var3);
            this.a(var1, ajz.aV, 0, 2, 4, var4, var3);
            this.a(var1, ajz.aV, 0, 3, 4, var4, var3);
            this.a(var1, ajz.aV, 0, 4, 4, var4, var3);
        }

        return true;
    }
}

