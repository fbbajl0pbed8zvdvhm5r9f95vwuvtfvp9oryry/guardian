import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class aac {
    public List b = Lists.newArrayList();
    public List c = Lists.newArrayList();
    public int d;
    @Environment(EnvType.CLIENT)
    private short a;
    private int f = -1;
    private int g;
    private final Set h = Sets.newHashSet();
    protected List e = Lists.newArrayList();
    private Set i = Sets.newHashSet();

    protected abk a(abk var1) {
        var1.e = this.c.size();
        this.c.add(var1);
        this.b.add(null);
        return var1;
    }

    public void a(aam var1) {
        if (this.e.contains(var1)) {
            throw new IllegalArgumentException("Listener already listening");
        }

        this.e.add(var1);
        var1.a(this, this.a());
        this.b();
    }

    @Environment(EnvType.CLIENT)
    public void b(aam var1) {
        this.e.remove(var1);
    }

    public List a() {
        ArrayList var1 = Lists.newArrayList();

        for (int var2 = 0; var2 < this.c.size(); var2++) {
            var1.add(((abk)this.c.get(var2)).d());
        }

        return var1;
    }

    public void b() {
        for (int var1 = 0; var1 < this.c.size(); var1++) {
            ado var2 = ((abk)this.c.get(var1)).d();
            ado var3 = (ado)this.b.get(var1);
            if (!ado.b(var3, var2)) {
                var3 = var2 == null ? null : var2.m();
                this.b.set(var1, var3);

                for (int var4 = 0; var4 < this.e.size(); var4++) {
                    ((aam)this.e.get(var4)).a(this, var1, var3);
                }
            }
        }
    }

    public boolean a(zh var1, int var2) {
        return false;
    }

    public abk a(qq var1, int var2) {
        for (int var3 = 0; var3 < this.c.size(); var3++) {
            abk var4 = (abk)this.c.get(var3);
            if (var4.a(var1, var2)) {
                return var4;
            }
        }

        return null;
    }

    public abk a(int var1) {
        return (abk)this.c.get(var1);
    }

    public ado b(zh var1, int var2) {
        abk var3 = (abk)this.c.get(var2);
        return var3 != null ? var3.d() : null;
    }

    public ado a(int var1, int var2, int var3, zh var4) {
        ado var5 = null;
        zf var6 = var4.bm;
        if (var3 == 5) {
            int var7 = this.g;
            this.g = c(var2);
            if ((var7 != 1 || this.g != 2) && var7 != this.g) {
                this.d();
            } else if (var6.q() == null) {
                this.d();
            } else if (this.g == 0) {
                this.f = b(var2);
                if (d(this.f)) {
                    this.g = 1;
                    this.h.clear();
                } else {
                    this.d();
                }
            } else if (this.g == 1) {
                abk var8 = (abk)this.c.get(var1);
                if (var8 != null && a(var8, var6.q(), true) && var8.a(var6.q()) && var6.q().b > this.h.size() && this.b(var8)) {
                    this.h.add(var8);
                }
            } else if (this.g == 2) {
                if (!this.h.isEmpty()) {
                    ado var22 = var6.q().m();
                    int var9 = var6.q().b;

                    for (abk var11 : this.h) {
                        if (var11 != null && a(var11, var6.q(), true) && var11.a(var6.q()) && var6.q().b >= this.h.size() && this.b(var11)) {
                            ado var12 = var22.m();
                            int var13 = var11.e() ? var11.d().b : 0;
                            a(this.h, this.f, var12, var13);
                            if (var12.b > var12.e()) {
                                var12.b = var12.e();
                            }

                            if (var12.b > var11.a()) {
                                var12.b = var11.a();
                            }

                            var9 -= var12.b - var13;
                            var11.c(var12);
                        }
                    }

                    var22.b = var9;
                    if (var22.b <= 0) {
                        var22 = null;
                    }

                    var6.b(var22);
                }

                this.d();
            } else {
                this.d();
            }
        } else if (this.g != 0) {
            this.d();
        } else if ((var3 == 0 || var3 == 1) && (var2 == 0 || var2 == 1)) {
            if (var1 == -999) {
                if (var6.q() != null) {
                    if (var2 == 0) {
                        var4.a(var6.q(), true);
                        var6.b((ado)null);
                    }

                    if (var2 == 1) {
                        var4.a(var6.q().a(1), true);
                        if (var6.q().b == 0) {
                            var6.b((ado)null);
                        }
                    }
                }
            } else if (var3 == 1) {
                if (var1 < 0) {
                    return null;
                }

                abk var20 = (abk)this.c.get(var1);
                if (var20 != null && var20.a(var4)) {
                    ado var27 = this.b(var4, var1);
                    if (var27 != null) {
                        adm var32 = var27.b();
                        var5 = var27.m();
                        if (var20.d() != null && var20.d().b() == var32) {
                            this.a(var1, var2, true, var4);
                        }
                    }
                }
            } else {
                if (var1 < 0) {
                    return null;
                }

                abk var21 = (abk)this.c.get(var1);
                if (var21 != null) {
                    ado var28 = var21.d();
                    ado var33 = var6.q();
                    if (var28 != null) {
                        var5 = var28.m();
                    }

                    if (var28 == null) {
                        if (var33 != null && var21.a(var33)) {
                            int var39 = var2 == 0 ? var33.b : 1;
                            if (var39 > var21.a()) {
                                var39 = var21.a();
                            }

                            if (var33.b >= var39) {
                                var21.c(var33.a(var39));
                            }

                            if (var33.b == 0) {
                                var6.b((ado)null);
                            }
                        }
                    } else if (var21.a(var4)) {
                        if (var33 == null) {
                            int var38 = var2 == 0 ? var28.b : (var28.b + 1) / 2;
                            ado var42 = var21.a(var38);
                            var6.b(var42);
                            if (var28.b == 0) {
                                var21.c(null);
                            }

                            var21.a(var4, var6.q());
                        } else if (var21.a(var33)) {
                            if (var28.b() == var33.b() && var28.k() == var33.k() && ado.a(var28, var33)) {
                                int var37 = var2 == 0 ? var33.b : 1;
                                if (var37 > var21.a() - var28.b) {
                                    var37 = var21.a() - var28.b;
                                }

                                if (var37 > var33.e() - var28.b) {
                                    var37 = var33.e() - var28.b;
                                }

                                var33.a(var37);
                                if (var33.b == 0) {
                                    var6.b((ado)null);
                                }

                                var28.b += var37;
                            } else if (var33.b <= var21.a()) {
                                var21.c(var33);
                                var6.b(var28);
                            }
                        } else if (var28.b() == var33.b() && var33.e() > 1 && (!var28.h() || var28.k() == var33.k()) && ado.a(var28, var33)) {
                            int var36 = var28.b;
                            if (var36 > 0 && var36 + var33.b <= var33.e()) {
                                var33.b += var36;
                                var28 = var21.a(var36);
                                if (var28.b == 0) {
                                    var21.c(null);
                                }

                                var21.a(var4, var6.q());
                            }
                        }
                    }

                    var21.f();
                }
            }
        } else if (var3 == 2 && var2 >= 0 && var2 < 9) {
            abk var19 = (abk)this.c.get(var1);
            if (var19.a(var4)) {
                ado var26 = var6.a(var2);
                boolean var31 = var26 == null || var19.d == var6 && var19.a(var26);
                int var35 = -1;
                if (!var31) {
                    var35 = var6.l();
                    var31 |= var35 > -1;
                }

                if (var19.e() && var31) {
                    ado var41 = var19.d();
                    var6.a(var2, var41.m());
                    if ((var19.d != var6 || !var19.a(var26)) && var26 != null) {
                        if (var35 > -1) {
                            var6.a(var26);
                            var19.a(var41.b);
                            var19.c(null);
                            var19.a(var4, var41);
                        }
                    } else {
                        var19.a(var41.b);
                        var19.c(var26);
                        var19.a(var4, var41);
                    }
                } else if (!var19.e() && var26 != null && var19.a(var26)) {
                    var6.a(var2, null);
                    var19.c(var26);
                }
            }
        } else if (var3 == 3 && var4.bE.d && var6.q() == null && var1 >= 0) {
            abk var18 = (abk)this.c.get(var1);
            if (var18 != null && var18.e()) {
                ado var25 = var18.d().m();
                var25.b = var25.e();
                var6.b(var25);
            }
        } else if (var3 == 4 && var6.q() == null && var1 >= 0) {
            abk var17 = (abk)this.c.get(var1);
            if (var17 != null && var17.e() && var17.a(var4)) {
                ado var24 = var17.a(var2 == 0 ? 1 : var17.d().b);
                var17.a(var4, var24);
                var4.a(var24, true);
            }
        } else if (var3 == 6 && var1 >= 0) {
            abk var16 = (abk)this.c.get(var1);
            ado var23 = var6.q();
            if (var23 != null && (var16 == null || !var16.e() || !var16.a(var4))) {
                int var30 = var2 == 0 ? 0 : this.c.size() - 1;
                int var34 = var2 == 0 ? 1 : -1;

                for (int var40 = 0; var40 < 2; var40++) {
                    for (int var43 = var30; var43 >= 0 && var43 < this.c.size() && var23.b < var23.e(); var43 += var34) {
                        abk var44 = (abk)this.c.get(var43);
                        if (var44.e() && a(var44, var23, true) && var44.a(var4) && this.a(var23, var44) && (var40 != 0 || var44.d().b != var44.d().e())) {
                            int var14 = Math.min(var23.e() - var23.b, var44.d().b);
                            ado var15 = var44.a(var14);
                            var23.b += var14;
                            if (var15.b <= 0) {
                                var44.c(null);
                            }

                            var44.a(var4, var15);
                        }
                    }
                }
            }

            this.b();
        }

        return var5;
    }

    public boolean a(ado var1, abk var2) {
        return true;
    }

    protected void a(int var1, int var2, boolean var3, zh var4) {
        this.a(var1, var2, 1, var4);
    }

    public void b(zh var1) {
        zf var2 = var1.bm;
        if (var2.q() != null) {
            var1.a(var2.q(), false);
            var2.b((ado)null);
        }
    }

    public void a(qq var1) {
        this.b();
    }

    public void a(int var1, ado var2) {
        this.a(var1).c(var2);
    }

    @Environment(EnvType.CLIENT)
    public void a(ado[] var1) {
        for (int var2 = 0; var2 < var1.length; var2++) {
            this.a(var2).c(var1[var2]);
        }
    }

    @Environment(EnvType.CLIENT)
    public void b(int var1, int var2) {
    }

    @Environment(EnvType.CLIENT)
    public short a(zf var1) {
        this.a++;
        return this.a;
    }

    public boolean c(zh var1) {
        return !this.i.contains(var1);
    }

    public void a(zh var1, boolean var2) {
        if (var2) {
            this.i.remove(var1);
        } else {
            this.i.add(var1);
        }
    }

    public abstract boolean a(zh var1);

    protected boolean a(ado var1, int var2, int var3, boolean var4) {
        boolean var5 = false;
        int var6 = var2;
        if (var4) {
            var6 = var3 - 1;
        }

        if (var1.f()) {
            while (var1.b > 0 && (!var4 && var6 < var3 || var4 && var6 >= var2)) {
                abk var7 = (abk)this.c.get(var6);
                ado var8 = var7.d();
                if (var8 != null && var8.b() == var1.b() && (!var1.h() || var1.k() == var8.k()) && ado.a(var1, var8)) {
                    int var9 = var8.b + var1.b;
                    if (var9 <= var1.e()) {
                        var1.b = 0;
                        var8.b = var9;
                        var7.f();
                        var5 = true;
                    } else if (var8.b < var1.e()) {
                        var1.b = var1.b - (var1.e() - var8.b);
                        var8.b = var1.e();
                        var7.f();
                        var5 = true;
                    }
                }

                if (var4) {
                    var6--;
                } else {
                    var6++;
                }
            }
        }

        if (var1.b > 0) {
            if (var4) {
                var6 = var3 - 1;
            } else {
                var6 = var2;
            }

            while (!var4 && var6 < var3 || var4 && var6 >= var2) {
                abk var11 = (abk)this.c.get(var6);
                ado var12 = var11.d();
                if (var12 == null) {
                    var11.c(var1.m());
                    var11.f();
                    var1.b = 0;
                    var5 = true;
                    break;
                }

                if (var4) {
                    var6--;
                } else {
                    var6++;
                }
            }
        }

        return var5;
    }

    public static int b(int var0) {
        return var0 >> 2 & 3;
    }

    public static int c(int var0) {
        return var0 & 3;
    }

    @Environment(EnvType.CLIENT)
    public static int d(int var0, int var1) {
        return var0 & 3 | (var1 & 3) << 2;
    }

    public static boolean d(int var0) {
        return var0 == 0 || var0 == 1;
    }

    protected void d() {
        this.g = 0;
        this.h.clear();
    }

    public static boolean a(abk var0, ado var1, boolean var2) {
        boolean var3 = var0 == null || !var0.e();
        if (var0 != null && var0.e() && var1 != null && var1.a(var0.d()) && ado.a(var0.d(), var1)) {
            int var10002 = var2 ? 0 : var1.b;
            var3 |= var0.d().b + var10002 <= var1.e();
        }

        return var3;
    }

    public static void a(Set var0, int var1, ado var2, int var3) {
        switch (var1) {
            case 0:
                var2.b = py.d((float)var2.b / var0.size());
                break;
            case 1:
                var2.b = 1;
        }

        var2.b += var3;
    }

    public boolean b(abk var1) {
        return true;
    }

    public static int b(qq var0) {
        if (var0 == null) {
            return 0;
        }

        int var1 = 0;
        float var2 = 0.0F;

        for (int var3 = 0; var3 < var0.k_(); var3++) {
            ado var4 = var0.a(var3);
            if (var4 != null) {
                var2 += (float)var4.b / Math.min(var0.e(), var4.e());
                var1++;
            }
        }

        var2 /= var0.k_();
        return py.d(var2 * 14.0F) + (var1 > 0 ? 1 : 0);
    }
}

