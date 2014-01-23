import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class aae extends aac {
    private static final Logger f = LogManager.getLogger();
    private qq g = new abi();
    private qq h = new aaf(this, "Repair", true, 2);
    private ahn i;
    private cw j;
    public int a;
    private int k;
    private String l;
    private final zh m;

    @Environment(EnvType.CLIENT)
    public aae(zf var1, ahn var2, zh var3) {
        this(var1, var2, cw.a, var3);
    }

    public aae(zf var1, ahn var2, cw var3, zh var4) {
        this.j = var3;
        this.i = var2;
        this.m = var4;
        this.a(new abk(this.h, 0, 27, 47));
        this.a(new abk(this.h, 1, 76, 47));
        this.a(new aag(this, this.g, 2, 134, 47, var2, var3));

        for (int var5 = 0; var5 < 3; var5++) {
            for (int var6 = 0; var6 < 9; var6++) {
                this.a(new abk(var1, var6 + var5 * 9 + 9, 8 + var6 * 18, 84 + var5 * 18));
            }
        }

        for (int var7 = 0; var7 < 9; var7++) {
            this.a(new abk(var1, var7, 8 + var7 * 18, 142));
        }
    }

    @Override
    public void a(qq var1) {
        super.a(var1);
        if (var1 == this.h) {
            this.e();
        }
    }

    public void e() {
        boolean var1 = false;
        boolean var2 = true;
        boolean var3 = true;
        boolean var4 = true;
        byte var5 = 2;
        boolean var6 = true;
        boolean var7 = true;
        ado var8 = this.h.a(0);
        this.a = 1;
        int var9 = 0;
        int var10 = 0;
        byte var11 = 0;
        if (var8 == null) {
            this.g.a(0, null);
            this.a = 0;
        } else {
            ado var12 = var8.m();
            ado var13 = this.h.a(1);
            Map var14 = agf.a(var12);
            boolean var15 = false;
            var10 += var8.C() + (var13 == null ? 0 : var13.C());
            this.k = 0;
            if (var13 != null) {
                var15 = var13.b() == adp.bR && adp.bR.g(var13).c() > 0;
                if (var12.g() && var12.b().a(var8, var13)) {
                    int var28 = Math.min(var12.j(), var12.l() / 4);
                    if (var28 <= 0) {
                        this.g.a(0, null);
                        this.a = 0;
                        return;
                    }

                    int var32;
                    for (var32 = 0; var28 > 0 && var32 < var13.b; var32++) {
                        int var34 = var12.j() - var28;
                        var12.b(var34);
                        var9++;
                        var28 = Math.min(var12.j(), var12.l() / 4);
                    }

                    this.k = var32;
                } else {
                    if (!var15 && (var12.b() != var13.b() || !var12.g())) {
                        this.g.a(0, null);
                        this.a = 0;
                        return;
                    }

                    if (var12.g() && !var15) {
                        int var16 = var8.l() - var8.j();
                        int var17 = var13.l() - var13.j();
                        int var18 = var17 + var12.l() * 12 / 100;
                        int var19 = var16 + var18;
                        int var20 = var12.l() - var19;
                        if (var20 < 0) {
                            var20 = 0;
                        }

                        if (var20 < var12.k()) {
                            var12.b(var20);
                            var9 += 2;
                        }
                    }

                    Map var27 = agf.a(var13);

                    for (int var33 : var27.keySet()) {
                        agd var35 = agd.c(var33);
                        if (var35 != null) {
                            int var36 = var14.containsKey(var33) ? (Integer)var14.get(var33) : 0;
                            int var21 = (Integer)var27.get(var33);
                            var21 = var36 == var21 ? ++var21 : Math.max(var21, var36);
                            boolean var22 = var35.a(var8);
                            if (this.m.bE.d || var8.b() == adp.bR) {
                                var22 = true;
                            }

                            for (int var24 : var14.keySet()) {
                                if (var24 != var33 && !var35.a(agd.c(var24))) {
                                    var22 = false;
                                    var9++;
                                }
                            }

                            if (var22) {
                                if (var21 > var35.b()) {
                                    var21 = var35.b();
                                }

                                var14.put(var33, var21);
                                int var39 = 0;
                                switch (var35.c()) {
                                    case 1:
                                        var39 = 8;
                                        break;
                                    case 2:
                                        var39 = 4;
                                    case 3:
                                    case 4:
                                    case 6:
                                    case 7:
                                    case 8:
                                    case 9:
                                    default:
                                        break;
                                    case 5:
                                        var39 = 2;
                                        break;
                                    case 10:
                                        var39 = 1;
                                }

                                if (var15) {
                                    var39 = Math.max(1, var39 / 2);
                                }

                                var9 += var39 * var21;
                            }
                        }
                    }
                }
            }

            if (StringUtils.isBlank(this.l)) {
                if (var8.u()) {
                    var11 = 1;
                    var9 += var11;
                    var12.t();
                }
            } else if (!this.l.equals(var8.s())) {
                var11 = 1;
                var9 += var11;
                var12.c(this.l);
            }

            this.a = var10 + var9;
            if (var9 <= 0) {
                var12 = null;
            }

            if (var11 == var9 && var11 > 0 && this.a >= 40) {
                this.a = 39;
            }

            if (this.a >= 40 && !this.m.bE.d) {
                var12 = null;
            }

            if (var12 != null) {
                int var29 = var12.C();
                if (var13 != null && var29 < var13.C()) {
                    var29 = var13.C();
                }

                var29 = var29 * 2 + 1;
                var12.c(var29);
                agf.a(var14, var12);
            }

            this.g.a(0, var12);
            this.b();
        }
    }

    @Override
    public void a(aam var1) {
        super.a(var1);
        var1.a(this, 0, this.a);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void b(int var1, int var2) {
        if (var1 == 0) {
            this.a = var2;
        }
    }

    @Override
    public void b(zh var1) {
        super.b(var1);
        if (!this.i.C) {
            for (int var2 = 0; var2 < this.h.k_(); var2++) {
                ado var3 = this.h.b(var2);
                if (var3 != null) {
                    var1.a(var3, false);
                }
            }
        }
    }

    @Override
    public boolean a(zh var1) {
        return this.i.c(this.j) != ajz.bQ ? false : !(var1.e(this.j.n() + 0.5, this.j.o() + 0.5, this.j.p() + 0.5) > 64.0);
    }

    @Override
    public ado b(zh var1, int var2) {
        ado var3 = null;
        abk var4 = (abk)this.c.get(var2);
        if (var4 != null && var4.e()) {
            ado var5 = var4.d();
            var3 = var5.m();
            if (var2 == 2) {
                if (!this.a(var5, 3, 39, true)) {
                    return null;
                }

                var4.a(var5, var3);
            } else if (var2 != 0 && var2 != 1) {
                if (var2 >= 3 && var2 < 39 && !this.a(var5, 0, 2, false)) {
                    return null;
                }
            } else if (!this.a(var5, 3, 39, false)) {
                return null;
            }

            if (var5.b == 0) {
                var4.c(null);
            } else {
                var4.f();
            }

            if (var5.b == var3.b) {
                return null;
            }

            var4.a(var1, var5);
        }

        return var3;
    }

    public void a(String var1) {
        this.l = var1;
        if (this.a(2).e()) {
            ado var2 = this.a(2).d();
            if (StringUtils.isBlank(var1)) {
                var2.t();
            } else {
                var2.c(this.l);
            }
        }

        this.e();
    }
}

