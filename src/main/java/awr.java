import java.util.List;
import java.util.Random;

public abstract class awr {
    protected atz f;
    protected de g;
    protected int h;

    public awr() {
    }

    protected awr(int var1) {
        this.h = var1;
    }

    public ea b() {
        ea var1 = new ea();
        var1.a("id", awp.a(this));
        var1.a("BB", this.f.g());
        var1.a("O", this.g == null ? -1 : this.g.b());
        var1.a("GD", this.h);
        this.a(var1);
        return var1;
    }

    protected abstract void a(ea var1);

    public void a(ahn var1, ea var2) {
        if (var2.c("BB")) {
            this.f = new atz(var2.l("BB"));
        }

        int var3 = var2.f("O");
        this.g = var3 == -1 ? null : de.b(var3);
        this.h = var2.f("GD");
        this.b(var2);
    }

    protected abstract void b(ea var1);

    public void a(awr var1, List var2, Random var3) {
    }

    public abstract boolean a(ahn var1, Random random, atz var3);

    public atz c() {
        return this.f;
    }

    public int d() {
        return this.h;
    }

    public static awr a(List var0, atz var1) {
        for (awr var3 : var0) {
            if (var3.c() != null && var3.c().a(var1)) {
                return var3;
            }
        }

        return null;
    }

    public cw a() {
        return new cw(this.f.f());
    }

    protected boolean a(ahn var1, atz var2) {
        int var3 = Math.max(this.f.a - 1, var2.a);
        int var4 = Math.max(this.f.b - 1, var2.b);
        int var5 = Math.max(this.f.c - 1, var2.c);
        int var6 = Math.min(this.f.d + 1, var2.d);
        int var7 = Math.min(this.f.e + 1, var2.e);
        int var8 = Math.min(this.f.f + 1, var2.f);

        for (int var9 = var3; var9 <= var6; var9++) {
            for (int var10 = var5; var10 <= var8; var10++) {
                if (var1.c(new cw(var9, var4, var10)).o().d()) {
                    return true;
                }

                if (var1.c(new cw(var9, var7, var10)).o().d()) {
                    return true;
                }
            }
        }

        for (int var11 = var3; var11 <= var6; var11++) {
            for (int var13 = var4; var13 <= var7; var13++) {
                if (var1.c(new cw(var11, var13, var5)).o().d()) {
                    return true;
                }

                if (var1.c(new cw(var11, var13, var8)).o().d()) {
                    return true;
                }
            }
        }

        for (int var12 = var5; var12 <= var8; var12++) {
            for (int var14 = var4; var14 <= var7; var14++) {
                if (var1.c(new cw(var3, var14, var12)).o().d()) {
                    return true;
                }

                if (var1.c(new cw(var6, var14, var12)).o().d()) {
                    return true;
                }
            }
        }

        return false;
    }

    protected int a(int var1, int var2) {
        if (this.g == null) {
            return var1;
        }

        switch (this.g) {
            case c:
            case d:
                return this.f.a + var1;
            case e:
                return this.f.d - var2;
            case f:
                return this.f.a + var2;
            default:
                return var1;
        }
    }

    protected int a(int var1) {
        return this.g == null ? var1 : var1 + this.f.b;
    }

    protected int b(int var1, int var2) {
        if (this.g == null) {
            return var2;
        }

        switch (this.g) {
            case c:
                return this.f.f - var2;
            case d:
                return this.f.c + var2;
            case e:
            case f:
                return this.f.c + var1;
            default:
                return var2;
        }
    }

