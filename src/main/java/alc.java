import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class alc extends aju {
    public static final String[] a = new String[]{"default", "default", "podzol"};
    @Environment(EnvType.CLIENT)
    private qu b;
    @Environment(EnvType.CLIENT)
    private qu M;

    protected alc() {
        super(ayc.c);
        this.a(ace.b);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var2 == 2) {
            if (var1 == de.b) {
                return this.b;
            }

            if (var1 != de.a) {
                return this.M;
            }
        }

        return this.L;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu e(ahw var1, cw var2, de var3) {
        int var4 = var1.g(var2);
        if (var4 == 2) {
            if (var3 == de.b) {
                return this.b;
            }

            if (var3 != de.a) {
                ayc var5 = var1.c(var2.a()).o();
                if (var5 == ayc.y || var5 == ayc.z) {
                    return ajz.c.e(var1, var2, var3);
                }

                aju var6 = var1.c(var2.a());
                if (var6 != ajz.d && var6 != ajz.c) {
                    return this.M;
                }
            }
        }

        return this.L;
    }

    @Override
    public int a(int var1) {
        return 0;
    }

    @Override
    protected ado i(int var1) {
        if (var1 == 1) {
            var1 = 0;
        }

        return super.i(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        var3.add(new ado(this, 1, 0));
        var3.add(new ado(this, 1, 2));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        super.a(var1);
        this.b = var1.a(this.N() + "_" + "podzol_top");
        this.M = var1.a(this.N() + "_" + "podzol_side");
    }

    @Override
    public int j(ahn var1, cw var2) {
        int var3 = var1.g(var2);
        if (var3 == 1) {
            var3 = 0;
        }

        return var3;
    }
}

