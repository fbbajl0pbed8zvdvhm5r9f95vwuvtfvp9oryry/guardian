import java.util.Random;

public class avn extends avm {
    private boolean e;

    public avn() {
    }

    public avn(Random var1, int var2, int var3) {
        super(var1, var2, 64, var3, 7, 5, 9);
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
        var1.a("Witch", this.e);
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
        this.e = var1.n("Witch");
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (!this.a(var1, var3, 0)) {
            return false;
        }

        this.a(var1, var3, 1, 1, 1, 5, 1, 7, ajz.f, 1, ajz.f, 1, false);
        this.a(var1, var3, 1, 4, 2, 5, 4, 7, ajz.f, 1, ajz.f, 1, false);
        this.a(var1, var3, 2, 1, 0, 4, 1, 0, ajz.f, 1, ajz.f, 1, false);
        this.a(var1, var3, 2, 2, 2, 3, 3, 2, ajz.f, 1, ajz.f, 1, false);
        this.a(var1, var3, 1, 2, 3, 1, 3, 6, ajz.f, 1, ajz.f, 1, false);
        this.a(var1, var3, 5, 2, 3, 5, 3, 6, ajz.f, 1, ajz.f, 1, false);
        this.a(var1, var3, 2, 2, 7, 4, 3, 7, ajz.f, 1, ajz.f, 1, false);
        this.a(var1, var3, 1, 0, 2, 1, 3, 2, ajz.r, ajz.r, false);
        this.a(var1, var3, 5, 0, 2, 5, 3, 2, ajz.r, ajz.r, false);
        this.a(var1, var3, 1, 0, 7, 1, 3, 7, ajz.r, ajz.r, false);
        this.a(var1, var3, 5, 0, 7, 5, 3, 7, ajz.r, ajz.r, false);
        this.a(var1, ajz.aJ, 0, 2, 3, 2, var3);
        this.a(var1, ajz.aJ, 0, 3, 3, 7, var3);
        this.a(var1, ajz.a, 0, 1, 3, 4, var3);
        this.a(var1, ajz.a, 0, 5, 3, 4, var3);
        this.a(var1, ajz.a, 0, 5, 3, 5, var3);
        this.a(var1, ajz.bL, 7, 1, 3, 5, var3);
        this.a(var1, ajz.ai, 0, 3, 2, 6, var3);
        this.a(var1, ajz.bp, 0, 4, 2, 6, var3);
        this.a(var1, ajz.aJ, 0, 1, 2, 1, var3);
        this.a(var1, ajz.aJ, 0, 5, 2, 1, var3);
        int var4 = this.a(ajz.ad, 3);
        int var5 = this.a(ajz.ad, 1);
        int var6 = this.a(ajz.ad, 0);
        int var7 = this.a(ajz.ad, 2);
        this.a(var1, var3, 0, 4, 1, 6, 4, 1, ajz.bF, var4, ajz.bF, var4, false);
        this.a(var1, var3, 0, 4, 2, 0, 4, 7, ajz.bF, var6, ajz.bF, var6, false);
        this.a(var1, var3, 6, 4, 2, 6, 4, 7, ajz.bF, var5, ajz.bF, var5, false);
        this.a(var1, var3, 0, 4, 8, 6, 4, 8, ajz.bF, var7, ajz.bF, var7, false);

        for (byte var8 = 2; var8 <= 7; var8 += 5) {
            for (byte var9 = 1; var9 <= 5; var9 += 4) {
                this.b(var1, ajz.r, 0, var9, -1, var8, var3);
            }
        }

        if (!this.e) {
            int var12 = this.a(2, 5);
            int var13 = this.a(2);
            int var10 = this.b(2, 5);
            if (var3.b(new cw(var12, var13, var10))) {
                this.e = true;
                yq var11 = new yq(var1);
                var11.b(var12 + 0.5, var13, var10 + 0.5, 0.0F, 0.0F);
                var11.a((su)null);
                var1.d(var11);
            }
        }

        return true;
    }
}

