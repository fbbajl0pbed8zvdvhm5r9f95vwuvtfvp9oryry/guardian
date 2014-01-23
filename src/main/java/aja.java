import java.util.Random;

public class aja extends aif {
    protected boolean aD;

    protected aja(int var1) {
        super(var1);
        this.a(0.8F, 0.4F);
        this.a(e);
        this.au.add(new aii(wh.class, 5, 2, 6));
        this.as.z = -999;
        this.as.A = 4;
        this.as.B = 10;
    }

    @Override
    public String a(Random var1, cw var2) {
        double var3 = ae.a(var2.n() / 200.0, var2.p() / 200.0);
        if (var3 < -0.8) {
            int var6 = var1.nextInt(4);
            return alt.a[4 + var6];
        }

        if (var1.nextInt(3) > 0) {
            int var5 = var1.nextInt(3);
            if (var5 == 0) {
                return alt.a[0];
            } else {
                return var5 == 1 ? alt.a[3] : alt.a[8];
            }
        } else {
            return alt.b[0];
        }
    }

    @Override
    public void a(ahn var1, Random var2, cw var3) {
        double var4 = ae.a((var3.n() + 8) / 200.0, (var3.p() + 8) / 200.0);
        if (var4 < -0.8) {
            this.as.A = 15;
            this.as.B = 5;
        } else {
            this.as.A = 4;
            this.as.B = 10;
            af.a(2);

            for (int var6 = 0; var6 < 7; var6++) {
                int var7 = var2.nextInt(16) + 8;
                int var8 = var2.nextInt(16) + 8;
                int var9 = var2.nextInt(var1.m(var3.a(var7, 0, var8)).o() + 32);
                af.a(var1, var2, var3.a(var7, var9, var8));
            }
        }

        if (this.aD) {
            af.a(0);

            for (int var10 = 0; var10 < 10; var10++) {
                int var11 = var2.nextInt(16) + 8;
                int var12 = var2.nextInt(16) + 8;
                int var13 = var2.nextInt(var1.m(var3.a(var11, 0, var12)).o() + 32);
                af.a(var1, var2, var3.a(var11, var13, var12));
            }
        }

        super.a(var1, var2, var3);
    }

    @Override
    protected aif k() {
        aja var1 = new aja(this.az + 128);
        var1.a("Sunflower Plains");
        var1.aD = true;
        var1.b(9286496);
        var1.ai = 14273354;
        return var1;
    }
}

