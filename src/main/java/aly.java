import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class aly extends aju implements aka {
    private static final Logger a = LogManager.getLogger();
    @Environment(EnvType.CLIENT)
    private qu b;
    @Environment(EnvType.CLIENT)
    private qu M;
    @Environment(EnvType.CLIENT)
    private qu N;

    protected aly() {
        super(ayc.b);
        this.a(true);
        this.a(ace.b);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean b(de var1) {
        return var1 == de.b;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var1 == de.b) {
            return this.b;
        } else {
            return var1 == de.a ? ajz.d.c(var1) : this.L;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu e(ahw var1, cw var2, de var3) {
        if (var3 == de.b) {
            return this.b;
        }

        if (var3 == de.a) {
            return ajz.d.c(var3);
        }

        ayc var4 = var1.c(var2.a()).o();
        return var4 != ayc.y && var4 != ayc.z ? this.L : this.M;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a(this.N() + "_side");
        this.b = var1.a(this.N() + "_top");
        this.M = var1.a(this.N() + "_side_snowed");
        this.N = var1.a(this.N() + "_side_overlay");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int D() {
        double var1 = 0.5;
        double var3 = 1.0;
        return ahm.a(var1, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int h(int var1) {
        return this.D();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int d(ahw var1, cw var2) {
        int var3 = 0;
        int var4 = 0;
        int var5 = 0;

        for (int var6 = -1; var6 <= 1; var6++) {
            for (int var7 = -1; var7 <= 1; var7++) {
                int var8 = var1.a(var2.a(var7, 0, var6)).b(var2.a(var7, 0, var6));
                var3 += (var8 & 0xFF0000) >> 16;
                var4 += (var8 & 0xFF00) >> 8;
                var5 += var8 & 0xFF;
            }
        }

        return (var3 / 9 & 0xFF) << 16 | (var4 / 9 & 0xFF) << 8 | var5 / 9 & 0xFF;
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
                        var1.b(var5, ajz.c);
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
    public qu a(de var1) {
        return var1.j().b() ? null : this.N;
    }

    @Override
    public boolean a(ahn var1, cw var2, boolean var3) {
        return true;
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        return true;
    }

    @Override
    public void b(ahn var1, Random var2, cw var3) {
        label38:
        for (int var4 = 0; var4 < 128; var4++) {
            cw var5 = var3.a();

            for (int var6 = 0; var6 < var4 / 16; var6++) {
                var5 = var5.a(var2.nextInt(3) - 1, (var2.nextInt(3) - 1) * var2.nextInt(3) / 2, var2.nextInt(3) - 1);
                if (var1.c(var5.b()) != ajz.c || var1.c(var5).r()) {
                    continue label38;
                }
            }

            if (var1.c(var5).J == ayc.a) {
                if (var2.nextInt(8) != 0) {
                    if (ajz.H.i(var1, var5)) {
                        var1.d(var5, ajz.H, 1, 3);
                    }
                } else {
                    String var9 = var1.a(var5).a(var2, var5);
                    a.debug("Flower in " + var1.a(var5).ag + ": " + var9);
                    alt var7 = alt.e(var9);
                    if (var7 != null && var7.i(var1, var5)) {
                        int var8 = alt.f(var9);
                        var1.d(var5, var7, var8, 3);
                    }
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.b;
    }
}

