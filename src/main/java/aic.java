import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aic implements ahw {
    private int a;
    private int b;
    private aqz[][] c;
    private boolean d;
    private ahn e;

    public aic(ahn var1, cw var2, cw var3, int var4) {
        this.e = var1;
        this.a = var2.n() - var4 >> 4;
        this.b = var2.p() - var4 >> 4;
        int var5 = var3.n() + var4 >> 4;
        int var6 = var3.p() + var4 >> 4;
        this.c = new aqz[var5 - this.a + 1][var6 - this.b + 1];
        this.d = true;

        for (int var7 = this.a; var7 <= var5; var7++) {
            for (int var8 = this.b; var8 <= var6; var8++) {
                aqz var9 = var1.b(var7, var8);
                if (var9 != null) {
                    this.c[var7 - this.a][var8 - this.b] = var9;
                }
            }
        }

        for (int var10 = var2.n() >> 4; var10 <= var3.n() >> 4; var10++) {
            for (int var11 = var2.p() >> 4; var11 <= var3.p() >> 4; var11++) {
                aqz var12 = this.c[var10 - this.a][var11 - this.b];
                if (var12 != null && !var12.c(var2.o(), var3.o())) {
                    this.d = false;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean V() {
        return this.d;
    }

    @Override
    public aju c(cw var1) {
        aju var2 = ajz.a;
        if (var1.o() >= 0 && var1.o() < 256) {
            int var3 = (var1.n() >> 4) - this.a;
            int var4 = (var1.p() >> 4) - this.b;
            if (var3 >= 0 && var3 < this.c.length && var4 >= 0 && var4 < this.c[var3].length) {
                aqz var5 = this.c[var3][var4];
                if (var5 != null) {
                    var2 = var5.a(var1);
                }
            }
        }

        return var2;
    }

    @Override
    public app r(cw var1) {
        int var2 = (var1.n() >> 4) - this.a;
        int var3 = (var1.p() >> 4) - this.b;
        return this.c[var2][var3].e(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int b(cw var1, int var2) {
        int var3 = this.a(ahy.a, var1);
        int var4 = this.a(ahy.b, var1);
        if (var4 < var2) {
            var4 = var2;
        }

        return var3 << 20 | var4 << 4;
    }

    @Override
    public int g(cw var1) {
        if (var1.o() < 0) {
            return 0;
        }

        if (var1.o() >= 256) {
            return 0;
        }

        int var2 = (var1.n() >> 4) - this.a;
        int var3 = (var1.p() >> 4) - this.b;
        return this.c[var2][var3].c(var1);
    }

    @Override
    public int a(cw var1, de var2) {
        return this.c(var1).c(this, var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public aif a(cw var1) {
        return this.e.a(var1);
    }

    @Environment(EnvType.CLIENT)
    private int a(ahy var1, cw var2) {
        if (var1 == ahy.a && this.e.s.p()) {
            return 0;
        }

        if (var2.o() < 0) {
            return var1.c;
        }

        if (var2.o() >= 256) {
            return var1.c;
        }

        if (var2.n() >= -30000000 && var2.p() >= -30000000 && var2.n() < 30000000 && var2.p() <= 30000000) {
            if (this.c(var2).n()) {
                int var9 = 0;

                for (de var7 : de.values()) {
                    int var8 = this.b(var1, var2.a(var7)) - 1;
                    if (var8 > var9) {
                        var9 = var8;
                    }

                    if (var9 >= 14) {
                        return var9;
                    }
                }

                return var9;
            } else {
                int var3 = (var2.n() >> 4) - this.a;
                int var4 = (var2.p() >> 4) - this.b;
                return this.c[var3][var4].a(var1, var2);
            }
        } else {
            return var1.c;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean d(cw var1) {
        return this.c(var1).o() == ayc.a;
    }

    @Environment(EnvType.CLIENT)
    public int b(ahy var1, cw var2) {
        if (var2.o() < 0) {
            return var1.c;
        } else if (var2.o() >= 256) {
            return var1.c;
        } else if (var2.n() >= -30000000 && var2.p() >= -30000000 && var2.n() < 30000000 && var2.p() <= 30000000) {
            int var3 = (var2.n() >> 4) - this.a;
            int var4 = (var2.p() >> 4) - this.b;
            return this.c[var3][var4].a(var1, var2);
        } else {
            return var1.c;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int T() {
        return 256;
    }
}

