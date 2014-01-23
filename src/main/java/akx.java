import java.util.Random;

public class akx extends akd {
    protected akx() {
        super(ayc.l);
        float var1 = 0.4F;
        this.a(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.8F, 0.5F + var1);
    }

    @Override
    protected boolean a(aju var1) {
        return var1 == ajz.m || var1 == ajz.ch || var1 == ajz.ce || var1 == ajz.d;
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return null;
    }

    @Override
    public void a(ahn var1, zh var2, cw var3, int var4) {
        if (!var1.C && var2.bG() != null && var2.bG().b() == adp.aZ) {
            var2.a(pg.C[aju.b(this)], 1);
            this.a(var1, var3, new ado(ajz.I, 1, var4));
        } else {
            super.a(var1, var2, var3, var4);
        }
    }
}

