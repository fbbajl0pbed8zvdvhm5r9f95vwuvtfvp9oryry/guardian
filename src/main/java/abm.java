import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class abm extends adm {
    private static final int[] m = new int[]{11, 16, 15, 13};
    private static final String[] n = new String[]{"leather_helmet_overlay", "leather_chestplate_overlay", "leather_leggings_overlay", "leather_boots_overlay"};
    public static final String[] a = new String[]{
        "empty_armor_slot_helmet", "empty_armor_slot_chestplate", "empty_armor_slot_leggings", "empty_armor_slot_boots"
    };
    private static final dc o = new abn();
    public final int b;
    public final int c;
    public final int d;
    private final abo p;
    @Environment(EnvType.CLIENT)
    private qu q;
    @Environment(EnvType.CLIENT)
    private qu r;

    public abm(abo var1, int var2, int var3) {
        this.p = var1;
        this.b = var3;
        this.d = var2;
        this.c = var1.b(var3);
        this.f(var1.a(var3));
        this.h = 1;
        this.a(ace.j);
        ald.a.a(this, o);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int a(ado var1, int var2) {
        if (var2 > 0) {
            return 16777215;
        }

        int var3 = this.b(var1);
        if (var3 < 0) {
            var3 = 16777215;
        }

        return var3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean b() {
        return this.p == abo.a;
    }

    @Override
    public int c() {
        return this.p.a();
    }

    public abo o_() {
        return this.p;
    }

    public boolean c_(ado var1) {
        if (this.p != abo.a) {
            return false;
        } else if (!var1.p()) {
            return false;
        } else {
            return !var1.q().b("display", 10) ? false : var1.q().m("display").b("color", 3);
        }
    }

    public int b(ado var1) {
        if (this.p != abo.a) {
            return -1;
        } else {
            ea var2 = var1.q();
            if (var2 == null) {
                return 10511680;
            } else {
                ea var3 = var2.m("display");
                if (var3 == null) {
                    return 10511680;
                } else {
                    return var3.b("color", 3) ? var3.f("color") : 10511680;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(int var1, int var2) {
        return var2 == 1 ? this.q : super.a(var1, var2);
    }

    public void c(ado var1) {
        if (this.p == abo.a) {
            ea var2 = var1.q();
            if (var2 != null) {
                ea var3 = var2.m("display");
                if (var3.c("color")) {
                    var3.o("color");
                }
            }
        }
    }

    public void b(ado var1, int var2) {
        if (this.p != abo.a) {
            throw new UnsupportedOperationException("Can't dye non-leather!");
        }

        ea var3 = var1.q();
        if (var3 == null) {
            var3 = new ea();
            var1.d(var3);
        }

        ea var4 = var3.m("display");
        if (!var3.b("display", 10)) {
            var3.a("display", var4);
        }

        var4.a("color", var2);
    }

    @Override
    public boolean a(ado var1, ado var2) {
        return this.p.b() == var2.b() ? true : super.a(var1, var2);
    }

    @Override
    public ado a(ado var1, ahn var2, zh var3) {
        int var4 = ss.c(var1) - 1;
        ado var5 = var3.q(var4);
        if (var5 == null) {
            var3.c(var4, var1.m());
            var1.b = 0;
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        super.a(var1);
        if (this.p == abo.a) {
            this.q = var1.a(n[this.b]);
        }

        this.r = var1.a(a[this.b]);
    }

    @Environment(EnvType.CLIENT)
    public static qu b(int var0) {
        switch (var0) {
            case 0:
                return adp.ac.r;
            case 1:
                return adp.ad.r;
            case 2:
                return adp.ae.r;
            case 3:
                return adp.af.r;
            default:
                return null;
        }
    }
}

