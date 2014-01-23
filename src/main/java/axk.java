import java.util.List;
import java.util.Random;

public class axk extends axn {
    private int a;

    public axk() {
    }

    public axk(axj var1, int var2, Random var3, atz var4, de var5) {
        super(var1, var2);
        this.g = var5;
        this.f = var4;
        this.a = Math.max(var4.c(), var4.e());
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
        var1.a("Length", this.a);
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
        this.a = var1.f("Length");
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public void a(awr var1, List var2, Random var3) {
        boolean var4 = false;

        for (int var5 = var3.nextInt(5); var5 < this.a - 8; var5 += 2 + var3.nextInt(5)) {
            awr var6 = this.a((axj)var1, var2, var3, 0, var5);
            if (var6 != null) {
                var5 += Math.max(var6.f.c(), var6.f.e());
                var4 = true;
            }
        }

        for (int var7 = var3.nextInt(5); var7 < this.a - 8; var7 += 2 + var3.nextInt(5)) {
            awr var8 = this.b((axj)var1, var2, var3, 0, var7);
            if (var8 != null) {
                var7 += Math.max(var8.f.c(), var8.f.e());
                var4 = true;
            }
        }

        if (var4 && var3.nextInt(3) > 0 && this.g != null) {
            switch (this.g) {
                case c:
                    awx.b((axj)var1, var2, var3, this.f.a - 1, this.f.b, this.f.c, de.e, this.d());
                    break;
                case d:
                    awx.b((axj)var1, var2, var3, this.f.a - 1, this.f.b, this.f.f - 2, de.e, this.d());
                    break;
                case e:
                    awx.b((axj)var1, var2, var3, this.f.a, this.f.b, this.f.c - 1, de.c, this.d());
                    break;
                case f:
                    awx.b((axj)var1, var2, var3, this.f.d - 2, this.f.b, this.f.c - 1, de.c, this.d());
            }
        }

        if (var4 && var3.nextInt(3) > 0 && this.g != null) {
            switch (this.g) {
                case c:
                    awx.b((axj)var1, var2, var3, this.f.d + 1, this.f.b, this.f.c, de.f, this.d());
                    break;
                case d:
                    awx.b((axj)var1, var2, var3, this.f.d + 1, this.f.b, this.f.f - 2, de.f, this.d());
                    break;
                case e:
                    awx.b((axj)var1, var2, var3, this.f.a, this.f.b, this.f.f + 1, de.d, this.d());
                    break;
                case f:
                    awx.b((axj)var1, var2, var3, this.f.d - 2, this.f.b, this.f.f + 1, de.d, this.d());
            }
        }
    }

    public static atz a(axj var0, List var1, Random var2, int var3, int var4, int var5, de var6) {
        for (int var7 = 7 * py.a(var2, 3, 5); var7 >= 7; var7 -= 7) {
            atz var8 = atz.a(var3, var4, var5, 0, 0, 0, 3, 3, var7, var6);
            if (awr.a(var1, var8) == null) {
                return var8;
            }
        }

        return null;
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        aju var4 = this.b(ajz.n, 0);
        aju var5 = this.b(ajz.e, 0);

        for (int var6 = this.f.a; var6 <= this.f.d; var6++) {
            for (int var7 = this.f.c; var7 <= this.f.f; var7++) {
                cw var8 = new cw(var6, 64, var7);
                if (var3.b(var8)) {
                    var8 = var1.q(var8).b();
                    var1.d(var8, var4, 0, 2);
                    var1.d(var8.b(), var5, 0, 2);
                }
            }
        }

        return true;
    }
}

