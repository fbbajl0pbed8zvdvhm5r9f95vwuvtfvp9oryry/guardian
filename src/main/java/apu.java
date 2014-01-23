import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class apu extends aqi implements qq {
    private ado[] m = new ado[27];
    public boolean a;
    public apu f;
    public apu g;
    public apu h;
    public apu i;
    public float j;
    public float k;
    public int l;
    private int n;
    private int o;
    private String p;

    public apu() {
        this.o = -1;
    }

    @Environment(EnvType.CLIENT)
    public apu(int var1) {
        this.o = var1;
    }

    @Override
    public int k_() {
        return 27;
    }

    @Override
    public ado a(int var1) {
        return this.m[var1];
    }

    @Override
    public ado a(int var1, int var2) {
        if (this.m[var1] != null) {
            if (this.m[var1].b <= var2) {
                ado var4 = this.m[var1];
                this.m[var1] = null;
                this.f();
                return var4;
            }

            ado var3 = this.m[var1].a(var2);
            if (this.m[var1].b == 0) {
                this.m[var1] = null;
            }

            this.f();
            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ado b(int var1) {
        if (this.m[var1] != null) {
            ado var2 = this.m[var1];
            this.m[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void a(int var1, ado var2) {
        this.m[var1] = var2;
        if (var2 != null && var2.b > this.e()) {
            var2.b = this.e();
        }

        this.f();
    }

    @Override
    public String b_() {
        return this.d() ? this.p : "container.chest";
    }

    @Override
    public boolean d() {
        return this.p != null && this.p.length() > 0;
    }

    public void a(String var1) {
        this.p = var1;
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        ei var2 = var1.c("Items", 10);
        this.m = new ado[this.k_()];
        if (var1.b("CustomName", 8)) {
            this.p = var1.j("CustomName");
        }

        for (int var3 = 0; var3 < var2.c(); var3++) {
            ea var4 = var2.b(var3);
            int var5 = var4.d("Slot") & 255;
            if (var5 >= 0 && var5 < this.m.length) {
                this.m[var5] = ado.a(var4);
            }
        }
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        ei var2 = new ei();

        for (int var3 = 0; var3 < this.m.length; var3++) {
            if (this.m[var3] != null) {
                ea var4 = new ea();
                var4.a("Slot", (byte)var3);
                this.m[var3].b(var4);
                var2.a(var4);
            }
        }

        var1.a("Items", var2);
        if (this.d()) {
            var1.a("CustomName", this.p);
        }
    }

    @Override
    public int e() {
        return 64;
    }

    @Override
    public boolean a(zh var1) {
        return this.b.r(this.c) != this ? false : !(var1.e(this.c.n() + 0.5, this.c.o() + 0.5, this.c.p() + 0.5) > 64.0);
    }

    @Override
    public void B() {
        super.B();
        this.a = false;
    }

    private void a(apu var1, de var2) {
        if (var1.y()) {
            this.a = false;
        } else if (this.a) {
            switch (var2) {
                case c:
                    if (this.f != var1) {
                        this.a = false;
                    }
                    break;
                case d:
                    if (this.i != var1) {
                        this.a = false;
                    }
                    break;
                case f:
                    if (this.g != var1) {
                        this.a = false;
                    }
                    break;
                case e:
                    if (this.h != var1) {
                        this.a = false;
                    }
            }
        }
    }

    public void o() {
        if (!this.a) {
            this.a = true;
            this.f = null;
            this.g = null;
            this.h = null;
            this.i = null;
            if (this.b(this.c.e())) {
                this.h = (apu)this.b.r(this.c.e());
            }

            if (this.b(this.c.f())) {
                this.g = (apu)this.b.r(this.c.f());
            }

            if (this.b(this.c.c())) {
                this.f = (apu)this.b.r(this.c.c());
            }

            if (this.b(this.c.d())) {
                this.i = (apu)this.b.r(this.c.d());
            }

            if (this.f != null) {
                this.f.a(this, de.d);
            }

            if (this.i != null) {
                this.i.a(this, de.c);
            }

            if (this.g != null) {
                this.g.a(this, de.e);
            }

            if (this.h != null) {
                this.h.a(this, de.f);
            }
        }
    }

    private boolean b(cw var1) {
        aju var2 = this.b.c(var1);
        return var2 instanceof akk && ((akk)var2).a == this.p();
    }

    @Override
    public void n() {
        super.n();
        this.o();
        int var1 = this.c.n();
        int var2 = this.c.o();
        int var3 = this.c.p();
        this.n++;
        if (!this.b.C && this.l != 0 && (this.n + var1 + var2 + var3) % 200 == 0) {
            this.l = 0;
            float var4 = 5.0F;

            for (zh var7 : this.b.a(zh.class, new bbd(var1 - var4, var2 - var4, var3 - var4, var1 + 1 + var4, var2 + 1 + var4, var3 + 1 + var4))) {
                if (var7.bo instanceof aan) {
                    qq var8 = ((aan)var7.bo).e();
                    if (var8 == this || var8 instanceof qp && ((qp)var8).a(this)) {
                        this.l++;
                    }
                }
            }
        }

        this.k = this.j;
        float var11 = 0.1F;
        if (this.l > 0 && this.j == 0.0F && this.f == null && this.h == null) {
            double var12 = var1 + 0.5;
            double var15 = var3 + 0.5;
            if (this.i != null) {
                var15 += 0.5;
            }

            if (this.g != null) {
                var12 += 0.5;
            }

            this.b.a(var12, var2 + 0.5, var15, "random.chestopen", 0.5F, this.b.r.nextFloat() * 0.1F + 0.9F);
        }

        if (this.l == 0 && this.j > 0.0F || this.l > 0 && this.j < 1.0F) {
            float var13 = this.j;
            if (this.l > 0) {
                this.j += var11;
            } else {
                this.j -= var11;
            }

            if (this.j > 1.0F) {
                this.j = 1.0F;
            }

            float var14 = 0.5F;
            if (this.j < var14 && var13 >= var14 && this.f == null && this.h == null) {
                double var16 = var1 + 0.5;
                double var9 = var3 + 0.5;
                if (this.i != null) {
                    var9 += 0.5;
                }

                if (this.g != null) {
                    var16 += 0.5;
                }

                this.b.a(var16, var2 + 0.5, var9, "random.chestclosed", 0.5F, this.b.r.nextFloat() * 0.1F + 0.9F);
            }

            if (this.j < 0.0F) {
                this.j = 0.0F;
            }
        }
    }

    @Override
    public boolean d(int var1, int var2) {
        if (var1 == 1) {
            this.l = var2;
            return true;
        } else {
            return super.d(var1, var2);
        }
    }

    @Override
    public void g() {
        if (this.l < 0) {
            this.l = 0;
        }

        this.l++;
        this.b.c(this.c, this.x(), 1, this.l);
        this.b.d(this.c, this.x());
        this.b.d(this.c.b(), this.x());
    }

    @Override
    public void l_() {
        if (this.x() instanceof akk) {
            this.l--;
            this.b.c(this.c, this.x(), 1, this.l);
            this.b.d(this.c, this.x());
            this.b.d(this.c.b(), this.x());
        }
    }

    @Override
    public boolean b(int var1, ado var2) {
        return true;
    }

    @Override
    public void z() {
        super.z();
        this.B();
        this.o();
    }

    public int p() {
        if (this.o == -1) {
            if (this.b == null || !(this.x() instanceof akk)) {
                return 0;
            }

            this.o = ((akk)this.x()).a;
        }

        return this.o;
    }

    @Override
    public String m() {
        return "minecraft:chest";
    }

    @Override
    public aac a(zf var1) {
        return new aan(var1, this);
    }

    @Override
    public int a_(int var1) {
        return 0;
    }

    @Override
    public void b(int var1, int var2) {
    }

    @Override
    public int i() {
        return 0;
    }
}

