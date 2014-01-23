import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class alj extends ajo {
    @Environment(EnvType.CLIENT)
    private qu a;
    @Environment(EnvType.CLIENT)
    private qu b;

    protected alj() {
        super(ayc.e);
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.75F, 1.0F);
        this.g(0);
        this.a(ace.c);
    }

    @Override
    public boolean d() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ahn var1, cw var2, Random var3) {
        super.a(var1, var2, var3);

        for (int var4 = -2; var4 <= 2; var4++) {
            for (int var5 = -2; var5 <= 2; var5++) {
                if (var4 > -2 && var4 < 2 && var5 == -1) {
                    var5 = 2;
                }

                if (var3.nextInt(16) == 0) {
                    for (int var6 = 0; var6 <= 1; var6++) {
                        cw var7 = var2.a(var4, var6, var5);
                        if (var1.c(var7) == ajz.X) {
                            if (!var1.d(var2.a(var4 / 2, 0, var5 / 2))) {
                                break;
                            }

                            var1.a(
                                "enchantmenttable",
                                var2.n() + 0.5,
                                var2.o() + 2.0,
                                var2.p() + 0.5,
                                var4 + var3.nextFloat() - 0.5,
                                var6 - var3.nextFloat() - 1.0F,
                                var5 + var3.nextFloat() - 0.5
                            );
                        }
                    }
                }
            }
        }
    }

    @Override
    public boolean c() {
        return false;
    }

    @Override
    public app a(ahn var1, int var2) {
        return new aqc();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var1 == de.a) {
            return this.b;
        } else {
            return var1 == de.b ? this.a : this.L;
        }
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        if (var1.C) {
            return true;
        }

        aqc var8 = (aqc)var1.r(var2);
        var3.a(var8);
        return true;
    }

    @Override
    public void a(ahn var1, cw var2, sr var3, ado var4) {
        super.a(var1, var2, var3, var4);
        if (var4.u()) {
            aqc var5 = (aqc)var1.r(var2);
            if (var5 != null) {
                var5.a(var4.s());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a(this.N() + "_" + "side");
        this.a = var1.a(this.N() + "_" + "top");
        this.b = var1.a(this.N() + "_" + "bottom");
    }
}

