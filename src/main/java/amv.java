import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class amv extends aju {
    @Environment(EnvType.CLIENT)
    private qu a;
    @Environment(EnvType.CLIENT)
    private qu b;

    protected amv() {
        super(ayc.b);
        this.a(true);
        this.a(ace.b);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var1 == de.b) {
            return this.a;
        } else {
            return var1 == de.a ? ajz.d.c(var1) : this.L;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu e(ahw var1, cw var2, de var3) {
        if (var3 == de.b) {
            return this.a;
        }

        if (var3 == de.a) {
            return ajz.d.c(var3);
        }

        ayc var4 = var1.c(var2.a()).o();
        return var4 != ayc.y && var4 != ayc.z ? this.L : this.b;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a(this.N() + "_side");
        this.a = var1.a(this.N() + "_top");
        this.b = var1.a("grass_side_snowed");
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        if (!var1.C) {
            if (var1.l(var2.a()) < 4 && var1.c(var2.a()).k() > 2) {
                var1.b(var2, ajz.d);
            } else if (var1.l(var2.a()) >= 9) {
                for (int var4 = 0; var4 < 4; var4++) {
                    cw var5 = var2.a(var3.nextInt(3) - 1, var3.nextInt(5) - 3, var3.nextInt(3) - 1);
                    aju var6 = var1.c(var5.a());
                    if (var1.c(var5) == ajz.d && var1.g(var5) == 0 && var1.l(var5.a()) >= 4 && var6.k() <= 2) {
                        var1.b(var5, this);
                    }
                }
            }
        }
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return ajz.d.a(0, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ahn var1, cw var2, Random var3) {
        super.a(var1, var2, var3);
        if (var3.nextInt(10) == 0) {
            var1.a("townaura", var2.n() + var3.nextFloat(), var2.o() + 1.1F, var2.p() + var3.nextFloat(), 0.0, 0.0, 0.0);
        }
    }
}

