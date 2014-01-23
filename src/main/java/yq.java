import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class yq extends yh implements yj {
    private static final UUID a = UUID.fromString("5CD17E52-A79A-43D3-A529-90FDE04B181E");
    private static final tf b = new tf(a, "Drinking speed penalty", -0.25, 0).a(false);
    private static final adm[] br = new adm[]{adp.aO, adp.aT, adp.ax, adp.bp, adp.bo, adp.H, adp.y, adp.y};
    private int bs;

    public yq(ahn var1) {
        super(var1);
        this.e.a(1, new ub(this));
        this.e.a(2, new vb(this, 1.0, 60, 10.0F));
        this.e.a(2, new va(this, 1.0));
        this.e.a(3, new uk(this, zh.class, 8.0F));
        this.e.a(3, new uz(this));
        this.f.a(1, new vm(this, false));
        this.f.a(2, new vn(this, zh.class, 0, true));
    }

    @Override
    protected void c() {
        super.c();
        this.C().a(21, Byte.valueOf((byte)0));
    }

    @Override
    protected String v() {
        return "mob.witch.idle";
    }

    @Override
    protected String aV() {
        return "mob.witch.hurt";
    }

    @Override
    protected String aW() {
        return "mob.witch.death";
    }

    public void a(boolean var1) {
        this.C().b(21, Byte.valueOf((byte)(var1 ? 1 : 0)));
    }

    public boolean ca() {
        return this.C().a(21) == 1;
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.a).a(26.0);
        this.a(yk.d).a(0.25);
    }

    @Override
    public boolean bn() {
        return true;
    }

    @Override
    public void e() {
        if (!this.o.C) {
            if (this.ca()) {
                if (this.bs-- <= 0) {
                    this.a(false);
                    ado var5 = this.bh();
                    this.c(0, null);
                    if (var5 != null && var5.b() == adp.bn) {
                        List var6 = adp.bn.g(var5);
                        if (var6 != null) {
                            for (rq var4 : var6) {
                                this.c(new rq(var4));
                            }
                        }
                    }

                    this.a(yk.d).b(b);
                }
            } else {
                short var1 = -1;
                if (this.Z.nextFloat() < 0.15F && this.a(ayc.h) && !this.a(rp.o)) {
                    var1 = 8237;
                } else if (this.Z.nextFloat() < 0.15F && this.am() && !this.a(rp.n)) {
                    var1 = 16307;
                } else if (this.Z.nextFloat() < 0.05F && this.aU() < this.bb()) {
                    var1 = 16341;
                } else if (this.Z.nextFloat() < 0.25F && this.q() != null && !this.a(rp.c) && this.q().f(this) > 121.0) {
                    var1 = 16274;
                } else if (this.Z.nextFloat() < 0.25F && this.q() != null && !this.a(rp.c) && this.q().f(this) > 121.0) {
                    var1 = 16274;
                }

                if (var1 > -1) {
                    this.c(0, new ado(adp.bn, 1, var1));
                    this.bs = this.bh().n();
                    this.a(true);
                    te var2 = this.a(yk.d);
                    var2.b(b);
                    var2.a(b);
                }
            }

            if (this.Z.nextFloat() < 7.5E-4F) {
                this.o.a(this, (byte)15);
            }
        }

        super.e();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(byte var1) {
        if (var1 == 15) {
            for (int var2 = 0; var2 < this.Z.nextInt(35) + 10; var2++) {
                this.o
                    .a(
                        "witchMagic",
                        this.s + this.Z.nextGaussian() * 0.13F,
                        this.C.e + 0.5 + this.Z.nextGaussian() * 0.13F,
                        this.u + this.Z.nextGaussian() * 0.13F,
                        0.0,
                        0.0,
                        0.0
                    );
            }
        } else {
            super.a(var1);
        }
    }

    @Override
    protected float c(ri var1, float var2) {
        var2 = super.c(var1, var2);
        if (var1.j() == this) {
            var2 = 0.0F;
        }

        if (var1.s()) {
            var2 = (float)(var2 * 0.15);
        }

        return var2;
    }

    @Override
    protected void b(boolean var1, int var2) {
        int var3 = this.Z.nextInt(3) + 1;

        for (int var4 = 0; var4 < var3; var4++) {
            int var5 = this.Z.nextInt(3);
            adm var6 = br[this.Z.nextInt(br.length)];
            if (var2 > 0) {
                var5 += this.Z.nextInt(var2 + 1);
            }

            for (int var7 = 0; var7 < var5; var7++) {
                this.a(var6, 1);
            }
        }
    }

    @Override
    public void a(sr var1, float var2) {
        if (!this.ca()) {
            zy var3 = new zy(this.o, this, 32732);
            var3.z -= -20.0F;
            double var4 = var1.s + var1.v - this.s;
            double var6 = var1.t + var1.h() - 1.1F - this.t;
            double var8 = var1.u + var1.x - this.u;
            float var10 = py.a(var4 * var4 + var8 * var8);
            if (var10 >= 8.0F && !var1.a(rp.d)) {
                var3.a(32698);
            } else if (var1.aU() >= 8.0F && !var1.a(rp.u)) {
                var3.a(32660);
            } else if (var10 <= 3.0F && !var1.a(rp.t) && this.Z.nextFloat() < 0.25F) {
                var3.a(32696);
            }

            var3.c(var4, var6 + var10 * 0.2F, var8, 0.75F, 8.0F);
            this.o.d(var3);
        }
    }
}

