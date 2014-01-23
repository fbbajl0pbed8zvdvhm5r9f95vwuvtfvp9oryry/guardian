import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class brg extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((aqp)var1, var2, false);
    }

    public void d(aju var1, cw var2) {
        this.e = true;
        this.a((aqp)var1, var2, true);
        this.e = false;
    }

    private boolean a(aqp var1, cw var2, boolean var3) {
        int var4 = this.a.g(var2);
        boolean var5 = var3 || (var4 & 8) != 0;
        de var6 = aqp.b(var4);
        float var7 = 0.25F;
        if (var5) {
            if (var6 != null) {
                switch (var6) {
                    case a:
                        this.n = 3;
                        this.o = 3;
                        this.p = 3;
                        this.q = 3;
                        this.a(0.0, 0.25, 0.0, 1.0, 1.0, 1.0);
                        break;
                    case b:
                        this.a(0.0, 0.0, 0.0, 1.0, 0.75, 1.0);
                        break;
                    case c:
                        this.p = 1;
                        this.q = 2;
                        this.a(0.0, 0.0, 0.25, 1.0, 1.0, 1.0);
                        break;
                    case d:
                        this.p = 2;
                        this.q = 1;
                        this.r = 3;
                        this.s = 3;
                        this.a(0.0, 0.0, 0.0, 1.0, 1.0, 0.75);
                        break;
                    case e:
                        this.n = 1;
                        this.o = 2;
                        this.r = 2;
                        this.s = 1;
                        this.a(0.25, 0.0, 0.0, 1.0, 1.0, 1.0);
                        break;
                    case f:
                        this.n = 2;
                        this.o = 1;
                        this.r = 1;
                        this.s = 2;
                        this.a(0.0, 0.0, 0.0, 0.75, 1.0, 1.0);
                }
            }

            var1.b((float)this.h, (float)this.j, (float)this.l, (float)this.i, (float)this.k, (float)this.m);
            this.c(var1, var2);
            this.n = 0;
            this.o = 0;
            this.p = 0;
            this.q = 0;
            this.r = 0;
            this.s = 0;
            this.a(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            var1.b((float)this.h, (float)this.j, (float)this.l, (float)this.i, (float)this.k, (float)this.m);
        } else {
            if (var6 != null) {
                switch (var6) {
                    case a:
                        this.n = 3;
                        this.o = 3;
                        this.p = 3;
                        this.q = 3;
                    case b:
                    default:
                        break;
                    case c:
                        this.p = 1;
                        this.q = 2;
                        break;
                    case d:
                        this.p = 2;
                        this.q = 1;
                        this.r = 3;
                        this.s = 3;
                        break;
                    case e:
                        this.n = 1;
                        this.o = 2;
                        this.r = 2;
                        this.s = 1;
                        break;
                    case f:
                        this.n = 2;
                        this.o = 1;
                        this.r = 1;
                        this.s = 2;
                }
            }

            this.c(var1, var2);
            this.n = 0;
            this.o = 0;
            this.p = 0;
            this.q = 0;
            this.r = 0;
            this.s = 0;
        }

        return true;
    }
}

