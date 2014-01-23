import java.util.Random;

public class aqc extends app implements qw {
    public int a;
    public float f;
    public float g;
    public float h;
    public float i;
    public float j;
    public float k;
    public float l;
    public float m;
    public float n;
    private static Random o = new Random();
    private String p;

    @Override
    public void b(ea var1) {
        super.b(var1);
        if (this.d()) {
            var1.a("CustomName", this.p);
        }
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        if (var1.b("CustomName", 8)) {
            this.p = var1.j("CustomName");
        }
    }

    @Override
    public void n() {
        super.n();
        this.k = this.j;
        this.m = this.l;
        zh var1 = this.b.a(this.c.n() + 0.5F, this.c.o() + 0.5F, this.c.p() + 0.5F, 3.0);
        if (var1 != null) {
            double var2 = var1.s - (this.c.n() + 0.5F);
            double var4 = var1.u - (this.c.p() + 0.5F);
            this.n = (float)Math.atan2(var4, var2);
            this.j += 0.1F;
            if (this.j < 0.5F || o.nextInt(40) == 0) {
                float var6 = this.h;

                do {
                    this.h = this.h + (o.nextInt(4) - o.nextInt(4));
                } while (var6 == this.h);
            }
        } else {
            this.n += 0.02F;
            this.j -= 0.1F;
        }

        while (this.l >= (float) Math.PI) {
            this.l -= (float) (Math.PI * 2);
        }

        while (this.l < (float) -Math.PI) {
            this.l += (float) (Math.PI * 2);
        }

        while (this.n >= (float) Math.PI) {
            this.n -= (float) (Math.PI * 2);
        }

        while (this.n < (float) -Math.PI) {
            this.n += (float) (Math.PI * 2);
        }

        float var7 = this.n - this.l;

        while (var7 >= (float) Math.PI) {
            var7 -= (float) (Math.PI * 2);
        }

        while (var7 < (float) -Math.PI) {
            var7 += (float) (Math.PI * 2);
        }

        this.l += var7 * 0.4F;
        if (this.j < 0.0F) {
            this.j = 0.0F;
        }

        if (this.j > 1.0F) {
            this.j = 1.0F;
        }

        this.a++;
        this.g = this.f;
        float var3 = (this.h - this.f) * 0.4F;
        float var8 = 0.2F;
        if (var3 < -var8) {
            var3 = -var8;
        }

        if (var3 > var8) {
            var3 = var8;
        }

        this.i = this.i + (var3 - this.i) * 0.9F;
        this.f = this.f + this.i;
    }

    @Override
    public String b_() {
        return this.d() ? this.p : "container.enchant";
    }

    @Override
    public boolean d() {
        return this.p != null && this.p.length() > 0;
    }

    public void a(String var1) {
        this.p = var1;
    }

    @Override
    public fv c_() {
        return this.d() ? new gc(this.b_()) : new gd(this.b_());
    }

    @Override
    public aac a(zf var1) {
        return new aar(var1, this.b, this.c);
    }

    @Override
    public String m() {
        return "minecraft:enchanting_table";
    }
}

