import java.util.List;
import java.util.Random;

public class awh extends awj {
    private boolean a;
    private boolean b;

    public awh() {
    }

    public awh(int var1, Random var2, atz var3, de var4) {
        super(var1);
        this.g = var4;
        this.d = this.a(var2);
        this.f = var3;
        this.a = var2.nextInt(2) == 0;
        this.b = var2.nextInt(2) == 0;
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
        var1.a("Left", this.a);
        var1.a("Right", this.b);
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
        this.a = var1.n("Left");
        this.b = var1.n("Right");
    }

    @Override
    public void a(awr var1, List var2, Random var3) {
        this.a((awg)var1, var2, var3, 1, 1);
        if (this.a) {
            this.b((awg)var1, var2, var3, 1, 2);
        }

        if (this.b) {
            this.c((awg)var1, var2, var3, 1, 2);
        }
    }

    public static awh a(List var0, Random var1, int var2, int var3, int var4, de var5, int var6) {
        atz var7 = atz.a(var2, var3, var4, -1, -1, 0, 5, 5, 7, var5);
        return a(var7) && awr.a(var0, var7) == null ? new awh(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (this.a(var1, var3)) {
            return false;
        }

        this.a(var1, var3, 0, 0, 0, 4, 4, 6, true, var2, avq.c());
        this.a(var1, var2, var3, this.d, 1, 1, 0);
        this.a(var1, var2, var3, awk.a, 1, 1, 6);
        this.a(var1, var3, var2, 0.1F, 1, 2, 1, ajz.aa, 0);
        this.a(var1, var3, var2, 0.1F, 3, 2, 1, ajz.aa, 0);
        this.a(var1, var3, var2, 0.1F, 1, 2, 5, ajz.aa, 0);
        this.a(var1, var3, var2, 0.1F, 3, 2, 5, ajz.aa, 0);
        if (this.a) {
            this.a(var1, var3, 0, 1, 2, 0, 3, 4, ajz.a, ajz.a, false);
        }

        if (this.b) {
            this.a(var1, var3, 4, 1, 2, 4, 3, 4, ajz.a, ajz.a, false);
        }

        return true;
    }
}

