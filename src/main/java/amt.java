import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.tuple.ImmutablePair;

public class amt extends aju {
    public static final String[] a = new String[]{"stone", "cobble", "brick", "mossybrick", "crackedbrick", "chiseledbrick"};

    public amt() {
        super(ayc.B);
        this.c(0.0F);
        this.a(ace.c);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        switch (var2) {
            case 1:
                return ajz.e.c(var1);
            case 2:
                return ajz.aV.c(var1);
            case 3:
                return ajz.aV.a(var1, 1);
            case 4:
                return ajz.aV.a(var1, 2);
            case 5:
                return ajz.aV.a(var1, 3);
            default:
                return ajz.b.c(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
    }

    @Override
    public void b(ahn var1, cw var2, int var3) {
        super.b(var1, var2, var3);
    }

    @Override
    public int a(Random var1) {
        return 0;
    }

    public static boolean a(aju var0, int var1) {
        boolean var2 = var0 == ajz.b ? var1 == 0 : false;
        return var2 || var0 == ajz.e || var0 == ajz.aV;
    }

    public static int b(aju var0, int var1) {
        if (var1 == 0) {
            if (var0 == ajz.e) {
                return 1;
            }

            if (var0 == ajz.aV) {
                return 2;
            }
        } else if (var0 == ajz.aV) {
            switch (var1) {
                case 1:
                    return 3;
                case 2:
                    return 4;
                case 3:
                    return 5;
            }
        }

        return 0;
    }

    public static ImmutablePair b(int var0) {
        switch (var0) {
            case 1:
                return new ImmutablePair<>(ajz.e, 0);
            case 2:
                return new ImmutablePair<>(ajz.aV, 0);
            case 3:
                return new ImmutablePair<>(ajz.aV, 1);
            case 4:
                return new ImmutablePair<>(ajz.aV, 2);
            case 5:
                return new ImmutablePair<>(ajz.aV, 3);
            default:
                return new ImmutablePair<>(ajz.b, 0);
        }
    }

    @Override
    protected ado i(int var1) {
        switch (var1) {
            case 1:
                return new ado(ajz.e);
            case 2:
                return new ado(ajz.aV);
            case 3:
                return new ado(ajz.aV, 1, 1);
            case 4:
                return new ado(ajz.aV, 1, 2);
            case 5:
                return new ado(ajz.aV, 1, 3);
            default:
                return new ado(ajz.b);
        }
    }

    @Override
    public void a(ahn var1, cw var2, int var3, float var4, int var5) {
        if (!var1.C) {
            yl var6 = new yl(var1);
            var6.b(var2.n() + 0.5, var2.o(), var2.p() + 0.5, 0.0F, 0.0F);
            var1.d(var6);
            var6.u();
        }
    }

    @Override
    public int j(ahn var1, cw var2) {
        return var1.g(var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        for (int var4 = 0; var4 < a.length; var4++) {
            var3.add(new ado(var1, 1, var4));
        }
    }
}

