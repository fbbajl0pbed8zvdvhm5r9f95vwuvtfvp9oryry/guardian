import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class bim extends bid {
    public bim(bik var1) {
        super(bik.f(var1), var1.l, var1.m, 32, var1.m - 64, 36);
        this.a = var1;
    }

    @Override
    protected int a() {
        return bik.c(this.a).size() + 1;
    }

    @Override
    protected void a(int var1, boolean var2) {
        if (var1 < bik.c(this.a).size()) {
            car var3 = (car)bik.c(this.a).get(var1);
            bik.b(this.a, var3.a);
            bik.g(this.a).l = !var3.d.equals(cas.c.name());
            bik.h(this.a).l = !var3.d.equals(cas.c.name());
            if (!this.a(var3)) {
                bik.g(this.a).l = false;
            } else {
                bik.h(this.a).l = false;
            }

            bik.i(this.a).l = var3.d.equals(cas.b.name()) && !var3.h;
            if (var2 && bik.i(this.a).l) {
                bik.c(this.a, bik.a(this.a));
            }
        }
    }

    @Override
    protected boolean a(int var1) {
        return var1 == bik.d(this.a, bik.a(this.a));
    }

    @Override
    protected boolean b(int var1) {
        try {
            return var1 >= 0 && var1 < bik.c(this.a).size() && ((car)bik.c(this.a).get(var1)).e.toLowerCase().equals(bik.j(this.a).M().c());
        } catch (Exception var3) {
            return false;
        }
    }

    @Override
    protected int b() {
        return this.a() * 36;
    }

    @Override
    protected void c() {
        this.a.s_();
    }

    @Override
    protected void a(int var1, int var2, int var3, int var4, bpw var5) {
        if (var1 < bik.c(this.a).size()) {
            this.a(var1, var2, var3);
        }
    }

    private void a(int var1, int var2, int var3) {
        car var4 = (car)bik.c(this.a).get(var1);
        if (var4.a(bby.K())) {
            var4.o = bby.K();
            bik.r().submit(new bin(this, var4));
        }

        int var5 = -1;
        if (this.a(var4)) {
            var5 = -8388737;
        }

        this.a.b(bik.k(this.a), var4.b(), var2 + 2, var3 + 1, var5);
        short var6 = 207;
        byte var7 = 1;
        if (var4.h) {
            bik.a(this.a, var2 + var6, var3 + var7, this.e, this.f);
        } else if (var4.d.equals(cas.a.name())) {
            bik.b(this.a, var2 + var6, var3 + var7, this.e, this.f);
        } else if (this.a(var4) && var4.k < 7) {
            this.a(var2 - 14, var3, var4);
            bik.a(this.a, var2 + var6, var3 + var7, this.e, this.f, var4.k);
        } else if (var4.d.equals(cas.b.name())) {
            bik.c(this.a, var2 + var6, var3 + var7, this.e, this.f);
            this.a(var2 - 14, var3, var4);
        } else if (var4.d.equals(cas.c.name())) {
            bik.d(this.a, var2 + var6, var3 + var7, this.e, this.f);
        }

        this.a.b(bik.l(this.a), var4.n, var2 + 200 - bik.m(this.a).a(var4.n), var3 + 1, 8421504);
        this.a.b(bik.n(this.a), var4.a(), var2 + 2, var3 + 12, 7105644);
        this.a.b(bik.o(this.a), var4.e, var2 + 2, var3 + 12 + 11, 5000268);
        bwp var8 = bov.c(var4.e);
        bov.a(var8, var4.e);
        bik.p(this.a).P().a(var8);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        bde.a(var2 - 36, var3, 8.0F, 8.0F, 8, 8, 32, 32, 64.0F, 64.0F);
    }

    private void a(int var1, int var2, car var3) {
        if (var3.g != null) {
            if (var3.m != null) {
                this.a.b(bik.q(this.a), var3.m, var1 + 215 - bik.r(this.a).a(var3.m), var2 + 1, 8421504);
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            bik.s(this.a).P().a(bde.d);
        }
    }

    private boolean a(car var1) {
        return var1.e.equals(bik.t(this.a).M().c());
    }
}

