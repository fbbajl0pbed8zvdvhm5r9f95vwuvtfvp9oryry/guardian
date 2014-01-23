import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aiq extends aif {
    private int aG;
    protected static final asi aD = new asi(false, true);
    protected static final asi aE = new asi(false, false);
    protected static final atl aF = new atl(false);

    public aiq(int var1, int var2) {
        super(var1);
        this.aG = var2;
        this.as.z = 10;
        this.as.B = 2;
        if (this.aG == 1) {
            this.as.z = 6;
            this.as.A = 100;
            this.as.B = 1;
        }

        this.a(5159473);
        this.a(0.7F, 0.8F);
        if (this.aG == 2) {
            this.ai = 353825;
            this.ah = 3175492;
            this.a(0.6F, 0.6F);
        }

        if (this.aG == 0) {
            this.au.add(new aii(wu.class, 5, 4, 4));
        }

        if (this.aG == 3) {
            this.as.z = -999;
        }
    }

    @Override
    protected aif a(int var1, boolean var2) {
        if (this.aG == 2) {
            this.ai = 353825;
            this.ah = var1;
            if (var2) {
                this.ai = (this.ai & 16711422) >> 1;
            }

            return this;
        } else {
            return super.a(var1, var2);
        }
    }

    @Override
    public asf a(Random var1) {
        if (this.aG == 3 && var1.nextInt(3) > 0) {
            return aF;
        } else {
            return this.aG != 2 && var1.nextInt(5) != 0 ? this.aA : aE;
        }
    }

    @Override
    public String a(Random var1, cw var2) {
        if (this.aG == 1) {
            double var3 = py.a((1.0 + ae.a(var2.n() / 48.0, var2.p() / 48.0)) / 2.0, 0.0, 0.9999);
            int var5 = (int)(var3 * alt.a.length);
            if (var5 == 1) {
                var5 = 0;
            }

            return alt.a[var5];
        } else {
            return super.a(var1, var2);
        }
    }

    @Override
    public void a(ahn var1, Random var2, cw var3) {
        if (this.aG == 3) {
            for (int var4 = 0; var4 < 4; var4++) {
                for (int var5 = 0; var5 < 4; var5++) {
                    int var6 = var4 * 4 + 1 + 8 + var2.nextInt(3);
                    int var7 = var5 * 4 + 1 + 8 + var2.nextInt(3);
                    cw var8 = var1.m(var3.a(var6, 0, var7));
                    if (var2.nextInt(20) == 0) {
                        asx var9 = new asx();
                        var9.a(var1, var2, var8);
                    } else {
                        asf var16 = this.a(var2);
                        var16.e();
                        if (var16.a(var1, var2, var8)) {
                            var16.b(var1, var2, var8);
                        }
                    }
                }
            }
        }

        int var11 = var2.nextInt(5) - 3;
        if (this.aG == 1) {
            var11 += 2;
        }

        for (int var12 = 0; var12 < var11; var12++) {
            int var13 = var2.nextInt(3);
            if (var13 == 0) {
                af.a(1);
            } else if (var13 == 1) {
                af.a(4);
            } else if (var13 == 2) {
                af.a(5);
            }

            for (int var14 = 0; var14 < 5; var14++) {
                int var15 = var2.nextInt(16) + 8;
                int var17 = var2.nextInt(16) + 8;
                int var10 = var2.nextInt(var1.m(var3.a(var15, 0, var17)).o() + 32);
                if (af.a(var1, var2, new cw(var15, var10, var17))) {
                    break;
                }
            }
        }

        super.a(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int b(cw var1) {
        int var2 = super.b(var1);
        return this.aG == 3 ? (var2 & 16711422) + 2634762 >> 1 : var2;
    }

    @Override
    protected aif k() {
        if (this.az == aif.s.az) {
            aiq var1 = new aiq(this.az + 128, 1);
            var1.a(new aig(this.an, this.ao + 0.2F));
            var1.a("Flower Forest");
            var1.a(6976549, true);
            var1.a(8233509);
            return var1;
        } else {
            return this.az != aif.P.az && this.az != aif.Q.az ? new ais(this, this.az + 128, this) : new air(this, this.az + 128, this);
        }
    }
}

