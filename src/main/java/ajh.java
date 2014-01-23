import java.util.Random;

public class ajh extends aif {
    private static final ati aD = new ati();
    private static final atq aE = new atq(false);
    private static final atd aF = new atd(false, false);
    private static final atd aG = new atd(false, true);
    private static final asj aH = new asj(ajz.Y, 0);
    private int aI;

    public ajh(int var1, int var2) {
        super(var1);
        this.aI = var2;
        this.au.add(new aii(wu.class, 8, 4, 4));
        this.as.z = 10;
        if (var2 != 1 && var2 != 2) {
            this.as.B = 1;
            this.as.D = 1;
        } else {
            this.as.B = 7;
            this.as.C = 1;
            this.as.D = 3;
        }
    }

    @Override
    public asf a(Random var1) {
        if ((this.aI == 1 || this.aI == 2) && var1.nextInt(3) == 0) {
            return this.aI != 2 && var1.nextInt(13) != 0 ? aF : aG;
        } else {
            return var1.nextInt(3) == 0 ? aD : aE;
        }
    }

    @Override
    public asr b(Random var1) {
        return var1.nextInt(5) > 0 ? new ats(ajz.H, 2) : new ats(ajz.H, 1);
    }

    @Override
    public void a(ahn var1, Random var2, cw var3) {
        if (this.aI == 1 || this.aI == 2) {
            int var4 = var2.nextInt(3);

            for (int var5 = 0; var5 < var4; var5++) {
                int var6 = var2.nextInt(16) + 8;
                int var7 = var2.nextInt(16) + 8;
                cw var8 = var1.m(var3.a(var6, 0, var7));
                aH.a(var1, var2, var8);
            }
        }

        af.a(3);

        for (int var9 = 0; var9 < 7; var9++) {
            int var10 = var2.nextInt(16) + 8;
            int var11 = var2.nextInt(16) + 8;
            int var12 = var2.nextInt(var1.m(var3.a(var10, 0, var11)).o() + 32);
            af.a(var1, var2, var3.a(var10, var12, var11));
        }

        super.a(var1, var2, var3);
    }

    @Override
    public void a(ahn var1, Random var2, aju[] var3, byte[] var4, int var5, int var6, double var7) {
        if (this.aI == 1 || this.aI == 2) {
            this.aj = ajz.c;
            this.ak = 0;
            this.al = ajz.d;
            if (var7 > 1.75) {
                this.aj = ajz.d;
                this.ak = 1;
            } else if (var7 > -0.95) {
                this.aj = ajz.d;
                this.ak = 2;
            }
        }

        this.b(var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    protected aif k() {
        return this.az == aif.U.az
            ? new ajh(this.az + 128, 2).a(5858897, true).a("Mega Spruce Taiga").a(5159473).a(0.25F, 0.8F).a(new aig(this.an, this.ao))
            : super.k();
    }
}

