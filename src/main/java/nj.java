import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class nj {
    private static final Logger a = LogManager.getLogger();
    private final nm b;
    private final List c = Lists.newArrayList();
    private final pu d = new pu();
    private final List e = Lists.newArrayList();
    private final List f = Lists.newArrayList();
    private int g;
    private long h;
    private final int[][] i = new int[][]{{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

    public nj(nm var1) {
        this.b = var1;
        this.a(var1.r().ag().o());
    }

    public nm a() {
        return this.b;
    }

    public void b() {
        long var1 = this.b.J();
        if (var1 - this.h > 8000L) {
            this.h = var1;

            for (int var3 = 0; var3 < this.f.size(); var3++) {
                nk var4 = (nk)this.f.get(var3);
                var4.b();
                var4.a();
            }
        } else {
            for (int var5 = 0; var5 < this.e.size(); var5++) {
                nk var7 = (nk)this.e.get(var5);
                var7.b();
            }
        }

        this.e.clear();
        if (this.c.isEmpty()) {
            arr var6 = this.b.s;
            if (!var6.e()) {
                this.b.b.b();
            }
        }
    }

    public boolean a(int var1, int var2) {
        long var3 = var1 + 2147483647L | var2 + 2147483647L << 32;
        return this.d.a(var3) != null;
    }

    private nk a(int var1, int var2, boolean var3) {
        long var4 = var1 + 2147483647L | var2 + 2147483647L << 32;
        nk var6 = (nk)this.d.a(var4);
        if (var6 == null && var3) {
            var6 = new nk(this, var1, var2);
            this.d.a(var4, var6);
            this.f.add(var6);
        }

        return var6;
    }

    public void a(cw var1) {
        int var2 = var1.n() >> 4;
        int var3 = var1.p() >> 4;
        nk var4 = this.a(var2, var3, false);
        if (var4 != null) {
            var4.a(var1.n() & 15, var1.o(), var1.p() & 15);
        }
    }

    public void a(np var1) {
        int var2 = (int)var1.s >> 4;
        int var3 = (int)var1.u >> 4;
        var1.d = var1.s;
        var1.e = var1.u;

        for (int var4 = var2 - this.g; var4 <= var2 + this.g; var4++) {
            for (int var5 = var3 - this.g; var5 <= var3 + this.g; var5++) {
                this.a(var4, var5, true).a(var1);
            }
        }

        this.c.add(var1);
        this.b(var1);
    }

    public void b(np var1) {
        ArrayList var2 = Lists.newArrayList(var1.f);
        int var3 = 0;
        int var4 = this.g;
        int var5 = (int)var1.s >> 4;
        int var6 = (int)var1.u >> 4;
        int var7 = 0;
        int var8 = 0;
        ahg var9 = nk.a(this.a(var5, var6, true));
        var1.f.clear();
        if (var2.contains(var9)) {
            var1.f.add(var9);
        }

        for (int var10 = 1; var10 <= var4 * 2; var10++) {
            for (int var11 = 0; var11 < 2; var11++) {
                int[] var12 = this.i[var3++ % 4];

                for (int var13 = 0; var13 < var10; var13++) {
                    var7 += var12[0];
                    var8 += var12[1];
                    var9 = nk.a(this.a(var5 + var7, var6 + var8, true));
                    if (var2.contains(var9)) {
                        var1.f.add(var9);
                    }
                }
            }
        }

        var3 %= 4;

        for (int var17 = 0; var17 < var4 * 2; var17++) {
            var7 += this.i[var3][0];
            var8 += this.i[var3][1];
            var9 = nk.a(this.a(var5 + var7, var6 + var8, true));
            if (var2.contains(var9)) {
                var1.f.add(var9);
            }
        }
    }

    public void c(np var1) {
        int var2 = (int)var1.d >> 4;
        int var3 = (int)var1.e >> 4;

        for (int var4 = var2 - this.g; var4 <= var2 + this.g; var4++) {
            for (int var5 = var3 - this.g; var5 <= var3 + this.g; var5++) {
                nk var6 = this.a(var4, var5, false);
                if (var6 != null) {
                    var6.b(var1);
                }
            }
        }

        this.c.remove(var1);
    }

    private boolean a(int var1, int var2, int var3, int var4, int var5) {
        int var6 = var1 - var3;
        int var7 = var2 - var4;
        return var6 < -var5 || var6 > var5 ? false : var7 >= -var5 && var7 <= var5;
    }

    public void d(np var1) {
        int var2 = (int)var1.s >> 4;
        int var3 = (int)var1.u >> 4;
        double var4 = var1.d - var1.s;
        double var6 = var1.e - var1.u;
        double var8 = var4 * var4 + var6 * var6;
        if (!(var8 < 64.0)) {
            int var10 = (int)var1.d >> 4;
            int var11 = (int)var1.e >> 4;
            int var12 = this.g;
            int var13 = var2 - var10;
            int var14 = var3 - var11;
            if (var13 != 0 || var14 != 0) {
                for (int var15 = var2 - var12; var15 <= var2 + var12; var15++) {
                    for (int var16 = var3 - var12; var16 <= var3 + var12; var16++) {
                        if (!this.a(var15, var16, var10, var11, var12)) {
                            this.a(var15, var16, true).a(var1);
                        }

                        if (!this.a(var15 - var13, var16 - var14, var2, var3, var12)) {
                            nk var17 = this.a(var15 - var13, var16 - var14, false);
                            if (var17 != null) {
                                var17.b(var1);
                            }
                        }
                    }
                }

                this.b(var1);
                var1.d = var1.s;
                var1.e = var1.u;
            }
        }
    }

    public boolean a(np var1, int var2, int var3) {
        nk var4 = this.a(var2, var3, false);
        return var4 != null && nk.b(var4).contains(var1) && !var1.f.contains(nk.a(var4));
    }

    public void a(int var1) {
        var1 = py.a(var1, 3, 20);
        if (var1 != this.g) {
            int var2 = var1 - this.g;

            for (np var4 : this.c) {
                int var5 = (int)var4.s >> 4;
                int var6 = (int)var4.u >> 4;
                if (var2 > 0) {
                    for (int var11 = var5 - var1; var11 <= var5 + var1; var11++) {
                        for (int var12 = var6 - var1; var12 <= var6 + var1; var12++) {
                            nk var9 = this.a(var11, var12, true);
                            if (!nk.b(var9).contains(var4)) {
                                var9.a(var4);
                            }
                        }
                    }
                } else {
                    for (int var7 = var5 - this.g; var7 <= var5 + this.g; var7++) {
                        for (int var8 = var6 - this.g; var8 <= var6 + this.g; var8++) {
                            if (!this.a(var7, var8, var5, var6, var1)) {
                                this.a(var7, var8, true).b(var4);
                            }
                        }
                    }
                }
            }

            this.g = var1;
        }
    }

    public static int b(int var0) {
        return var0 * 16 - 16;
    }
}