    protected int a(aju var1, int var2) {
        if (var1 == ajz.aq) {
            if (this.g == de.e || this.g == de.f) {
                if (var2 == 1) {
                    return 0;
                }

                return 1;
            }
        } else if (var1 != ajz.ao && var1 != ajz.av) {
            if (var1 != ajz.ar && var1 != ajz.ad && var1 != ajz.bl && var1 != ajz.bg && var1 != ajz.bz) {
                if (var1 == ajz.ap) {
                    if (this.g == de.d) {
                        if (var2 == de.c.a()) {
                            return de.d.a();
                        }

                        if (var2 == de.d.a()) {
                            return de.c.a();
                        }
                    } else if (this.g == de.e) {
                        if (var2 == de.c.a()) {
                            return de.e.a();
                        }

                        if (var2 == de.d.a()) {
                            return de.f.a();
                        }

                        if (var2 == de.e.a()) {
                            return de.c.a();
                        }

                        if (var2 == de.f.a()) {
                            return de.d.a();
                        }
                    } else if (this.g == de.f) {
                        if (var2 == de.c.a()) {
                            return de.f.a();
                        }

                        if (var2 == de.d.a()) {
                            return de.e.a();
                        }

                        if (var2 == de.e.a()) {
                            return de.c.a();
                        }

                        if (var2 == de.f.a()) {
                            return de.d.a();
                        }
                    }
                } else if (var1 == ajz.aB) {
                    if (this.g == de.d) {
                        if (var2 == 3) {
                            return 4;
                        }

                        if (var2 == 4) {
                            return 3;
                        }
                    } else if (this.g == de.e) {
                        if (var2 == 3) {
                            return 1;
                        }

                        if (var2 == 4) {
                            return 2;
                        }

                        if (var2 == 2) {
                            return 3;
                        }

                        if (var2 == 1) {
                            return 4;
                        }
                    } else if (this.g == de.f) {
                        if (var2 == 3) {
                            return 2;
                        }

                        if (var2 == 4) {
                            return 1;
                        }

                        if (var2 == 2) {
                            return 3;
                        }

                        if (var2 == 1) {
                            return 4;
                        }
                    }
                } else if (var1 == ajz.bC || var1 instanceof alb) {
                    de var3 = de.b(var2);
                    if (this.g == de.d) {
                        if (var3 == de.d || var3 == de.c) {
                            return var3.c().b();
                        }
                    } else if (this.g == de.e) {
                        if (var3 == de.c) {
                            return de.e.b();
                        }

                        if (var3 == de.d) {
                            return de.f.b();
                        }

                        if (var3 == de.e) {
                            return de.c.b();
                        }

                        if (var3 == de.f) {
                            return de.d.b();
                        }
                    } else if (this.g == de.f) {
                        if (var3 == de.c) {
                            return de.f.b();
                        }

                        if (var3 == de.d) {
                            return de.e.b();
                        }

                        if (var3 == de.e) {
                            return de.c.b();
                        }

                        if (var3 == de.f) {
                            return de.d.b();
                        }
                    }
                } else if (var1 == ajz.J || var1 == ajz.F || var1 == ajz.at || var1 == ajz.z) {
                    if (this.g == de.d) {
                        if (var2 == de.c.a() || var2 == de.d.a()) {
                            return de.a(var2).c().a();
                        }
                    } else if (this.g == de.e) {
                        if (var2 == de.c.a()) {
                            return de.e.a();
                        }

                        if (var2 == de.d.a()) {
                            return de.f.a();
                        }

                        if (var2 == de.e.a()) {
                            return de.c.a();
                        }

                        if (var2 == de.f.a()) {
                            return de.d.a();
                        }
                    } else if (this.g == de.f) {
                        if (var2 == de.c.a()) {
                            return de.f.a();
                        }

                        if (var2 == de.d.a()) {
                            return de.e.a();
                        }

                        if (var2 == de.e.a()) {
                            return de.c.a();
                        }

                        if (var2 == de.f.a()) {
                            return de.d.a();
                        }
                    }
                }
            } else if (this.g == de.d) {
                if (var2 == 2) {
                    return 3;
                }

                if (var2 == 3) {
                    return 2;
                }
            } else if (this.g == de.e) {
                if (var2 == 0) {
                    return 2;
                }

                if (var2 == 1) {
                    return 3;
                }

                if (var2 == 2) {
                    return 0;
                }

                if (var2 == 3) {
                    return 1;
                }
            } else if (this.g == de.f) {
                if (var2 == 0) {
                    return 2;
                }

                if (var2 == 1) {
                    return 3;
                }

                if (var2 == 2) {
                    return 1;
                }

                if (var2 == 3) {
                    return 0;
                }
            }
        } else if (this.g == de.d) {
            if (var2 == 0) {
                return 2;
            }

            if (var2 == 2) {
                return 0;
            }
        } else {
            if (this.g == de.e) {
                return var2 + 1 & 3;
            }

            if (this.g == de.f) {
                return var2 + 3 & 3;
            }
        }

        return var2;
    }

