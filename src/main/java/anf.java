import java.util.Random;

public class anf extends aju {
    public anf() {
        super(ayc.e);
        this.a(ace.b);
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        if (this == ajz.q) {
            return adp.h;
        } else if (this == ajz.ag) {
            return adp.i;
        } else if (this == ajz.x) {
            return adp.aR;
        } else if (this == ajz.bA) {
            return adp.bC;
        } else {
            return this == ajz.bY ? adp.bU : adm.a(this);
        }
    }

    @Override
    public int a(Random var1) {
        return this == ajz.x ? 4 + var1.nextInt(5) : 1;
    }

    @Override
    public int a(int var1, Random var2) {
        if (var1 > 0 && adm.a(this) != this.a(0, var2, var1)) {
            int var3 = var2.nextInt(var1 + 2) - 1;
            if (var3 < 0) {
                var3 = 0;
            }

            return this.a(var2) * (var3 + 1);
        } else {
            return this.a(var2);
        }
    }

    @Override
    public void a(ahn var1, cw var2, int var3, float var4, int var5) {
        super.a(var1, var2, var3, var4, var5);
        if (this.a(var3, var1.r, var5) != adm.a(this)) {
            int var6 = 0;
            if (this == ajz.q) {
                var6 = py.a(var1.r, 0, 2);
            } else if (this == ajz.ag) {
                var6 = py.a(var1.r, 3, 7);
            } else if (this == ajz.bA) {
                var6 = py.a(var1.r, 3, 7);
            } else if (this == ajz.x) {
                var6 = py.a(var1.r, 2, 5);
            } else if (this == ajz.bY) {
                var6 = py.a(var1.r, 2, 5);
            }

            this.c(var1, var2, var6);
        }
    }

    @Override
    public int a(int var1) {
        return this == ajz.x ? 4 : 0;
    }
}

