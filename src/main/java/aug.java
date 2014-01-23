import java.util.LinkedList;
import java.util.List;
import java.util.Random;

public class aug extends awr {
    private List a = new LinkedList();

    public aug() {
    }

    public aug(int var1, Random var2, int var3, int var4) {
        super(var1);
        this.f = new atz(var3, 50, var4, var3 + 7 + var2.nextInt(6), 54 + var2.nextInt(6), var4 + 7 + var2.nextInt(6));
    }

    @Override
    public void a(awr var1, List var2, Random var3) {
        int var4 = this.d();
        int var6 = this.f.d() - 3 - 1;
        if (var6 <= 0) {
            var6 = 1;
        }

        int var5 = 0;

        while (var5 < this.f.c()) {
            var5 += var3.nextInt(this.f.c());
            if (var5 + 3 > this.f.c()) {
                break;
            }

            awr var7 = auc.a(var1, var2, var3, this.f.a + var5, this.f.b + var3.nextInt(var6) + 1, this.f.c - 1, de.c, var4);
            if (var7 != null) {
                atz var8 = var7.c();
                this.a.add(new atz(var8.a, var8.b, this.f.c, var8.d, var8.e, this.f.c + 1));
            }

            var5 += 4;
        }

        var5 = 0;

        while (var5 < this.f.c()) {
            var5 += var3.nextInt(this.f.c());
            if (var5 + 3 > this.f.c()) {
                break;
            }

            awr var16 = auc.a(var1, var2, var3, this.f.a + var5, this.f.b + var3.nextInt(var6) + 1, this.f.f + 1, de.d, var4);
            if (var16 != null) {
                atz var19 = var16.c();
                this.a.add(new atz(var19.a, var19.b, this.f.f - 1, var19.d, var19.e, this.f.f));
            }

            var5 += 4;
        }

        var5 = 0;

        while (var5 < this.f.e()) {
            var5 += var3.nextInt(this.f.e());
            if (var5 + 3 > this.f.e()) {
                break;
            }

            awr var17 = auc.a(var1, var2, var3, this.f.a - 1, this.f.b + var3.nextInt(var6) + 1, this.f.c + var5, de.e, var4);
            if (var17 != null) {
                atz var20 = var17.c();
                this.a.add(new atz(this.f.a, var20.b, var20.c, this.f.a + 1, var20.e, var20.f));
            }

            var5 += 4;
        }

        var5 = 0;

        while (var5 < this.f.e()) {
            var5 += var3.nextInt(this.f.e());
            if (var5 + 3 > this.f.e()) {
                break;
            }

            awr var18 = auc.a(var1, var2, var3, this.f.d + 1, this.f.b + var3.nextInt(var6) + 1, this.f.c + var5, de.f, var4);
            if (var18 != null) {
                atz var21 = var18.c();
                this.a.add(new atz(this.f.d - 1, var21.b, var21.c, this.f.d, var21.e, var21.f));
            }

            var5 += 4;
        }
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (this.a(var1, var3)) {
            return false;
        }

        this.a(var1, var3, this.f.a, this.f.b, this.f.c, this.f.d, this.f.b, this.f.f, ajz.d, ajz.a, true);
        this.a(var1, var3, this.f.a, this.f.b + 1, this.f.c, this.f.d, Math.min(this.f.b + 3, this.f.e), this.f.f, ajz.a, ajz.a, false);

        for (atz var5 : this.a) {
            this.a(var1, var3, var5.a, var5.e - 2, var5.c, var5.d, var5.e, var5.f, ajz.a, ajz.a, false);
        }

        this.a(var1, var3, this.f.a, this.f.b + 4, this.f.c, this.f.d, this.f.e, this.f.f, ajz.a, false);
        return true;
    }

    @Override
    protected void a(ea var1) {
        ei var2 = new ei();

        for (atz var4 : this.a) {
            var2.a(var4.g());
        }

        var1.a("Entrances", var2);
    }

    @Override
    protected void b(ea var1) {
        ei var2 = var1.c("Entrances", 11);

        for (int var3 = 0; var3 < var2.c(); var3++) {
            this.a.add(new atz(var2.c(var3)));
        }
    }
}

