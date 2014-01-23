import java.util.Random;

public class aoq extends amo {
    protected aoq(ayc var1) {
        super(var1);
        this.a(false);
        if (var1 == ayc.i) {
            this.a(true);
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        super.a(var1, var2, var3);
        if (var1.c(var2) == this) {
            this.o(var1, var2);
        }
    }

    private void o(ahn var1, cw var2) {
        int var3 = var1.g(var2);
        var1.d(var2, aju.e(aju.b(this) - 1), var3, 2);
        var1.a(var2, aju.e(aju.b(this) - 1), this.a(var1));
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        if (this.J == ayc.i) {
            int var4 = var3.nextInt(3);
            if (var4 > 0) {
                cw var5 = var2;

                for (int var6 = 0; var6 < var4; var6++) {
                    var5 = var5.a(var3.nextInt(3) - 1, 1, var3.nextInt(3) - 1);
                    aju var7 = var1.c(var5);
                    if (var7.J == ayc.a) {
                        if (this.n(var1, var5)) {
                            var1.b(var5, ajz.ab);
                            return;
                        }
                    } else if (var7.J.c()) {
                        return;
                    }
                }
            } else {
                for (int var8 = 0; var8 < 3; var8++) {
                    cw var9 = var2.a(var3.nextInt(3) - 1, 0, var3.nextInt(3) - 1);
                    if (var1.d(var9.a()) && this.p(var1, var9)) {
                        var1.b(var9.a(), ajz.ab);
                    }
                }
            }
        }
    }

    protected boolean n(ahn var1, cw var2) {
        for (de var6 : de.values()) {
            if (this.p(var1, var2.a(var6))) {
                return true;
            }
        }

        return false;
    }

    private boolean p(ahn var1, cw var2) {
        return var1.c(var2).o().h();
    }
}

