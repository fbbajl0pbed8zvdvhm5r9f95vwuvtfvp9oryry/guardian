import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aov extends ama {
    public static final String[] b = new String[]{"stone", "sand", "wood", "cobble", "brick", "smoothStoneBrick", "netherBrick", "quartz"};
    @Environment(EnvType.CLIENT)
    private qu M;

    public aov(boolean var1) {
        super(var1, ayc.e);
        this.a(ace.b);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        int var3 = var2 & 7;
        if (this.a && (var2 & 8) != 0) {
            var1 = de.b;
        }

        if (var3 == 0) {
            return var1 != de.b && var1 != de.a ? this.M : this.L;
        } else if (var3 == 1) {
            return ajz.A.c(var1);
        } else if (var3 == 2) {
            return ajz.f.c(var1);
        } else if (var3 == 3) {
            return ajz.e.c(var1);
        } else if (var3 == 4) {
            return ajz.V.c(var1);
        } else if (var3 == 5) {
            return ajz.aV.a(var1, 0);
        } else if (var3 == 6) {
            return ajz.bj.c(de.b);
        } else {
            return var3 == 7 ? ajz.ca.c(var1) : this.L;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a("stone_slab_top");
        this.M = var1.a("stone_slab_side");
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adm.a(ajz.U);
    }

    @Override
    protected ado i(int var1) {
        return new ado(adm.a(ajz.U), 2, var1 & 7);
    }

    @Override
    public String b(int var1) {
        if (var1 < 0 || var1 >= b.length) {
            var1 = 0;
        }

        return super.a() + "." + b[var1];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        if (var1 != adm.a(ajz.T)) {
            for (int var4 = 0; var4 <= 7; var4++) {
                if (var4 != 2) {
                    var3.add(new ado(var1, 1, var4));
                }
            }
        }
    }
}

