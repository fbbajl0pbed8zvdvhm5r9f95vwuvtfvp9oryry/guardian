import java.util.List;
import java.util.Random;

public class axf extends axm {
    private boolean a;

    public axf() {
    }

    public axf(axj var1, int var2, Random var3, atz var4, de var5) {
        super(var1, var2);
        this.g = var5;
        this.f = var4;
        this.a = var3.nextBoolean();
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
        var1.a("Terrace", this.a);
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
        this.a = var1.n("Terrace");
    }

    public static axf a(axj var0, List var1, Random var2, int var3, int var4, int var5, de var6, int var7) {
        atz var8 = atz.a(var3, var4, var5, 0, 0, 0, 5, 6, 5, var6);
        return awr.a(var1, var8) != null ? null : new axf(var0, var7, var2, var8, var6);
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (this.k < 0) {
            this.k = this.b(var1, var3);
            if (this.k < 0) {
                return true;
            }

            this.f.a(0, this.k - this.f.e + 6 - 1, 0);
        }

        this.a(var1, var3, 0, 0, 0, 4, 0, 4, ajz.e, ajz.e, false);
        this.a(var1, var3, 0, 4, 0, 4, 4, 4, ajz.r, ajz.r, false);
        this.a(var1, var3, 1, 4, 1, 3, 4, 3, ajz.f, ajz.f, false);
        this.a(var1, ajz.e, 0, 0, 1, 0, var3);
        this.a(var1, ajz.e, 0, 0, 2, 0, var3);
        this.a(var1, ajz.e, 0, 0, 3, 0, var3);
        this.a(var1, ajz.e, 0, 4, 1, 0, var3);
        this.a(var1, ajz.e, 0, 4, 2, 0, var3);
        this.a(var1, ajz.e, 0, 4, 3, 0, var3);
        this.a(var1, ajz.e, 0, 0, 1, 4, var3);
        this.a(var1, ajz.e, 0, 0, 2, 4, var3);
        this.a(var1, ajz.e, 0, 0, 3, 4, var3);
        this.a(var1, ajz.e, 0, 4, 1, 4, var3);
        this.a(var1, ajz.e, 0, 4, 2, 4, var3);
        this.a(var1, ajz.e, 0, 4, 3, 4, var3);
        this.a(var1, var3, 0, 1, 1, 0, 3, 3, ajz.f, ajz.f, false);
        this.a(var1, var3, 4, 1, 1, 4, 3, 3, ajz.f, ajz.f, false);
        this.a(var1, var3, 1, 1, 4, 3, 3, 4, ajz.f, ajz.f, false);
        this.a(var1, ajz.aZ, 0, 0, 2, 2, var3);
        this.a(var1, ajz.aZ, 0, 2, 2, 4, var3);
        this.a(var1, ajz.aZ, 0, 4, 2, 2, var3);
        this.a(var1, ajz.f, 0, 1, 1, 0, var3);
        this.a(var1, ajz.f, 0, 1, 2, 0, var3);
        this.a(var1, ajz.f, 0, 1, 3, 0, var3);
        this.a(var1, ajz.f, 0, 2, 3, 0, var3);
        this.a(var1, ajz.f, 0, 3, 3, 0, var3);
        this.a(var1, ajz.f, 0, 3, 2, 0, var3);
        this.a(var1, ajz.f, 0, 3, 1, 0, var3);
        if (this.a(var1, 2, 0, -1, var3).o() == ayc.a && this.a(var1, 2, -1, -1, var3).o() != ayc.a) {
            this.a(var1, ajz.ar, this.a(ajz.ar, 3), 2, 0, -1, var3);
        }

        this.a(var1, var3, 1, 1, 1, 3, 3, 3, ajz.a, ajz.a, false);
        if (this.a) {
            this.a(var1, ajz.aJ, 0, 0, 5, 0, var3);
            this.a(var1, ajz.aJ, 0, 1, 5, 0, var3);
            this.a(var1, ajz.aJ, 0, 2, 5, 0, var3);
            this.a(var1, ajz.aJ, 0, 3, 5, 0, var3);
            this.a(var1, ajz.aJ, 0, 4, 5, 0, var3);
            this.a(var1, ajz.aJ, 0, 0, 5, 4, var3);
            this.a(var1, ajz.aJ, 0, 1, 5, 4, var3);
            this.a(var1, ajz.aJ, 0, 2, 5, 4, var3);
            this.a(var1, ajz.aJ, 0, 3, 5, 4, var3);
            this.a(var1, ajz.aJ, 0, 4, 5, 4, var3);
            this.a(var1, ajz.aJ, 0, 4, 5, 1, var3);
            this.a(var1, ajz.aJ, 0, 4, 5, 2, var3);
            this.a(var1, ajz.aJ, 0, 4, 5, 3, var3);
            this.a(var1, ajz.aJ, 0, 0, 5, 1, var3);
            this.a(var1, ajz.aJ, 0, 0, 5, 2, var3);
            this.a(var1, ajz.aJ, 0, 0, 5, 3, var3);
        }

        if (this.a) {
            int var4 = this.a(ajz.ap, 3);
            this.a(var1, ajz.ap, var4, 3, 1, 3, var3);
            this.a(var1, ajz.ap, var4, 3, 2, 3, var3);
            this.a(var1, ajz.ap, var4, 3, 3, 3, var3);
            this.a(var1, ajz.ap, var4, 3, 4, 3, var3);
        }

        this.a(var1, ajz.aa, 0, 2, 3, 1, var3);

        for (int var6 = 0; var6 < 5; var6++) {
            for (int var5 = 0; var5 < 5; var5++) {
                this.b(var1, var5, 6, var6, var3);
                this.b(var1, ajz.e, 0, var5, -1, var6, var3);
            }
        }

        this.a(var1, var3, 1, 1, 2, 1);
        return true;
    }
}