    protected void a(ahn var1, aju var2, int var3, int var4, int var5, int var6, atz var7) {
        cw var8 = new cw(this.a(var4, var6), this.a(var5), this.b(var4, var6));
        if (var7.b(var8)) {
            var1.d(var8, var2, var3, 2);
        }
    }

    protected aju a(ahn var1, int var2, int var3, int var4, atz var5) {
        int var6 = this.a(var2, var4);
        int var7 = this.a(var3);
        int var8 = this.b(var2, var4);
        return !var5.b(new cw(var6, var7, var8)) ? ajz.a : var1.c(new cw(var6, var7, var8));
    }

    protected void a(ahn var1, atz var2, int var3, int var4, int var5, int var6, int var7, int var8) {
        for (int var9 = var4; var9 <= var7; var9++) {
            for (int var10 = var3; var10 <= var6; var10++) {
                for (int var11 = var5; var11 <= var8; var11++) {
                    this.a(var1, ajz.a, 0, var10, var9, var11, var2);
                }
            }
        }
    }

    protected void a(ahn var1, atz var2, int var3, int var4, int var5, int var6, int var7, int var8, aju var9, aju var10, boolean var11) {
        for (int var12 = var4; var12 <= var7; var12++) {
            for (int var13 = var3; var13 <= var6; var13++) {
                for (int var14 = var5; var14 <= var8; var14++) {
                    if (!var11 || this.a(var1, var13, var12, var14, var2).o() != ayc.a) {
                        if (var12 != var4 && var12 != var7 && var13 != var3 && var13 != var6 && var14 != var5 && var14 != var8) {
                            this.a(var1, var10, 0, var13, var12, var14, var2);
                        } else {
                            this.a(var1, var9, 0, var13, var12, var14, var2);
                        }
                    }
                }
            }
        }
    }

    protected void a(ahn var1, atz var2, int var3, int var4, int var5, int var6, int var7, int var8, aju var9, int var10, aju var11, int var12, boolean var13) {
        for (int var14 = var4; var14 <= var7; var14++) {
            for (int var15 = var3; var15 <= var6; var15++) {
                for (int var16 = var5; var16 <= var8; var16++) {
                    if (!var13 || this.a(var1, var15, var14, var16, var2).o() != ayc.a) {
                        if (var14 != var4 && var14 != var7 && var15 != var3 && var15 != var6 && var16 != var5 && var16 != var8) {
                            this.a(var1, var11, var12, var15, var14, var16, var2);
                        } else {
                            this.a(var1, var9, var10, var15, var14, var16, var2);
                        }
                    }
                }
            }
        }
    }

    protected void a(ahn var1, atz var2, int var3, int var4, int var5, int var6, int var7, int var8, boolean var9, Random var10, awt var11) {
        for (int var12 = var4; var12 <= var7; var12++) {
            for (int var13 = var3; var13 <= var6; var13++) {
                for (int var14 = var5; var14 <= var8; var14++) {
                    if (!var9 || this.a(var1, var13, var12, var14, var2).o() != ayc.a) {
                        var11.a(var10, var13, var12, var14, var12 == var4 || var12 == var7 || var13 == var3 || var13 == var6 || var14 == var5 || var14 == var8);
                        this.a(var1, var11.a(), var11.b(), var13, var12, var14, var2);
                    }
                }
            }
        }
    }

    protected void a(
        ahn var1, atz var2, Random var3, float var4, int var5, int var6, int var7, int var8, int var9, int var10, aju var11, aju var12, boolean var13
    ) {
        for (int var14 = var6; var14 <= var9; var14++) {
            for (int var15 = var5; var15 <= var8; var15++) {
                for (int var16 = var7; var16 <= var10; var16++) {
                    if (!(var3.nextFloat() > var4) && (!var13 || this.a(var1, var15, var14, var16, var2).o() != ayc.a)) {
                        if (var14 != var6 && var14 != var9 && var15 != var5 && var15 != var8 && var16 != var7 && var16 != var10) {
                            this.a(var1, var12, 0, var15, var14, var16, var2);
                        } else {
                            this.a(var1, var11, 0, var15, var14, var16, var2);
                        }
                    }
                }
            }
        }
    }

