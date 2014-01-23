public class aga extends agd {
    private static final String[] D = new String[]{"all", "undead", "arthropods"};
    private static final int[] E = new int[]{1, 5, 5};
    private static final int[] F = new int[]{11, 8, 8};
    private static final int[] G = new int[]{20, 20, 20};
    public final int a;

    public aga(int var1, int var2, int var3) {
        super(var1, var2, age.g);
        this.a = var3;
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
        return 5;
    }

    @Override
    public float a(int var1, sv var2) {
        if (this.a == 0) {
            return var1 * 1.25F;
        } else if (this.a == 1 && var2 == sv.b) {
            return var1 * 2.5F;
        } else {
            return this.a == 2 && var2 == sv.c ? var1 * 2.5F : 0.0F;
        }
    }

    @Override
    public String a() {
        return "enchantment.damage." + D[this.a];
    }

    @Override
    public boolean a(agd var1) {
        return !(var1 instanceof aga);
    }

    @Override
    public boolean a(ado var1) {
        return var1.b() instanceof abq ? true : super.a(var1);
    }

    @Override
    public void a(sr var1, ru var2, int var3) {
        if (var2 instanceof sr) {
            sr var4 = (sr)var2;
            if (this.a == 2 && var4.bg() == sv.c) {
                int var5 = 20 + var1.aK().nextInt(10 * var3);
                var4.c(new rq(rp.d.H, var5, 3));
            }
        }
    }
}

