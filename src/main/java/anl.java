import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class anl extends ajq {
    @Environment(EnvType.CLIENT)
    protected qu b;

    protected anl() {
        super(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return (var2 & 8) == 0 ? this.L : this.b;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        super.a(var1);
        this.b = var1.a(this.N() + "_powered");
    }

    protected boolean a(ahn var1, cw var2, int var3, boolean var4, int var5) {
        if (var5 >= 8) {
            return false;
        }

        int var6 = var3 & 7;
        int var7 = var2.n();
        int var8 = var2.o();
        int var9 = var2.p();
        boolean var10 = true;
        switch (var6) {
            case 0:
                if (var4) {
                    var9++;
                } else {
                    var9--;
                }
                break;
            case 1:
                if (var4) {
                    var7--;
                } else {
                    var7++;
                }
                break;
            case 2:
                if (var4) {
                    var7--;
                } else {
                    var7++;
                    var8++;
                    var10 = false;
                }

                var6 = 1;
                break;
            case 3:
                if (var4) {
                    var7--;
                    var8++;
                    var10 = false;
                } else {
                    var7++;
                }

                var6 = 1;
                break;
            case 4:
                if (var4) {
                    var9++;
                } else {
                    var9--;
                    var8++;
                    var10 = false;
                }

                var6 = 0;
                break;
            case 5:
                if (var4) {
                    var9++;
                    var8++;
                    var10 = false;
                } else {
                    var9--;
                }

                var6 = 0;
        }

        return this.a(var1, new cw(var7, var8, var9), var4, var5, var6) ? true : var10 && this.a(var1, new cw(var7, var8 - 1, var9), var4, var5, var6);
    }

    protected boolean a(ahn var1, cw var2, boolean var3, int var4, int var5) {
        aju var6 = var1.c(var2);
        if (var6 == this) {
            int var7 = var1.g(var2);
            int var8 = var7 & 7;
            if (var5 == 1 && (var8 == 0 || var8 == 4 || var8 == 5)) {
                return false;
            }

            if (var5 == 0 && (var8 == 1 || var8 == 2 || var8 == 3)) {
                return false;
            }

            if ((var7 & 8) != 0) {
                if (var1.y(var2)) {
                    return true;
                }

                return this.a(var1, var2, var7, var3, var4 + 1);
            }
        }

        return false;
    }

    @Override
    protected void a(ahn var1, cw var2, int var3, int var4, aju var5) {
        boolean var6 = var1.y(var2);
        var6 = var6 || this.a(var1, var2, var3, true, 0) || this.a(var1, var2, var3, false, 0);
        boolean var7 = false;
        if (var6 && (var3 & 8) == 0) {
            var1.a(var2, var4 | 8, 3);
            var7 = true;
        } else if (!var6 && (var3 & 8) != 0) {
            var1.a(var2, var4, 3);
            var7 = true;
        }

        if (var7) {
            var1.d(var2.b(), this);
            if (var4 == 2 || var4 == 3 || var4 == 4 || var4 == 5) {
                var1.d(var2.a(), this);
            }
        }
    }
}

