import java.util.Random;

public class ajd extends aif {
    private static final atn aD = new atn(false);

    protected ajd(int var1) {
        super(var1);
        this.au.add(new aii(wh.class, 1, 2, 6));
        this.as.z = 1;
        this.as.A = 4;
        this.as.B = 20;
    }

    @Override
    public asf a(Random var1) {
        return var1.nextInt(5) > 0 ? aD : this.aA;
    }

    @Override
    protected aif k() {
        aje var1 = new aje(this.az + 128, this);
        var1.ap = (this.ap + 1.0F) * 0.5F;
        var1.an = this.an * 0.5F + 0.3F;
        var1.ao = this.ao * 0.5F + 1.2F;
        return var1;
    }

    @Override
    public void a(ahn var1, Random var2, cw var3) {
        af.a(2);

        for (int var4 = 0; var4 < 7; var4++) {
            int var5 = var2.nextInt(16) + 8;
            int var6 = var2.nextInt(16) + 8;
            int var7 = var2.nextInt(var1.m(var3.a(var5, 0, var6)).o() + 32);
            af.a(var1, var2, var3.a(var5, var7, var6));
        }

        super.a(var1, var2, var3);
    }
}

