import java.util.List;
import java.util.Random;

public class auh extends awr {
    public auh() {
    }

    public auh(int var1, Random var2, atz var3, de var4) {
        super(var1);
        this.g = var4;
        this.f = var3;
    }

    @Override
    protected void a(ea var1) {
    }

    @Override
    protected void b(ea var1) {
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public static atz a(List var0, Random var1, int var2, int var3, int var4, de var5) {
        atz var6 = new atz(var2, var3 - 5, var4, var2, var3 + 2, var4);
        switch (var5) {
            case c:
                var6.d = var2 + 2;
                var6.c = var4 - 8;
                break;
            case d:
                var6.d = var2 + 2;
                var6.f = var4 + 8;
                break;
            case e:
                var6.a = var2 - 8;
                var6.f = var4 + 2;
                break;
            case f:
                var6.d = var2 + 8;
                var6.f = var4 + 2;
        }

        return awr.a(var0, var6) != null ? null : var6;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public void a(awr var1, List var2, Random var3) {
        int var4 = this.d();
        if (this.g != null) {
            switch (this.g) {
                case c:
                    auc.a(var1, var2, var3, this.f.a, this.f.b, this.f.c - 1, de.c, var4);
                    break;
                case d:
                    auc.a(var1, var2, var3, this.f.a, this.f.b, this.f.f + 1, de.d, var4);
                    break;
                case e:
                    auc.a(var1, var2, var3, this.f.a - 1, this.f.b, this.f.c, de.e, var4);
                    break;
                case f:
                    auc.a(var1, var2, var3, this.f.d + 1, this.f.b, this.f.c, de.f, var4);
            }
        }
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (this.a(var1, var3)) {
            return false;
        }

        this.a(var1, var3, 0, 5, 0, 2, 7, 1, ajz.a, ajz.a, false);
        this.a(var1, var3, 0, 0, 7, 2, 2, 8, ajz.a, ajz.a, false);

        for (int var4 = 0; var4 < 5; var4++) {
            this.a(var1, var3, 0, 5 - var4 - (var4 < 4 ? 1 : 0), 2 + var4, 2, 7 - var4, 2 + var4, ajz.a, ajz.a, false);
        }

        return true;
    }
}

