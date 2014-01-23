import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class xy extends yh {
    private float a = 0.5F;
    private int b;
    private int br;

    public xy(ahn var1) {
        super(var1);
        this.ae = true;
        this.d = 10;
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.e).a(6.0);
    }

    @Override
    protected void c() {
        super.c();
        this.af.a(16, new Byte((byte)0));
    }

    @Override
    protected String v() {
        return "mob.blaze.breathe";
    }

    @Override
    protected String aV() {
        return "mob.blaze.hit";
    }

    @Override
    protected String aW() {
        return "mob.blaze.death";
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int b(float var1) {
        return 15728880;
    }

    @Override
    public float c(float var1) {
        return 1.0F;
    }

    @Override
    public void e() {
        if (!this.o.C) {
            if (this.O()) {
                this.a(ri.e, 1.0F);
            }

            this.b--;
            if (this.b <= 0) {
                this.b = 100;
                this.a = 0.5F + (float)this.Z.nextGaussian() * 3.0F;
            }

            if (this.bU() != null && this.bU().t + this.bU().h() > this.t + this.h() + this.a) {
                this.w = this.w + (0.3F - this.w) * 0.3F;
            }
        }

        if (this.Z.nextInt(24) == 0) {
            this.o.a(this.s + 0.5, this.t + 0.5, this.u + 0.5, "fire.fire", 1.0F + this.Z.nextFloat(), this.Z.nextFloat() * 0.7F + 0.3F);
        }

        if (!this.D && this.w < 0.0) {
            this.w *= 0.6;
        }

        for (int var1 = 0; var1 < 2; var1++) {
            this.o
                .a(
                    "largesmoke",
                    this.s + (this.Z.nextDouble() - 0.5) * this.M,
                    this.t + this.Z.nextDouble() * this.N,
                    this.u + (this.Z.nextDouble() - 0.5) * this.M,
                    0.0,
                    0.0,
                    0.0
                );
        }

        super.e();
    }

    @Override
    protected void a(ru var1, float var2) {
        if (this.aB <= 0 && var2 < 2.0F && var1.C.e > this.C.b && var1.C.b < this.C.e) {
            this.aB = 20;
            this.o(var1);
        } else if (var2 < 30.0F) {
            double var3 = var1.s - this.s;
            double var5 = var1.C.b + var1.N / 2.0F - (this.t + this.N / 2.0F);
            double var7 = var1.u - this.u;
            if (this.aB == 0) {
                this.br++;
                if (this.br == 1) {
                    this.aB = 60;
                    this.a(true);
                } else if (this.br <= 4) {
                    this.aB = 6;
                } else {
                    this.aB = 100;
                    this.br = 0;
                    this.a(false);
                }

                if (this.br > 1) {
                    float var9 = py.c(var2) * 0.5F;
                    this.o.a(null, 1009, new cw((int)this.s, (int)this.t, (int)this.u), 0);

                    for (int var10 = 0; var10 < 1; var10++) {
                        zs var11 = new zs(this.o, this, var3 + this.Z.nextGaussian() * var9, var5, var7 + this.Z.nextGaussian() * var9);
                        var11.t = this.t + this.N / 2.0F + 0.5;
                        this.o.d(var11);
                    }
                }
            }

            this.y = (float)(Math.atan2(var7, var3) * 180.0 / (float) Math.PI) - 90.0F;
            this.bp = true;
        }
    }

    @Override
    public void e(float var1, float var2) {
    }

    @Override
    protected adm w() {
        return adp.bj;
    }

    @Override
    public boolean am() {
        return this.ca();
    }

    @Override
    protected void b(boolean var1, int var2) {
        if (var1) {
            int var3 = this.Z.nextInt(2 + var2);

            for (int var4 = 0; var4 < var3; var4++) {
                this.a(adp.bj, 1);
            }
        }
    }

    public boolean ca() {
        return (this.af.a(16) & 1) != 0;
    }

    public void a(boolean var1) {
        byte var2 = this.af.a(16);
        if (var1) {
            var2 = (byte)(var2 | 1);
        } else {
            var2 = (byte)(var2 & -2);
        }

        this.af.b(16, var2);
    }

    @Override
    protected boolean j_() {
        return true;
    }
}

