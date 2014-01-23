public class ags extends agd {
    private static final String[] D = new String[]{"all", "fire", "fall", "explosion", "projectile"};
    private static final int[] E = new int[]{1, 10, 5, 5, 3};
    private static final int[] F = new int[]{11, 8, 6, 8, 6};
    private static final int[] G = new int[]{20, 12, 10, 12, 15};
    public final int a;

    public ags(int var1, int var2, int var3) {
        super(var1, var2, age.b);
        this.a = var3;
        if (var3 == 2) {
            this.B = age.c;
        }
    }

    @Override
    public int a(int var1) {
        return E[this.a] + (var1 - 1) * F[this.a];
    }

    @Override
    public int b(int var1) {
        return this.a(var1) + G[this.a];
    }

    @Override
    public int b() {
        return 4;
    }

    @Override
    public int a(int var1, ri var2) {
        if (var2.g()) {
            return 0;
        } else {
            float var3 = (6 + var1 * var1) / 3.0F;
            if (this.a == 0) {
                return py.d(var3 * 0.75F);
            } else if (this.a == 1 && var2.o()) {
                return py.d(var3 * 1.25F);
            } else if (this.a == 2 && var2 == ri.h) {
                return py.d(var3 * 2.5F);
            } else if (this.a == 3 && var2.c()) {
                return py.d(var3 * 1.5F);
            } else {
                return this.a == 4 && var2.a() ? py.d(var3 * 1.5F) : 0;
            }
        }
    }

    @Override
    public String a() {
        return "enchantment.protect." + D[this.a];
    }

    @Override
    public boolean a(agd var1) {
        if (var1 instanceof ags) {
            ags var2 = (ags)var1;
            return var2.a == this.a ? false : this.a == 2 || var2.a == 2;
        } else {
            return super.a(var1);
        }
    }

    public static int a(ru var0, int var1) {
        int var2 = agf.a(agd.d.A, var0.al());
        if (var2 > 0) {
            var1 -= py.d(var1 * (var2 * 0.15F));
        }

        return var1;
    }

    public static double a(ru var0, double var1) {
        int var3 = agf.a(agd.f.A, var0.al());
        if (var3 > 0) {
            var1 -= py.c(var1 * (var3 * 0.15F));
        }

        return var1;
    }
}

