public class vb extends ue {
    private final ss a;
    private final yj b;
    private sr c;
    private int d = -1;
    private double e;
    private int f;
    private int g;
    private int h;
    private float i;
    private float j;

    public vb(yj var1, double var2, int var4, float var5) {
        this(var1, var2, var4, var4, var5);
    }

    public vb(yj var1, double var2, int var4, int var5, float var6) {
        if (!(var1 instanceof sr)) {
            throw new IllegalArgumentException("ArrowAttackGoal requires Mob implements RangedAttackMob");
        }

        this.b = var1;
        this.a = (ss)var1;
        this.e = var2;
        this.g = var4;
        this.h = var5;
        this.i = var6;
        this.j = var6 * var6;
        this.a(3);
    }

    @Override
    public boolean a() {
        sr var1 = this.a.q();
        if (var1 == null) {
            return false;
        }

        this.c = var1;
        return true;
    }

    @Override
    public boolean b() {
        return this.a() || !this.a.o().g();
    }

    @Override
    public void d() {
        this.c = null;
        this.f = 0;
        this.d = -1;
    }

    @Override
    public void e() {
        double var1 = this.a.e(this.c.s, this.c.C.b, this.c.u);
        boolean var3 = this.a.p().a(this.c);
        if (var3) {
            this.f++;
        } else {
            this.f = 0;
        }

        if (!(var1 > this.j) && this.f >= 20) {
            this.a.o().h();
        } else {
            this.a.o().a(this.c, this.e);
        }

        this.a.l().a(this.c, 30.0F, 30.0F);
        if (--this.d == 0) {
            if (var1 > this.j || !var3) {
                return;
            }

            float var4 = py.a(var1) / this.i;
            float var5 = var4;
            if (var5 < 0.1F) {
                var5 = 0.1F;
            }

            if (var5 > 1.0F) {
                var5 = 1.0F;
            }

            this.b.a(this.c, var5);
            this.d = py.d(var4 * (this.h - this.g) + this.g);
        } else if (this.d < 0) {
            float var6 = py.a(var1) / this.i;
            this.d = py.d(var6 * (this.h - this.g) + this.g);
        }
    }
}

