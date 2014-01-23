import java.util.Random;

public class aio extends aif {
    private asr aD = new ath(ajz.aU, 8);
    private atq aE = new atq(false);
    private int aF = 0;
    private int aG = 1;
    private int aH = 2;
    private int aI = this.aF;

    protected aio(int var1, boolean var2) {
        super(var1);
        if (var2) {
            this.as.z = 3;
            this.aI = this.aG;
        }
    }

    @Override
    public asf a(Random var1) {
        return var1.nextInt(3) > 0 ? this.aE : super.a(var1);
    }

    @Override
    public void a(ahn var1, Random var2, cw var3) {
        super.a(var1, var2, var3);
        int var4 = 3 + var2.nextInt(6);

        for (int var5 = 0; var5 < var4; var5++) {
            int var6 = var2.nextInt(16);
            int var7 = var2.nextInt(28) + 4;
            int var8 = var2.nextInt(16);
            cw var9 = var3.a(var6, var7, var8);
            if (var1.c(var9) == ajz.b) {
                var1.d(var9, ajz.bA, 0, 2);
            }
        }

        for (int var10 = 0; var10 < 7; var10++) {
            int var11 = var2.nextInt(16);
            int var12 = var2.nextInt(64);
            int var13 = var2.nextInt(16);
            this.aD.a(var1, var2, var3.a(var11, var12, var13));
        }
    }

    @Override
    public void a(ahn var1, Random var2, aju[] var3, byte[] var4, int var5, int var6, double var7) {
        this.aj = ajz.c;
        this.ak = 0;
        this.al = ajz.d;
        if ((var7 < -1.0 || var7 > 2.0) && this.aI == this.aH) {
            this.aj = ajz.n;
            this.al = ajz.n;
        } else if (var7 > 1.0 && this.aI != this.aG) {
            this.aj = ajz.b;
            this.al = ajz.b;
        }

        this.b(var1, var2, var3, var4, var5, var6, var7);
    }

    private aio b(aif var1) {
        this.aI = this.aH;
        this.a(var1.ah, true);
        this.a(var1.ag + " M");
        this.a(new aig(var1.an, var1.ao));
        this.a(var1.ap, var1.aq);
        return this;
    }

    @Override
    protected aif k() {
        return new aio(this.az + 128, false).b(this);
    }
}

