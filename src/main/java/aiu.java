import java.util.Random;

public class aiu extends aif {
    private boolean aD;
    private asz aE = new asz();
    private asy aF = new asy(4);

    public aiu(int var1, boolean var2) {
        super(var1);
        this.aD = var2;
        if (var2) {
            this.aj = ajz.aE;
        }

        this.au.clear();
    }

    @Override
    public void a(ahn var1, Random var2, cw var3) {
        if (this.aD) {
            for (int var4 = 0; var4 < 3; var4++) {
                int var5 = var2.nextInt(16) + 8;
                int var6 = var2.nextInt(16) + 8;
                this.aE.a(var1, var2, var1.m(var3.a(var5, 0, var6)));
            }

            for (int var7 = 0; var7 < 2; var7++) {
                int var8 = var2.nextInt(16) + 8;
                int var9 = var2.nextInt(16) + 8;
                this.aF.a(var1, var2, var1.m(var3.a(var8, 0, var9)));
            }
        }

        super.a(var1, var2, var3);
    }

    @Override
    public asf a(Random var1) {
        return new atq(false);
    }

    @Override
    protected aif k() {
        aif var1 = new aiu(this.az + 128, true).a(13828095, true).a(this.ag + " Spikes").c().a(0.0F, 0.5F).a(new aig(this.an + 0.1F, this.ao + 0.1F));
        var1.an = this.an + 0.3F;
        var1.ao = this.ao + 0.4F;
        return var1;
    }
}

