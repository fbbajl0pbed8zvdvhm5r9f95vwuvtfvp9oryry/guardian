import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bfv implements Comparator {
    bfv(bfu var1, bft var2) {
        this.b = var1;
        this.a = var2;
    }

    public int a(ow var1, ow var2) {
        int var3 = adm.b(var1.a());
        int var4 = adm.b(var2.a());
        oy var5 = null;
        oy var6 = null;
        if (this.b.o == 2) {
            var5 = pg.C[var3];
            var6 = pg.C[var4];
        } else if (this.b.o == 0) {
            var5 = pg.D[var3];
            var6 = pg.D[var4];
        } else if (this.b.o == 1) {
            var5 = pg.E[var3];
            var6 = pg.E[var4];
        }

        if (var5 != null || var6 != null) {
            if (var5 == null) {
                return 1;
            }

            if (var6 == null) {
                return -1;
            }

            int var7 = bft.c(this.b.k).a(var5);
            int var8 = bft.c(this.b.k).a(var6);
            if (var7 != var8) {
                return (var7 - var8) * this.b.p;
            }
        }

        return var3 - var4;
    }
}

