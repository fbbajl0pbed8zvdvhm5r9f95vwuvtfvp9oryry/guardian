import com.google.common.collect.Lists;
import java.util.ArrayList;

public class afi implements afq {
    private ado a;

    @Override
    public boolean a(aao var1, ahn var2) {
        this.a = null;
        int var3 = 0;
        int var4 = 0;
        int var5 = 0;
        int var6 = 0;
        int var7 = 0;
        int var8 = 0;

        for (int var9 = 0; var9 < var1.k_(); var9++) {
            ado var10 = var1.a(var9);
            if (var10 != null) {
                if (var10.b() == adp.H) {
                    var4++;
                } else if (var10.b() == adp.bQ) {
                    var6++;
                } else if (var10.b() == adp.aR) {
                    var5++;
                } else if (var10.b() == adp.aF) {
                    var3++;
                } else if (var10.b() == adp.aO) {
                    var7++;
                } else if (var10.b() == adp.i) {
                    var7++;
                } else if (var10.b() == adp.bz) {
                    var8++;
                } else if (var10.b() == adp.G) {
                    var8++;
                } else if (var10.b() == adp.bl) {
                    var8++;
                } else {
                    if (var10.b() != adp.bL) {
                        return false;
                    }

                    var8++;
                }
            }
        }

        var7 += var5 + var8;
        if (var4 > 3 || var3 > 1) {
            return false;
        }

        if (var4 >= 1 && var3 == 1 && var7 == 0) {
            this.a = new ado(adp.bP);
            if (var6 > 0) {
                ea var18 = new ea();
                ea var22 = new ea();
                ei var26 = new ei();

                for (int var27 = 0; var27 < var1.k_(); var27++) {
                    ado var29 = var1.a(var27);
                    if (var29 != null && var29.b() == adp.bQ && var29.p() && var29.q().b("Explosion", 10)) {
                        var26.a(var29.q().m("Explosion"));
                    }
                }

                var22.a("Explosions", var26);
                var22.a("Flight", (byte)var4);
                var18.a("Fireworks", var22);
                this.a.d(var18);
            }

            return true;
        } else if (var4 == 1 && var3 == 0 && var6 == 0 && var5 > 0 && var8 <= 1) {
            this.a = new ado(adp.bQ);
            ea var17 = new ea();
            ea var21 = new ea();
            byte var25 = 0;
            ArrayList var12 = Lists.newArrayList();

            for (int var13 = 0; var13 < var1.k_(); var13++) {
                ado var14 = var1.a(var13);
                if (var14 != null) {
                    if (var14.b() == adp.aR) {
                        var12.add(acu.c[var14.k()]);
                    } else if (var14.b() == adp.aO) {
                        var21.a("Flicker", true);
                    } else if (var14.b() == adp.i) {
                        var21.a("Trail", true);
                    } else if (var14.b() == adp.bz) {
                        var25 = 1;
                    } else if (var14.b() == adp.G) {
                        var25 = 4;
                    } else if (var14.b() == adp.bl) {
                        var25 = 2;
                    } else if (var14.b() == adp.bL) {
                        var25 = 3;
                    }
                }
            }

            int[] var28 = new int[var12.size()];

            for (int var30 = 0; var30 < var28.length; var30++) {
                var28[var30] = (Integer)var12.get(var30);
            }

            var21.a("Colors", var28);
            var21.a("Type", var25);
            var17.a("Explosion", var21);
            this.a.d(var17);
            return true;
        } else if (var4 == 0 && var3 == 0 && var6 == 1 && var5 > 0 && var5 == var7) {
            ArrayList var16 = Lists.newArrayList();

            for (int var19 = 0; var19 < var1.k_(); var19++) {
                ado var11 = var1.a(var19);
                if (var11 != null) {
                    if (var11.b() == adp.aR) {
                        var16.add(acu.c[var11.k()]);
                    } else if (var11.b() == adp.bQ) {
                        this.a = var11.m();
                        this.a.b = 1;
                    }
                }
            }

            int[] var20 = new int[var16.size()];

            for (int var23 = 0; var23 < var20.length; var23++) {
                var20[var23] = (Integer)var16.get(var23);
            }

            if (this.a != null && this.a.p()) {
                ea var24 = this.a.q().m("Explosion");
                if (var24 == null) {
                    return false;
                }

                var24.a("FadeColors", var20);
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    @Override
    public ado a(aao var1) {
        return this.a.m();
    }

    @Override
    public int a() {
        return 10;
    }

    @Override
    public ado b() {
        return this.a;
    }
}

