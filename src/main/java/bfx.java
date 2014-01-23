import com.google.common.collect.Lists;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bfx extends bga {
    public bfx(bft var1) {
        super(var1);
        this.k = var1;
        this.m = Lists.newArrayList();

        for (ow var3 : pg.d) {
            boolean var4 = false;
            int var5 = adm.b(var3.a());
            if (bft.c(var1).a(var3) > 0) {
                var4 = true;
            } else if (pg.F[var5] != null && bft.c(var1).a(pg.F[var5]) > 0) {
                var4 = true;
            } else if (pg.D[var5] != null && bft.c(var1).a(pg.D[var5]) > 0) {
                var4 = true;
            }

            if (var4) {
                this.m.add(var3);
            }
        }

        this.n = new bfy(this, var1);
    }

    @Override
    protected void a(int var1, int var2, bpw var3) {
        super.a(var1, var2, var3);
        if (this.l == 0) {
            bft.a(this.k, var1 + 115 - 18 + 1, var2 + 1 + 1, 72, 18);
        } else {
            bft.a(this.k, var1 + 115 - 18, var2 + 1, 72, 18);
        }

        if (this.l == 1) {
            bft.a(this.k, var1 + 165 - 18 + 1, var2 + 1 + 1, 18, 18);
        } else {
            bft.a(this.k, var1 + 165 - 18, var2 + 1, 18, 18);
        }

        if (this.l == 2) {
            bft.a(this.k, var1 + 215 - 18 + 1, var2 + 1 + 1, 36, 18);
        } else {
            bft.a(this.k, var1 + 215 - 18, var2 + 1, 36, 18);
        }
    }

    @Override
    protected void a(int var1, int var2, int var3, int var4, bpw var5, int var6, int var7) {
        ow var8 = this.c(var1);
        adm var9 = var8.a();
        bft.a(this.k, var2 + 40, var3, var9);
        int var10 = adm.b(var9);
        this.a(pg.F[var10], var2 + 115, var3, var1 % 2 == 0);
        this.a(pg.D[var10], var2 + 165, var3, var1 % 2 == 0);
        this.a(var8, var2 + 215, var3, var1 % 2 == 0);
    }

    @Override
    protected String b(int var1) {
        if (var1 == 1) {
            return "stat.crafted";
        } else {
            return var1 == 2 ? "stat.used" : "stat.depleted";
        }
    }
}

