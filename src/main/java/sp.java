import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class sp extends so {
    private float e = 1.0F;

    public sp(ahn var1) {
        super(var1);
    }

    public sp(ahn var1, int var2, int var3, int var4, int var5) {
        super(var1, var2, var3, var4);
        this.a(de.b(var5));
    }

    @Override
    protected void c() {
        this.C().a(2, 5);
        this.C().a(3, Byte.valueOf((byte)0));
    }

    @Override
    public boolean a(ri var1, float var2) {
        if (this.b(var1)) {
            return false;
        }

        if (this.i() != null) {
            if (!this.o.C) {
                this.a(var1.j(), false);
                this.a((ado)null);
            }

            return true;
        } else {
            return super.a(var1, var2);
        }
    }

    @Override
    public int f() {
        return 9;
    }

    @Override
    public int g() {
        return 9;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean a(double var1) {
        double var3 = 16.0;
        var3 *= 64.0 * this.j;
        return var1 < var3 * var3;
    }

    @Override
    public void b(ru var1) {
        this.a(var1, true);
    }

    public void a(ru var1, boolean var2) {
        ado var3 = this.i();
        if (var1 instanceof zh) {
            zh var4 = (zh)var1;
            if (var4.bE.d) {
                this.b(var3);
                return;
            }
        }

        if (var2) {
            this.a(new ado(adp.bD), 0.0F);
        }

        if (var3 != null && this.Z.nextFloat() < this.e) {
            var3 = var3.m();
            this.b(var3);
            this.a(var3, 0.0F);
        }
    }

    private void b(ado var1) {
        if (var1 != null) {
            if (var1.b() == adp.aY) {
                azr var2 = ((ads)var1.b()).a(var1, this.o);
                var2.g.remove("frame-" + this.A());
            }

            var1.a((sp)null);
        }
    }

    public ado i() {
        return this.C().f(2);
    }

    public void a(ado var1) {
        if (var1 != null) {
            var1 = var1.m();
            var1.b = 1;
            var1.a(this);
        }

        this.C().b(2, var1);
        this.C().h(2);
        this.o.f(new cw(this.b, this.c, this.d), ajz.a);
    }

    public int j() {
        return this.C().a(3);
    }

    public void a(int var1) {
        this.C().b(3, (byte)(var1 % 8));
        this.o.f(new cw(this.b, this.c, this.d), ajz.a);
    }

    @Override
    public void b(ea var1) {
        if (this.i() != null) {
            var1.a("Item", this.i().b(new ea()));
            var1.a("ItemRotation", (byte)this.j());
            var1.a("ItemDropChance", this.e);
        }

        super.b(var1);
    }

    @Override
    public void a(ea var1) {
        ea var2 = var1.m("Item");
        if (var2 != null && !var2.d()) {
            this.a(ado.a(var2));
            this.a(var1.d("ItemRotation"));
            if (var1.b("ItemDropChance", 99)) {
                this.e = var1.h("ItemDropChance");
            }
        }

        super.a(var1);
    }

    @Override
    public boolean c(zh var1) {
        if (this.i() == null) {
            ado var2 = var1.bh();
            if (var2 != null && !this.o.C) {
                this.a(var2);
                if (!var1.bE.d && --var2.b <= 0) {
                    var1.bm.a(var1.bm.c, null);
                }
            }
        } else if (!this.o.C) {
            this.a(this.j() + 1);
        }

        return true;
    }

    public int l() {
        return this.i() == null ? 0 : this.j() % 8 + 1;
    }
}

