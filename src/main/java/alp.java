import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class alp extends aju {
    @Environment(EnvType.CLIENT)
    private qu a;
    @Environment(EnvType.CLIENT)
    private qu b;

    protected alp() {
        super(ayc.c);
        this.a(true);
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.9375F, 1.0F);
        this.g(255);
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        return new bbd(var2.n(), var2.o(), var2.p(), var2.n() + 1, var2.o() + 1, var2.p() + 1);
    }

    @Override
    public boolean c() {
        return false;
    }

    @Override
    public boolean d() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var1 == de.b) {
            return var2 > 0 ? this.a : this.b;
        } else {
            return ajz.d.c(var1);
        }
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        if (!this.m(var1, var2) && !var1.B(var2.a())) {
            int var4 = var1.g(var2);
            if (var4 > 0) {
                var1.a(var2, var4 - 1, 2);
            } else if (!this.l(var1, var2)) {
                var1.b(var2, ajz.d);
            }
        } else {
            var1.a(var2, 7, 2);
        }
    }

    @Override
    public void a(ahn var1, cw var2, ru var3, float var4) {
        if (var3 instanceof sr) {
            if (!var1.C && var1.r.nextFloat() < var4 - 0.5F) {
                if (!(var3 instanceof zh) && !var1.P().b("mobGriefing")) {
                    return;
                }

                var1.b(var2, ajz.d);
            }

            super.a(var1, var2, var3, var4);
        }
    }

    private boolean l(ahn var1, cw var2) {
        byte var3 = 0;

        for (int var4 = -var3; var4 <= var3; var4++) {
            for (int var5 = -var3; var5 <= var3; var5++) {
                aju var6 = var1.c(var2.a(var4, 1, var5));
                if (var6 == ajz.aj || var6 == ajz.bc || var6 == ajz.bb || var6 == ajz.bN || var6 == ajz.bM) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean m(ahn var1, cw var2) {
        for (int var3 = -4; var3 <= 4; var3++) {
            for (int var4 = 0; var4 <= 1; var4++) {
                for (int var5 = -4; var5 <= 4; var5++) {
                    if (var1.c(var2.a(var3, var4, var5)).o() == ayc.h) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        super.a(var1, var2, var3);
        ayc var4 = var1.c(var2.a()).o();
        if (var4.a()) {
            var1.b(var2, ajz.d);
        }
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return ajz.d.a(0, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adm.a(ajz.d);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.a = var1.a(this.N() + "_wet");
        this.b = var1.a(this.N() + "_dry");
    }
}

