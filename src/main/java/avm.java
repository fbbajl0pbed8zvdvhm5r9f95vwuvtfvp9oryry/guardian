import java.util.Random;

abstract class avm extends awr {
    protected int a;
    protected int b;
    protected int c;
    protected int d = -1;

    public avm() {
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected avm(Random var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        super(0);
        this.a = var5;
        this.b = var6;
        this.c = var7;
        this.g = de.b(var1.nextInt(4));
        switch (this.g) {
            case c:
            case d:
                this.f = new atz(var2, var3, var4, var2 + var5 - 1, var3 + var6 - 1, var4 + var7 - 1);
                break;
            default:
                this.f = new atz(var2, var3, var4, var2 + var7 - 1, var3 + var6 - 1, var4 + var5 - 1);
        }
    }

    @Override
    protected void a(ea var1) {
        var1.a("Width", this.a);
        var1.a("Height", this.b);
        var1.a("Depth", this.c);
        var1.a("HPos", this.d);
    }

    @Override
    protected void b(ea var1) {
        this.a = var1.f("Width");
        this.b = var1.f("Height");
        this.c = var1.f("Depth");
        this.d = var1.f("HPos");
    }

    protected boolean a(ahn var1, atz var2, int var3) {
        if (this.d >= 0) {
            return true;
        }

        int var4 = 0;
        int var5 = 0;

        for (int var6 = this.f.c; var6 <= this.f.f; var6++) {
            for (int var7 = this.f.a; var7 <= this.f.d; var7++) {
                cw var8 = new cw(var7, 64, var6);
                if (var2.b(var8)) {
                    var4 += Math.max(var1.q(var8).o(), var1.s.i());
                    var5++;
                }
            }
        }

        if (var5 == 0) {
            return false;
        }

        this.d = var4 / var5;
        this.f.a(0, this.d - this.f.b + var3, 0);
        return true;
    }
}

