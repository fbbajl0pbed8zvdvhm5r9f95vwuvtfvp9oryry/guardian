import java.util.List;
import java.util.Random;

public class awf extends awj {
    private boolean a;

    public awf() {
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public awf(int var1, Random var2, int var3, int var4) {
        super(var1);
        this.a = true;
        this.g = de.b(var2.nextInt(4));
        this.d = awk.a;
        switch (this.g) {
            case c:
            case d:
                this.f = new atz(var3, 64, var4, var3 + 5 - 1, 74, var4 + 5 - 1);
                break;
            default:
                this.f = new atz(var3, 64, var4, var3 + 5 - 1, 74, var4 + 5 - 1);
        }
    }

    public awf(int var1, Random var2, atz var3, de var4) {
        super(var1);
        this.a = false;
        this.g = var4;
        this.d = this.a(var2);
        this.f = var3;
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
        var1.a("Source", this.a);
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
        this.a = var1.n("Source");
    }

    @Override
    public void a(awr var1, List var2, Random var3) {
        if (this.a) {
            avq.a(avw.class);
        }

        this.a((awg)var1, var2, var3, 1, 1);
    }

    public static awf a(List var0, Random var1, int var2, int var3, int var4, de var5, int var6) {
        atz var7 = atz.a(var2, var3, var4, -1, -7, 0, 5, 11, 5, var5);
        return a(var7) && awr.a(var0, var7) == null ? new awf(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (this.a(var1, var3)) {
            return false;
        }

        this.a(var1, var3, 0, 0, 0, 4, 10, 4, true, var2, avq.c());
        this.a(var1, var2, var3, this.d, 1, 7, 0);
        this.a(var1, var2, var3, awk.a, 1, 1, 4);
        this.a(var1, ajz.aV, 0, 2, 6, 1, var3);
        this.a(var1, ajz.aV, 0, 1, 5, 1, var3);
        this.a(var1, ajz.U, 0, 1, 6, 1, var3);
        this.a(var1, ajz.aV, 0, 1, 5, 2, var3);
        this.a(var1, ajz.aV, 0, 1, 4, 3, var3);
        this.a(var1, ajz.U, 0, 1, 5, 3, var3);
        this.a(var1, ajz.aV, 0, 2, 4, 3, var3);
        this.a(var1, ajz.aV, 0, 3, 3, 3, var3);
        this.a(var1, ajz.U, 0, 3, 4, 3, var3);
        this.a(var1, ajz.aV, 0, 3, 3, 2, var3);
        this.a(var1, ajz.aV, 0, 3, 2, 1, var3);
        this.a(var1, ajz.U, 0, 3, 3, 1, var3);
        this.a(var1, ajz.aV, 0, 2, 2, 1, var3);
        this.a(var1, ajz.aV, 0, 1, 1, 1, var3);
        this.a(var1, ajz.U, 0, 1, 2, 1, var3);
        this.a(var1, ajz.aV, 0, 1, 1, 2, var3);
        this.a(var1, ajz.U, 0, 1, 1, 3, var3);
        return true;
    }
}

