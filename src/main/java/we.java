import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class we extends rr implements rs {
    private int br;
    private int bs;
    private zh bt;

    public we(ahn var1) {
        super(var1);
    }

    @Override
    protected void bs() {
        if (this.d() != 0) {
            this.br = 0;
        }

        super.bs();
    }

    @Override
    public void e() {
        super.e();
        if (this.d() != 0) {
            this.br = 0;
        }

        if (this.br > 0) {
            this.br--;
            String var1 = "heart";
            if (this.br % 10 == 0) {
                double var2 = this.Z.nextGaussian() * 0.02;
                double var4 = this.Z.nextGaussian() * 0.02;
                double var6 = this.Z.nextGaussian() * 0.02;
                this.o
                    .a(
                        var1,
                        this.s + this.Z.nextFloat() * this.M * 2.0F - this.M,
                        this.t + 0.5 + this.Z.nextFloat() * this.N,
                        this.u + this.Z.nextFloat() * this.M * 2.0F - this.M,
                        var2,
                        var4,
                        var6
                    );
            }
        } else {
            this.bs = 0;
        }
    }

    @Override
    protected void a(ru var1, float var2) {
        if (var1 instanceof zh) {
            if (var2 < 3.0F) {
                double var3 = var1.s - this.s;
                double var5 = var1.u - this.u;
                this.y = (float)(Math.atan2(var5, var3) * 180.0 / (float) Math.PI) - 90.0F;
                this.bp = true;
            }

            zh var7 = (zh)var1;
            if (var7.bG() == null || !this.d(var7.bG())) {
                this.bo = null;
            }
        } else if (var1 instanceof we) {
            we var8 = (we)var1;
            if (this.d() > 0 && var8.d() < 0) {
                if (var2 < 2.5) {
                    this.bp = true;
                }
            } else if (this.br > 0 && var8.br > 0) {
                if (var8.bo == null) {
                    var8.bo = this;
                }

                if (var8.bo == this && var2 < 3.5) {
                    var8.br++;
                    this.br++;
                    this.bs++;
                    if (this.bs % 4 == 0) {
                        this.o
                            .a(
                                "heart",
                                this.s + this.Z.nextFloat() * this.M * 2.0F - this.M,
                                this.t + 0.5 + this.Z.nextFloat() * this.N,
                                this.u + this.Z.nextFloat() * this.M * 2.0F - this.M,
                                0.0,
                                0.0,
                                0.0
                            );
                    }

                    if (this.bs == 60) {
                        this.b((we)var1);
                    }
                } else {
                    this.bs = 0;
                }
            } else {
                this.bs = 0;
                this.bo = null;
            }
        }
    }

    private void b(we var1) {
        rr var2 = this.a(var1);
        if (var2 != null) {
            if (this.bt == null && var1.ce() != null) {
                this.bt = var1.ce();
            }

            if (this.bt != null) {
                this.bt.a(pg.x);
                if (this instanceof wg) {
                    this.bt.a(ot.H);
                }
            }

            this.b(6000);
            var1.b(6000);
            this.br = 0;
            this.bs = 0;
            this.bo = null;
            var1.bo = null;
            var1.bs = 0;
            var1.br = 0;
            var2.b(-24000);
            var2.b(this.s, this.t, this.u, this.y, this.z);

            for (int var3 = 0; var3 < 7; var3++) {
                double var4 = this.Z.nextGaussian() * 0.02;
                double var6 = this.Z.nextGaussian() * 0.02;
                double var8 = this.Z.nextGaussian() * 0.02;
                this.o
                    .a(
                        "heart",
                        this.s + this.Z.nextFloat() * this.M * 2.0F - this.M,
                        this.t + 0.5 + this.Z.nextFloat() * this.N,
                        this.u + this.Z.nextFloat() * this.M * 2.0F - this.M,
                        var4,
                        var6,
                        var8
                    );
            }

            this.o.d(var2);
        }
    }

    @Override
    public boolean a(ri var1, float var2) {
        if (this.b(var1)) {
            return false;
        }

        this.bq = 60;
        if (!this.bn()) {
            te var3 = this.a(yk.d);
            if (var3.a(bm) == null) {
                var3.a(bn);
            }
        }

        this.bo = null;
        this.br = 0;
        return super.a(var1, var2);
    }

    @Override
    public float a(cw var1) {
        return this.o.c(var1.b()) == ajz.c ? 10.0F : this.o.o(var1) - 0.5F;
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("InLove", this.br);
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        this.br = var1.f("InLove");
    }

    @Override
    protected ru bS() {
        if (this.bq > 0) {
            return null;
        }

        float var1 = 8.0F;
        if (this.br > 0) {
            List var2 = this.o.a(this.getClass(), this.C.b(var1, var1, var1));

            for (int var3 = 0; var3 < var2.size(); var3++) {
                we var4 = (we)var2.get(var3);
                if (var4 != this && var4.br > 0) {
                    return var4;
                }
            }
        } else if (this.d() == 0) {
            List var5 = this.o.a(zh.class, this.C.b(var1, var1, var1));

            for (int var7 = 0; var7 < var5.size(); var7++) {
                zh var9 = (zh)var5.get(var7);
                if (var9.bG() != null && this.d(var9.bG())) {
                    return var9;
                }
            }
        } else if (this.d() > 0) {
            List var6 = this.o.a(this.getClass(), this.C.b(var1, var1, var1));

            for (int var8 = 0; var8 < var6.size(); var8++) {
                we var10 = (we)var6.get(var8);
                if (var10 != this && var10.d() < 0) {
                    return var10;
                }
            }
        }

        return null;
    }

    @Override
    public boolean bz() {
        int var1 = py.c(this.s);
        int var2 = py.c(this.C.b);
        int var3 = py.c(this.u);
        cw var4 = new cw(var1, var2, var3);
        return this.o.c(var4.b()) == ajz.c && this.o.k(var4) > 8 && super.bz();
    }

    @Override
    public int s() {
        return 120;
    }

    @Override
    protected boolean x() {
        return false;
    }

    @Override
    protected int e(zh var1) {
        return 1 + this.o.r.nextInt(3);
    }

    public boolean d(ado var1) {
        return var1 == null ? false : var1.b() == adp.O;
    }

    @Override
    public boolean a(zh var1) {
        ado var2 = var1.bm.j();
        if (var2 != null) {
            if (this.d(var2) && this.d() == 0 && this.br <= 0) {
                if (!var1.bE.d) {
                    var2.b--;
                    if (var2.b <= 0) {
                        var1.bm.a(var1.bm.c, null);
                    }
                }

                this.f(var1);
                return true;
            }

            if (this.g() && this.d(var2)) {
                this.a((int)(-this.d() / 20 * 0.1F), true);
                return true;
            }
        }

        return super.a(var1);
    }

    public void f(zh var1) {
        this.br = 600;
        this.bt = var1;
        this.bo = null;
        this.o.a(this, (byte)18);
    }

    public zh ce() {
        return this.bt;
    }

    public boolean cf() {
        return this.br > 0;
    }

    public void cg() {
        this.br = 0;
    }

    public boolean a(we var1) {
        if (var1 == this) {
            return false;
        } else {
            return var1.getClass() != this.getClass() ? false : this.cf() && var1.cf();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(byte var1) {
        if (var1 == 18) {
            for (int var2 = 0; var2 < 7; var2++) {
                double var3 = this.Z.nextGaussian() * 0.02;
                double var5 = this.Z.nextGaussian() * 0.02;
                double var7 = this.Z.nextGaussian() * 0.02;
                this.o
                    .a(
                        "heart",
                        this.s + this.Z.nextFloat() * this.M * 2.0F - this.M,
                        this.t + 0.5 + this.Z.nextFloat() * this.N,
                        this.u + this.Z.nextFloat() * this.M * 2.0F - this.M,
                        var3,
                        var5,
                        var7
                    );
            }
        } else {
            super.a(var1);
        }
    }
}

