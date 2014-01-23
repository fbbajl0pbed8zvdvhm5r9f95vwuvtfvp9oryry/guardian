import java.util.List;
import java.util.Random;

abstract class awj extends awr {
    protected awk d = awk.a;

    public awj() {
    }

    protected awj(int var1) {
        super(var1);
    }

    @Override
    protected void a(ea var1) {
        var1.a("EntryDoor", this.d.name());
    }

    @Override
    protected void b(ea var1) {
        this.d = awk.valueOf(var1.j("EntryDoor"));
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected void a(ahn var1, Random var2, atz var3, awk var4, int var5, int var6, int var7) {
        switch (var4) {
            case a:
            default:
                this.a(var1, var3, var5, var6, var7, var5 + 3 - 1, var6 + 3 - 1, var7, ajz.a, ajz.a, false);
                break;
            case b:
                this.a(var1, ajz.aV, 0, var5, var6, var7, var3);
                this.a(var1, ajz.aV, 0, var5, var6 + 1, var7, var3);
                this.a(var1, ajz.aV, 0, var5, var6 + 2, var7, var3);
                this.a(var1, ajz.aV, 0, var5 + 1, var6 + 2, var7, var3);
                this.a(var1, ajz.aV, 0, var5 + 2, var6 + 2, var7, var3);
                this.a(var1, ajz.aV, 0, var5 + 2, var6 + 1, var7, var3);
                this.a(var1, ajz.aV, 0, var5 + 2, var6, var7, var3);
                this.a(var1, ajz.ao, 0, var5 + 1, var6, var7, var3);
                this.a(var1, ajz.ao, 8, var5 + 1, var6 + 1, var7, var3);
                break;
            case c:
                this.a(var1, ajz.a, 0, var5 + 1, var6, var7, var3);
                this.a(var1, ajz.a, 0, var5 + 1, var6 + 1, var7, var3);
                this.a(var1, ajz.aY, 0, var5, var6, var7, var3);
                this.a(var1, ajz.aY, 0, var5, var6 + 1, var7, var3);
                this.a(var1, ajz.aY, 0, var5, var6 + 2, var7, var3);
                this.a(var1, ajz.aY, 0, var5 + 1, var6 + 2, var7, var3);
                this.a(var1, ajz.aY, 0, var5 + 2, var6 + 2, var7, var3);
                this.a(var1, ajz.aY, 0, var5 + 2, var6 + 1, var7, var3);
                this.a(var1, ajz.aY, 0, var5 + 2, var6, var7, var3);
                break;
            case d:
                this.a(var1, ajz.aV, 0, var5, var6, var7, var3);
                this.a(var1, ajz.aV, 0, var5, var6 + 1, var7, var3);
                this.a(var1, ajz.aV, 0, var5, var6 + 2, var7, var3);
                this.a(var1, ajz.aV, 0, var5 + 1, var6 + 2, var7, var3);
                this.a(var1, ajz.aV, 0, var5 + 2, var6 + 2, var7, var3);
                this.a(var1, ajz.aV, 0, var5 + 2, var6 + 1, var7, var3);
                this.a(var1, ajz.aV, 0, var5 + 2, var6, var7, var3);
                this.a(var1, ajz.av, 0, var5 + 1, var6, var7, var3);
                this.a(var1, ajz.av, 8, var5 + 1, var6 + 1, var7, var3);
                this.a(var1, ajz.aB, this.a(ajz.aB, 4), var5 + 2, var6 + 1, var7 + 1, var3);
                this.a(var1, ajz.aB, this.a(ajz.aB, 3), var5 + 2, var6 + 1, var7 - 1, var3);
        }
    }

    protected awk a(Random var1) {
        int var2 = var1.nextInt(5);
        switch (var2) {
            case 0:
            case 1:
            default:
                return awk.a;
            case 2:
                return awk.b;
            case 3:
                return awk.c;
            case 4:
                return awk.d;
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected awr a(awg var1, List var2, Random var3, int var4, int var5) {
        if (this.g != null) {
            switch (this.g) {
                case c:
                    return avq.a(var1, var2, var3, this.f.a + var4, this.f.b + var5, this.f.c - 1, this.g, this.d());
                case d:
                    return avq.a(var1, var2, var3, this.f.a + var4, this.f.b + var5, this.f.f + 1, this.g, this.d());
                case e:
                    return avq.a(var1, var2, var3, this.f.a - 1, this.f.b + var5, this.f.c + var4, this.g, this.d());
                case f:
                    return avq.a(var1, var2, var3, this.f.d + 1, this.f.b + var5, this.f.c + var4, this.g, this.d());
            }
        }

        return null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected awr b(awg var1, List var2, Random var3, int var4, int var5) {
        if (this.g != null) {
            switch (this.g) {
                case c:
                    return avq.a(var1, var2, var3, this.f.a - 1, this.f.b + var4, this.f.c + var5, de.e, this.d());
                case d:
                    return avq.a(var1, var2, var3, this.f.a - 1, this.f.b + var4, this.f.c + var5, de.e, this.d());
                case e:
                    return avq.a(var1, var2, var3, this.f.a + var5, this.f.b + var4, this.f.c - 1, de.c, this.d());
                case f:
                    return avq.a(var1, var2, var3, this.f.a + var5, this.f.b + var4, this.f.c - 1, de.c, this.d());
            }
        }

        return null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected awr c(awg var1, List var2, Random var3, int var4, int var5) {
        if (this.g != null) {
            switch (this.g) {
                case c:
                    return avq.a(var1, var2, var3, this.f.d + 1, this.f.b + var4, this.f.c + var5, de.f, this.d());
                case d:
                    return avq.a(var1, var2, var3, this.f.d + 1, this.f.b + var4, this.f.c + var5, de.f, this.d());
                case e:
                    return avq.a(var1, var2, var3, this.f.a + var5, this.f.b + var4, this.f.f + 1, de.d, this.d());
                case f:
                    return avq.a(var1, var2, var3, this.f.a + var5, this.f.b + var4, this.f.f + 1, de.d, this.d());
            }
        }

        return null;
    }

    protected static boolean a(atz var0) {
        return var0 != null && var0.b > 10;
    }
}

