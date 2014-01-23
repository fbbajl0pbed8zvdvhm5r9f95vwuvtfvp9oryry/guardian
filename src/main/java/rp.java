import com.google.common.collect.Maps;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class rp {
    public static final rp[] a = new rp[32];
    public static final rp b = null;
    public static final rp c = new rp(1, false, 8171462).b("potion.moveSpeed").b(0, 0).a(yk.d, "91AEAA56-376B-4498-935B-2F7F68070635", 0.2F, 2);
    public static final rp d = new rp(2, true, 5926017).b("potion.moveSlowdown").b(1, 0).a(yk.d, "7107DE5E-7CE8-4030-940E-514C1F160890", -0.15F, 2);
    public static final rp e = new rp(3, false, 14270531).b("potion.digSpeed").b(2, 0).a(1.5);
    public static final rp f = new rp(4, true, 4866583).b("potion.digSlowDown").b(3, 0);
    public static final rp g = new rm(5, false, 9643043).b("potion.damageBoost").b(4, 0).a(yk.e, "648D7064-6A60-4F59-8ABE-C2C23A6DD7A9", 3.0, 2);
    public static final rp h = new ro(6, false, 16262179).b("potion.heal");
    public static final rp i = new ro(7, true, 4393481).b("potion.harm");
    public static final rp j = new rp(8, false, 7889559).b("potion.jump").b(2, 1);
    public static final rp k = new rp(9, true, 5578058).b("potion.confusion").b(3, 1).a(0.25);
    public static final rp l = new rp(10, false, 13458603).b("potion.regeneration").b(7, 0).a(0.25);
    public static final rp m = new rp(11, false, 10044730).b("potion.resistance").b(6, 1);
    public static final rp n = new rp(12, false, 14981690).b("potion.fireResistance").b(7, 1);
    public static final rp o = new rp(13, false, 3035801).b("potion.waterBreathing").b(0, 2);
    public static final rp p = new rp(14, false, 8356754).b("potion.invisibility").b(0, 1);
    public static final rp q = new rp(15, true, 2039587).b("potion.blindness").b(5, 1).a(0.25);
    public static final rp r = new rp(16, false, 2039713).b("potion.nightVision").b(4, 1);
    public static final rp s = new rp(17, true, 5797459).b("potion.hunger").b(1, 1);
    public static final rp t = new rm(18, true, 4738376).b("potion.weakness").b(5, 0).a(yk.e, "22653B89-116E-49DC-9B6B-9971489B5BE5", 2.0, 0);
    public static final rp u = new rp(19, true, 5149489).b("potion.poison").b(6, 0).a(0.25);
    public static final rp v = new rp(20, true, 3484199).b("potion.wither").b(1, 2).a(0.25);
    public static final rp w = new rn(21, false, 16284963).b("potion.healthBoost").b(2, 2).a(yk.a, "5D6F0BA2-1186-46AC-B896-C61C5CEE99CC", 4.0, 0);
    public static final rp x = new rl(22, false, 2445989).b("potion.absorption").b(2, 2);
    public static final rp y = new ro(23, false, 16262179).b("potion.saturation");
    public static final rp z = null;
    public static final rp A = null;
    public static final rp B = null;
    public static final rp C = null;
    public static final rp D = null;
    public static final rp E = null;
    public static final rp F = null;
    public static final rp G = null;
    public final int H;
    private final Map I = Maps.newHashMap();
    private final boolean J;
    private final int K;
    private String L = "";
    private int M = -1;
    private double N;
    private boolean O;

    protected rp(int var1, boolean var2, int var3) {
        this.H = var1;
        a[var1] = this;
        this.J = var2;
        if (var2) {
            this.N = 0.5;
        } else {
            this.N = 1.0;
        }

        this.K = var3;
    }

    protected rp b(int var1, int var2) {
        this.M = var1 + var2 * 8;
        return this;
    }

    public int c() {
        return this.H;
    }

    public void a(sr var1, int var2) {
        if (this.H == l.H) {
            if (var1.aU() < var1.bb()) {
                var1.e(1.0F);
            }
        } else if (this.H == u.H) {
            if (var1.aU() > 1.0F) {
                var1.a(ri.k, 1.0F);
            }
        } else if (this.H == v.H) {
            var1.a(ri.l, 1.0F);
        } else if (this.H == s.H && var1 instanceof zh) {
            ((zh)var1).a(0.025F * (var2 + 1));
        } else if (this.H == y.H && var1 instanceof zh) {
            if (!var1.o.C) {
                ((zh)var1).bS().a(var2 + 1, 1.0F);
            }
        } else if ((this.H != h.H || var1.aT()) && (this.H != i.H || !var1.aT())) {
            if (this.H == i.H && !var1.aT() || this.H == h.H && var1.aT()) {
                var1.a(ri.k, 6 << var2);
            }
        } else {
            var1.e(Math.max(4 << var2, 0));
        }
    }

    public void a(sr var1, sr var2, int var3, double var4) {
        if ((this.H != h.H || var2.aT()) && (this.H != i.H || !var2.aT())) {
            if (this.H == i.H && !var2.aT() || this.H == h.H && var2.aT()) {
                int var7 = (int)(var4 * (6 << var3) + 0.5);
                if (var1 == null) {
                    var2.a(ri.k, var7);
                } else {
                    var2.a(ri.b(var2, var1), var7);
                }
            }
        } else {
            int var6 = (int)(var4 * (4 << var3) + 0.5);
            var2.e(var6);
        }
    }

    public boolean b() {
        return false;
    }

    public boolean a(int var1, int var2) {
        if (this.H == l.H) {
            int var5 = 50 >> var2;
            return var5 > 0 ? var1 % var5 == 0 : true;
        } else if (this.H == u.H) {
            int var4 = 25 >> var2;
            return var4 > 0 ? var1 % var4 == 0 : true;
        } else if (this.H == v.H) {
            int var3 = 40 >> var2;
            return var3 > 0 ? var1 % var3 == 0 : true;
        } else {
            return this.H == s.H;
        }
    }

    public rp b(String var1) {
        this.L = var1;
        return this;
    }

    public String a() {
        return this.L;
    }

    @Environment(EnvType.CLIENT)
    public boolean d() {
        return this.M >= 0;
    }

    @Environment(EnvType.CLIENT)
    public int e() {
        return this.M;
    }

    @Environment(EnvType.CLIENT)
    public boolean f() {
        return this.J;
    }

    @Environment(EnvType.CLIENT)
    public static String a(rq var0) {
        if (var0.g()) {
            return "**:**";
        }

        int var1 = var0.b();
        return qe.a(var1);
    }

    protected rp a(double var1) {
        this.N = var1;
        return this;
    }

    public double g() {
        return this.N;
    }

    public boolean i() {
        return this.O;
    }

    public int j() {
        return this.K;
    }

    public rp a(td var1, String var2, double var3, int var5) {
        tf var6 = new tf(UUID.fromString(var2), this.a(), var3, var5);
        this.I.put(var1, var6);
        return this;
    }

    public void a(sr var1, th var2, int var3) {
        for (Entry var5 : this.I.entrySet()) {
            te var6 = var2.a((td)var5.getKey());
            if (var6 != null) {
                var6.b((tf)var5.getValue());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public Map k() {
        return this.I;
    }

    public void b(sr var1, th var2, int var3) {
        for (Entry var5 : this.I.entrySet()) {
            te var6 = var2.a((td)var5.getKey());
            if (var6 != null) {
                tf var7 = (tf)var5.getValue();
                var6.b(var7);
                var6.a(new tf(var7.a(), this.a() + " " + var3, this.a(var3, var7), var7.c()));
            }
        }
    }

    public double a(int var1, tf var2) {
        return var2.d() * (var1 + 1);
    }
}

