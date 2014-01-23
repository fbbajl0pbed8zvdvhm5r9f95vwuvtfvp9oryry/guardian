import com.google.common.collect.Lists;
import java.util.ArrayList;

public abstract class agd {
    private static final agd[] a = new agd[256];
    public static final agd[] b;
    public static final agd c = new ags(0, 10, 0);
    public static final agd d = new ags(1, 5, 1);
    public static final agd e = new ags(2, 5, 2);
    public static final agd f = new ags(3, 2, 3);
    public static final agd g = new ags(4, 5, 4);
    public static final agd h = new agr(5, 2);
    public static final agd i = new agv(6, 2);
    public static final agd j = new agt(7, 1);
    public static final agd k = new aga(16, 10, 0);
    public static final agd l = new aga(17, 5, 1);
    public static final agd m = new aga(18, 5, 2);
    public static final agd n = new agp(19, 5);
    public static final agd o = new agn(20, 2);
    public static final agd p = new agq(21, 2, age.g);
    public static final agd q = new agc(32, 10);
    public static final agd r = new agu(33, 1);
    public static final agd s = new agb(34, 5);
    public static final agd t = new agq(35, 2, age.h);
    public static final agd u = new afw(48, 10);
    public static final agd v = new afz(49, 2);
    public static final agd w = new afx(50, 2);
    public static final agd x = new afy(51, 1);
    public static final agd y = new agq(61, 2, age.i);
    public static final agd z = new ago(62, 2, age.i);
    public final int A;
    private final int D;
    public age B;
    protected String C;

    public static agd c(int var0) {
        return var0 >= 0 && var0 < a.length ? a[var0] : null;
    }

    protected agd(int var1, int var2, age var3) {
        this.A = var1;
        this.D = var2;
        this.B = var3;
        if (a[var1] != null) {
            throw new IllegalArgumentException("Duplicate enchantment id!");
        }

        a[var1] = this;
    }

    public int c() {
        return this.D;
    }

    public int d() {
        return 1;
    }

    public int b() {
        return 1;
    }

    public int a(int var1) {
        return 1 + var1 * 10;
    }

    public int b(int var1) {
        return this.a(var1) + 5;
    }

    public int a(int var1, ri var2) {
        return 0;
    }

    public float a(int var1, sv var2) {
        return 0.0F;
    }

    public boolean a(agd var1) {
        return this != var1;
    }

    public agd b(String var1) {
        this.C = var1;
        return this;
    }

    public String a() {
        return "enchantment." + this.C;
    }

    public String d(int var1) {
        String var2 = dw.a(this.a());
        return var2 + " " + dw.a("enchantment.level." + var1);
    }

    public boolean a(ado var1) {
        return this.B.a(var1.b());
    }

    public void a(sr var1, ru var2, int var3) {
    }

    public void b(sr var1, ru var2, int var3) {
    }

    static {
        ArrayList var0 = Lists.newArrayList();

        for (agd var4 : a) {
            if (var4 != null) {
                var0.add(var4);
            }
        }

        b = var0.toArray(new agd[0]);
    }
}