    protected void a(ahn var1, atz var2, Random var3, float var4, int var5, int var6, int var7, aju var8, int var9) {
        if (var3.nextFloat() < var4) {
            this.a(var1, var8, var9, var5, var6, var7, var2);
        }
    }

    protected void a(ahn var1, atz var2, int var3, int var4, int var5, int var6, int var7, int var8, aju var9, boolean var10) {
        float var11 = var6 - var3 + 1;
        float var12 = var7 - var4 + 1;
        float var13 = var8 - var5 + 1;
        float var14 = var3 + var11 / 2.0F;
        float var15 = var5 + var13 / 2.0F;

        for (int var16 = var4; var16 <= var7; var16++) {
            float var17 = (var16 - var4) / var12;

            for (int var18 = var3; var18 <= var6; var18++) {
                float var19 = (var18 - var14) / (var11 * 0.5F);

                for (int var20 = var5; var20 <= var8; var20++) {
                    float var21 = (var20 - var15) / (var13 * 0.5F);
                    if (!var10 || this.a(var1, var18, var16, var20, var2).o() != ayc.a) {
                        float var22 = var19 * var19 + var17 * var17 + var21 * var21;
                        if (var22 <= 1.05F) {
                            this.a(var1, var9, 0, var18, var16, var20, var2);
                        }
                    }
                }
            }
        }
    }

    protected void b(ahn var1, int var2, int var3, int var4, atz var5) {
        cw var6 = new cw(this.a(var2, var4), this.a(var3), this.b(var2, var4));
        if (var5.b(var6)) {
            while (!var1.d(var6) && var6.o() < 255) {
                var1.d(var6, ajz.a, 0, 2);
                var6 = var6.a();
            }
        }
    }

    protected void b(ahn var1, aju var2, int var3, int var4, int var5, int var6, atz var7) {
        int var8 = this.a(var4, var6);
        int var9 = this.a(var5);
        int var10 = this.b(var4, var6);
        if (var7.b(new cw(var8, var9, var10))) {
            while ((var1.d(new cw(var8, var9, var10)) || var1.c(new cw(var8, var9, var10)).o().d()) && var9 > 1) {
                var1.d(new cw(var8, var9, var10), var2, var3, 2);
                var9--;
            }
        }
    }

    protected boolean a(ahn var1, atz var2, Random var3, int var4, int var5, int var6, qo[] var7, int var8) {
        cw var9 = new cw(this.a(var4, var6), this.a(var5), this.b(var4, var6));
        if (var2.b(var9) && var1.c(var9) != ajz.ae) {
            var1.d(var9, ajz.ae, 0, 2);
            apu var10 = (apu)var1.r(var9);
            if (var10 != null) {
                qo.a(var3, var7, var10, var8);
            }

            return true;
        } else {
            return false;
        }
    }

    protected boolean a(ahn var1, atz var2, Random var3, int var4, int var5, int var6, int var7, qo[] var8, int var9) {
        cw var10 = new cw(this.a(var4, var6), this.a(var5), this.b(var4, var6));
        if (var2.b(var10) && var1.c(var10) != ajz.z) {
            var1.d(var10, ajz.z, this.a(ajz.z, var7), 2);
            aqa var11 = (aqa)var1.r(var10);
            if (var11 != null) {
                qo.a(var3, var8, var11, var9);
            }

            return true;
        } else {
            return false;
        }
    }

    protected void a(ahn var1, atz var2, Random var3, int var4, int var5, int var6, de var7) {
        cw var8 = new cw(this.a(var4, var6), this.a(var5), this.b(var4, var6));
        if (var2.b(var8)) {
            acs.a(var1, var8, var7.e(), ajz.ao);
        }
    }
}

