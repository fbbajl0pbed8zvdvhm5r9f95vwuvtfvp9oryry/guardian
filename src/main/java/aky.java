import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aky extends ajq {
    @Environment(EnvType.CLIENT)
    private qu[] b;

    public aky() {
        super(true);
        this.a(true);
    }

    @Override
    public int a(ahn var1) {
        return 20;
    }

    @Override
    public boolean e() {
        return true;
    }

    @Override
    public void a(ahn var1, cw var2, ru var3) {
        if (!var1.C) {
            int var4 = var1.g(var2);
            if ((var4 & 8) == 0) {
                this.a(var1, var2, var4);
            }
        }
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        if (!var1.C) {
            int var4 = var1.g(var2);
            if ((var4 & 8) != 0) {
                this.a(var1, var2, var4);
            }
        }
    }

    @Override
    public int b(ahw var1, cw var2, de var3) {
        return (var1.g(var2) & 8) != 0 ? 15 : 0;
    }

    @Override
    public int c(ahw var1, cw var2, de var3) {
        if ((var1.g(var2) & 8) == 0) {
            return 0;
        } else {
            return var3 == de.b ? 15 : 0;
        }
    }

    private void a(ahn var1, cw var2, int var3) {
        boolean var4 = (var3 & 8) != 0;
        boolean var5 = false;
        float var6 = 0.125F;
        List var7 = var1.a(xk.class, new bbd(var2.n() + var6, var2.o(), var2.p() + var6, var2.n() + 1 - var6, var2.o() + 1 - var6, var2.p() + 1 - var6));
        if (!var7.isEmpty()) {
            var5 = true;
        }

        if (var5 && !var4) {
            var1.a(var2, var3 | 8, 3);
            var1.d(var2, this);
            var1.d(var2.b(), this);
            var1.b(var2, var2);
        }

        if (!var5 && var4) {
            var1.a(var2, var3 & 7, 3);
            var1.d(var2, this);
            var1.d(var2.b(), this);
            var1.b(var2, var2);
        }

        if (var5) {
            var1.a(var2, this, this.a(var1));
        }

        var1.f(var2, this);
    }

    @Override
    public void b_(ahn var1, cw var2) {
        super.b_(var1, var2);
        this.a(var1, var2, var1.g(var2));
    }

    @Override
    public boolean M() {
        return true;
    }

    @Override
    public int f(ahn var1, cw var2, int var3) {
        if ((var1.g(var2) & 8) > 0) {
            float var4 = 0.125F;
            List var5 = var1.a(xo.class, new bbd(var2.n() + var4, var2.o(), var2.p() + var4, var2.n() + 1 - var4, var2.o() + 1 - var4, var2.p() + 1 - var4));
            if (var5.size() > 0) {
                return ((xo)var5.get(0)).e().h();
            }

            List var6 = var1.a(
                xk.class, new bbd(var2.n() + var4, var2.o(), var2.p() + var4, var2.n() + 1 - var4, var2.o() + 1 - var4, var2.p() + 1 - var4), sf.h
            );
            if (var6.size() > 0) {
                return aac.b((qq)var6.get(0));
            }
        }

        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.b = new qu[2];
        this.b[0] = var1.a(this.N());
        this.b[1] = var1.a(this.N() + "_powered");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return (var2 & 8) != 0 ? this.b[1] : this.b[0];
    }
}

