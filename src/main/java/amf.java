import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class amf extends aju {
    private static final String[] a = new String[]{"skin_brown", "skin_red"};
    private final int b;
    @Environment(EnvType.CLIENT)
    private qu[] M;
    @Environment(EnvType.CLIENT)
    private qu N;
    @Environment(EnvType.CLIENT)
    private qu O;

    public amf(ayc var1, int var2) {
        super(var1);
        this.b = var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var2 == 10 && !var1.j().b()) {
            return this.N;
        } else if (var2 >= 1 && var2 <= 9 && var1 == de.b) {
            return this.M[this.b];
        } else if (var2 >= 1 && var2 <= 3 && var1 == de.c) {
            return this.M[this.b];
        } else if (var2 >= 7 && var2 <= 9 && var1 == de.d) {
            return this.M[this.b];
        } else if ((var2 == 1 || var2 == 4 || var2 == 7) && var1 == de.e) {
            return this.M[this.b];
        } else if ((var2 == 3 || var2 == 6 || var2 == 9) && var1 == de.f) {
            return this.M[this.b];
        } else if (var2 == 14) {
            return this.M[this.b];
        } else {
            return var2 == 15 ? this.N : this.O;
        }
    }

    @Override
    public int a(Random var1) {
        int var2 = var1.nextInt(10) - 7;
        if (var2 < 0) {
            var2 = 0;
        }

        return var2;
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adm.d(aju.b(ajz.P) + this.b);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adm.d(aju.b(ajz.P) + this.b);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.M = new qu[a.length];

        for (int var2 = 0; var2 < this.M.length; var2++) {
            this.M[var2] = var1.a(this.N() + "_" + a[var2]);
        }

        this.O = var1.a(this.N() + "_" + "inside");
        this.N = var1.a(this.N() + "_" + "skin_stem");
    }
}

